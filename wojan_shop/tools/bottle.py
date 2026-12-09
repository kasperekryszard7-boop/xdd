"""Generator modelu butelki: osmioboczny walec z plasterkow, zdjecie owiniete wokol."""
import math
import numpy as np
from PIL import Image

T22 = math.tan(math.radians(22.5))
R4 = lambda v: round(float(v), 4)

def build(tex_path, slices=32, cap_top_uv=None):
    img = np.asarray(Image.open(tex_path).convert('RGBA')).astype(int)
    solid = img[..., 3] > 128
    H = img.shape[0]; P = H / 16.0
    step = H // slices
    us = 16.0 / slices
    els = []

    def add(face, f, t, uv, rot=0):
        e = {"from": [R4(v) for v in f], "to": [R4(v) for v in t],
             "faces": {face: {"uv": [R4(v) for v in uv], "texture": "#0"}}}
        if rot:
            e["rotation"] = {"origin": [8, 8, 8], "axis": "y", "angle": rot}
        els.append(e)

    def plate(face, a, s, y, uv):
        h = (a - s / 2) / math.sqrt(2)
        dy = 0.003 if face == "up" else -0.003
        add(face, (8 - a, y, 8 - s / 2), (8 + a, y, 8 + s / 2), uv)
        add(face, (8 - s / 2, y, 8 - a), (8 + s / 2, y, 8 + a), uv)
        for ang in (45, -45):
            add(face, (8 - s / 2, y + dy, 8 + a - h), (8 + s / 2, y + dy, 8 + a), uv, ang)   # SE / SW
            add(face, (8 - s / 2, y + dy, 8 - a), (8 + s / 2, y + dy, 8 - a + h), uv, ang)   # NW / NE

    def patch(y0, y1, x0, x1):
        for sz in (8, 6, 4):
            for y in range(y0, max(y0 + 1, y1 - sz + 1)):
                for x in range(x0, max(x0 + 1, x1 - sz + 1)):
                    if solid[y:y + sz, x:x + sz].all():
                        return [x / P, y / P, (x + sz) / P, (y + sz) / P]
        return None

    bands = []
    for i in range(slices):
        ys = range(i * step, (i + 1) * step)
        L = []; R = []
        for y in ys:
            xs = np.where(solid[y])[0]
            if len(xs): L.append(xs.min()); R.append(xs.max() + 1)
        bands.append((min(L), max(R), max(L), min(R)))   # lewy/prawy zasieg + wewnetrzne krawedzie (zawsze pelne)
    for i, (l, r, lin, rin) in enumerate(bands):
        c = (l + r) / 2.0
        a = max((r - l) / 2.0 / P, 0.3)
        s = 2 * a * T22
        yt = 16 - i * us; yb = yt - us
        v0 = i * us; v1 = v0 + us
        aP, sP = a * P, s * P
        uC = [(c - sP / 2) / P, (c + sP / 2) / P]
        uPos = [(c + sP / 2) / P, (c + aP) / P]
        uNeg = [(c - aP) / P, (c - sP / 2) / P]
        uE = [(rin - 8) / P, v0, (rin - 2) / P, v1]     # pasek przy prawym brzegu zdjecia
        uW = [(lin + 2) / P, v0, (lin + 8) / P, v1]     # pasek przy lewym brzegu
        sideuv = uE
        # przod i tyl (to samo zdjecie), trzy plaszczyzny kazdy
        for face, z, rots in (("south", 8 + a, (0, 45, -45)), ("north", 8 - a, (0, 45, -45))):
            for rot, uu in zip(rots, (uC, uPos, uNeg)):
                add(face, (8 - s / 2, yb, z), (8 + s / 2, yt, z), [uu[0], v0, uu[1], v1], rot)
        add("east", (8 + a, yb, 8 - s / 2), (8 + a, yt, 8 + s / 2), uE)
        add("west", (8 - a, yb, 8 - s / 2), (8 - a, yt, 8 + s / 2), uW)
        if i == 0:
            plate("up", a, s, yt, cap_top_uv or sideuv)
        else:
            above = max((bands[i - 1][1] - bands[i - 1][0]) / 2.0 / P, 0.3)
            if above < a - 0.06:
                plate("up", a, s, yt, sideuv)
        if i == slices - 1:
            plate("down", a, s, yb, sideuv)
    return els

