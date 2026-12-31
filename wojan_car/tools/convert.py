"""Zamienia wojankowoz.glb na pliki moda (rama + kolo + jeden atlas tekstur).
Uzycie: python convert.py wojankowoz.glb   (wymaga numpy i pillow)"""
import io, json, struct, sys
from pathlib import Path
import numpy as np
from PIL import Image

SCALE = 1.3   # jednostki modelu -> bloki
ASSETS = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/wojan_car'
f = open(sys.argv[1], 'rb').read()
n = struct.unpack('<I', f[12:16])[0]
J = json.loads(f[20:20 + n])
B = f[28 + n:]


def view(i):
    v = J['bufferViews'][i]
    o = v.get('byteOffset', 0)
    return B[o:o + v['byteLength']], v.get('byteStride')


def acc(i):
    a = J['accessors'][i]
    d, stride = view(a['bufferView'])
    dt = np.dtype({5126: '<f4', 5123: '<u2', 5125: '<u4', 5121: 'u1'}[a['componentType']])
    k = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4}[a['type']]
    size = dt.itemsize * k
    stride = stride or size
    o = a.get('byteOffset', 0)
    raw = b''.join(d[o + j * stride:o + j * stride + size] for j in range(a['count']))
    return np.frombuffer(raw, dt).reshape(a['count'], k).astype(float)


def local(nd):
    if 'matrix' in nd:
        return np.array(nd['matrix']).reshape(4, 4).T
    x, y, z, w = nd.get('rotation', [0, 0, 0, 1])
    r = np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                  [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                  [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    m = np.eye(4)
    m[:3, :3] = r @ np.diag(nd.get('scale', [1, 1, 1]))
    m[:3, 3] = nd.get('translation', [0, 0, 0])
    return m


def prims(i, parent):
    nd = J['nodes'][i]
    m = parent @ local(nd)
    if 'mesh' in nd:
        for p in J['meshes'][nd['mesh']]['primitives']:
            pos = acc(p['attributes']['POSITION']) @ m[:3, :3].T + m[:3, 3]
            uv = acc(p['attributes']['TEXCOORD_0']) if 'TEXCOORD_0' in p['attributes'] else np.zeros((len(pos), 2))
            yield pos, uv, acc(p['indices']).astype(int).reshape(-1, 3), p['material']
    for c in nd.get('children', []):
        yield from prims(c, m)


def components(pos, tris):
    """Spojne kawalki siatki - potrzebne, zeby wydzielic kola."""
    ids = {}
    w = [ids.setdefault(tuple(v), len(ids)) for v in pos.round(3)]
    parent = list(range(len(ids)))

    def find(a):
        while parent[a] != a:
            parent[a] = parent[parent[a]]
            a = parent[a]
        return a

    for t in tris:
        a, b, c = (find(w[i]) for i in t)
        parent[b] = a
        parent[find(c)] = a
    groups = {}
    for t in tris:
        groups.setdefault(find(w[t[0]]), []).append(t)
    return [np.array(g) for g in groups.values()]


# --- atlas: tekstury + po jednym polu na kazdy kolor bez tekstury ---
ATLAS = 2048
atlas = Image.new('RGBA', (ATLAS, ATLAS))
cursor = [0, 0, 0]   # x, y, wysokosc wiersza
regions = {}


def place(img):
    w, h = img.size
    if cursor[0] + w > ATLAS:
        cursor[:] = [0, cursor[1] + cursor[2] + 4, 0]
    x, y = cursor[0], cursor[1]
    assert y + h <= ATLAS
    atlas.paste(img, (x, y))
    cursor[0] += w + 4
    cursor[2] = max(cursor[2], h)
    return x, y, w, h


for i, mat in enumerate(J['materials']):
    pbr = mat['pbrMetallicRoughness']
    if 'baseColorTexture' in pbr:
        src = J['textures'][pbr['baseColorTexture']['index']]['source']
        img = Image.open(io.BytesIO(view(J['images'][src]['bufferView'])[0])).convert('RGBA')
        limit = 512 if img.width == img.height else 1000
        if img.width > limit:
            img = img.resize((limit, round(img.height * limit / img.width)), Image.LANCZOS)
    else:
        c = np.array(pbr['baseColorFactor'][:3])
        srgb = np.where(c <= .0031308, c * 12.92, 1.055 * c ** (1 / 2.4) - .055)
        img = Image.new('RGBA', (8, 8), tuple(int(v) for v in (srgb * 255).round()) + (255,))
    regions[i] = (place(img), 'baseColorTexture' in pbr)

# --- siatka ---
RADIUS = 0.41            # promien kola w modelu
TIRE_X = 1.03            # srodek opony w osi X
AXLES = (1.46, -1.54)    # os przednia i tylna (Z)


def wheel_axle(p):
    if np.abs(p[:, 0]).min() < 0.81 or p[:, 1].max() > 0.83:
        return None
    for z in AXLES:
        if np.abs(p[:, 2] - z).max() <= 0.43:
            return z
    return None


body, wheel = [], []
for root in J['scenes'][0]['nodes']:
    for pos, uv, tris, m in prims(root, np.eye(4)):
        (x, y, w, h), textured = regions[m]
        if textured:
            auv = (np.clip(uv, 0.001, 0.999) * [w, h] + [x, y]) / ATLAS
        else:
            auv = np.tile([(x + 4) / ATLAS, (y + 4) / ATLAS], (len(pos), 1))
        decal = J['materials'][m].get('alphaMode') == 'BLEND'
        for comp in components(pos, tris):
            p = pos[comp.ravel()]
            axle = wheel_axle(p)
            if axle is not None and not (p[:, 0].mean() > 0 and axle == AXLES[0]):
                continue   # gra rysuje to samo kolo 4 razy, wystarczy jedno
            for t in comp:
                v = pos[t].copy()
                if decal:   # odsuniecie naklejek od karoserii (z-fighting)
                    nrm = np.cross(v[1] - v[0], v[2] - v[0])
                    v += nrm / np.linalg.norm(nrm) * 0.006
                # Automobility: os Y w dol, przod w -Z, poczatek na wysokosci osi kol
                out = v * SCALE
                if axle is None:
                    out = np.c_[out[:, 0], -(out[:, 1] - RADIUS * SCALE), -out[:, 2]]
                    body.append((out, auv[t]))
                else:
                    out = np.c_[out[:, 0] - TIRE_X * SCALE, -(out[:, 1] - RADIUS * SCALE), -(out[:, 2] - axle * SCALE)]
                    wheel.append((out, auv[t]))

for name, tris in (('body', body), ('wheel', wheel)):
    with open(ASSETS / f'models/{name}.bin', 'wb') as o:
        o.write(struct.pack('>i', len(tris)))
        for v, t in tris:
            for k in range(3):
                o.write(struct.pack('>5f', *v[k], *t[k]))
    print(name, len(tris))
atlas.save(ASSETS / 'textures/entity/automobile/wojankowoz.png', optimize=True)