# ---------- prosty renderer (do podgladu) ----------
def render(els, tex_path, yaw=0, pitch=0, scale=22, size=(420, 420)):
    tex = np.asarray(Image.open(tex_path).convert('RGBA'))
    TH, TW = tex.shape[:2]
    W, Hh = size
    out = np.zeros((Hh, W, 4), dtype=np.uint8); out[..., :3] = (90, 160, 90); out[..., 3] = 255
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))
    def cam(p):
        x, y, z = p[0] - 8, p[1] - 8, p[2] - 8
        x2 = x * cy + z * sy; z2 = -x * sy + z * cy
        y2 = y * cp - z2 * sp; z3 = y * sp + z2 * cp   # z3: do kamery dodatnie = dalej? uzywamy znaku do sortowania
        return np.array([x2, y2, z3])
    quads = []
    for e in els:
        f = e["from"]; t = e["to"]
        for face, fd in e["faces"].items():
            x0, y0, z0 = f; x1, y1, z1 = t
            if face == "south":  P0 = (x0, y1, z1); E1 = (x1 - x0, 0, 0); E2 = (0, y0 - y1, 0); n = (0, 0, 1)
            elif face == "north": P0 = (x1, y1, z0); E1 = (x0 - x1, 0, 0); E2 = (0, y0 - y1, 0); n = (0, 0, -1)
            elif face == "east":  P0 = (x1, y1, z1); E1 = (0, 0, z0 - z1); E2 = (0, y0 - y1, 0); n = (1, 0, 0)
            elif face == "west":  P0 = (x0, y1, z0); E1 = (0, 0, z1 - z0); E2 = (0, y0 - y1, 0); n = (-1, 0, 0)
            elif face == "up":    P0 = (x0, y1, z0); E1 = (x1 - x0, 0, 0); E2 = (0, 0, z1 - z0); n = (0, 1, 0)
            else:                 P0 = (x0, y0, z1); E1 = (x1 - x0, 0, 0); E2 = (0, 0, z0 - z1); n = (0, -1, 0)
            P0 = np.array(P0, float); E1 = np.array(E1, float); E2 = np.array(E2, float); n = np.array(n, float)
            r = e.get("rotation")
            if r:
                th = math.radians(r["angle"]); c_, s_ = math.cos(th), math.sin(th)
                def rot(v, pt=True):
                    d = v - (np.array([8, 8, 8]) if pt else 0)
                    return np.array([d[0] * c_ + d[2] * s_, d[1], -d[0] * s_ + d[2] * c_]) + (np.array([8, 8, 8]) if pt else 0)
                P0 = rot(P0); E1 = rot(E1, False); E2 = rot(E2, False); n = rot(n, False)
            nc = cam(n + np.array([8, 8, 8])) - cam(np.array([8, 8, 8]))
            quads.append((P0, E1, E2, nc, fd["uv"]))
    # kamera patrzy wzdluz -z3? uznajmy: widoczne, gdy nc.z3 > 0 (zwrocone do kamery); gleboksc = z3 (wieksze = blizej)
    items = []
    for P0, E1, E2, nc, uv in quads:
        if nc[2] <= 1e-6: continue
        c0 = cam(P0 + E1 / 2 + E2 / 2)
        items.append((c0[2], P0, E1, E2, uv))
    items.sort(key=lambda q: q[0])
    for _, P0, E1, E2, uv in items:
        a0 = cam(P0); a1 = cam(P0 + E1) - a0; a2 = cam(P0 + E2) - a0
        # ekran: x=a[0], y=-a[1]
        def scr(v): return np.array([W / 2 + v[0] * scale, Hh / 2 - v[1] * scale])
        s0 = scr(a0); d1 = np.array([a1[0] * scale, -a1[1] * scale]); d2 = np.array([a2[0] * scale, -a2[1] * scale])
        det = d1[0] * d2[1] - d1[1] * d2[0]
        if abs(det) < 1e-6: continue
        pts = [s0, s0 + d1, s0 + d2, s0 + d1 + d2]
        xs = [p[0] for p in pts]; ys = [p[1] for p in pts]
        for py in range(max(0, int(min(ys))), min(Hh, int(max(ys)) + 2)):
            for px in range(max(0, int(min(xs))), min(W, int(max(xs)) + 2)):
                dx, dy = px + 0.5 - s0[0], py + 0.5 - s0[1]
                ss = (dx * d2[1] - dy * d2[0]) / det; tt = (d1[0] * dy - d1[1] * dx) / det
                if 0 <= ss <= 1 and 0 <= tt <= 1:
                    u = uv[0] + ss * (uv[2] - uv[0]); v = uv[1] + tt * (uv[3] - uv[1])
                    tx = min(TW - 1, max(0, int(u / 16 * TW))); ty = min(TH - 1, max(0, int(v / 16 * TH)))
                    px_ = tex[ty, tx]
                    if px_[3] > 128: out[py, px] = (px_[0], px_[1], px_[2], 255)
    return Image.fromarray(out)
