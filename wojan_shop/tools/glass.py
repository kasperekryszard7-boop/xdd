"""Szklanka: osmioboczny, lekko zwezajacy sie ku dolowi kubek z pustym srodkiem."""
import math
import numpy as np
from PIL import Image

T22 = math.tan(math.radians(22.5))
R4 = lambda v: round(float(v), 4)

def build(uv_img, H=11.0, a_t=2.6, a_b=2.1, wall=0.4, base=1.0, N=8, NI=6):
    """uv_img=(x0,x1) obraz szkla w jednostkach uv (0..16) na teksturze #0. Zwraca liste elementow."""
    x0, x1 = uv_img
    c = (x0 + x1) / 2.0
    k = ((x1 - x0) / 2.0) / a_t     # jednostek uv na jednostke modelu (poziomo)
    els = []

    def add(face, f, t, uv, tex="#0", rot=0):
        e = {"from": [R4(v) for v in f], "to": [R4(v) for v in t],
             "faces": {face: {"uv": [R4(v) for v in uv], "texture": tex}}}
        if rot:
            e["rotation"] = {"origin": [8, 8, 8], "axis": "y", "angle": rot}
        els.append(e)

    A = lambda y: a_b + (a_t - a_b) * (y / H)
    FULL = [0, 0, 16, 16]

    # ---- sciana zewnetrzna (tekstura #0 owinieta) ----
    hs = H / N
    for i in range(N):
        yt = H - i * hs; yb = yt - hs
        a = A((yt + yb) / 2); s = 2 * a * T22
        v0 = i * 16.0 / N; v1 = v0 + 16.0 / N
        uC = [c - k * s / 2, c + k * s / 2]
        uP = [c + k * s / 2, c + k * a]
        uN = [c - k * a, c - k * s / 2]
        uE = [x1 - 0.9, x1 - 0.3]
        uW = [x0 + 0.3, x0 + 0.9]
        for face, z in (("south", 8 + a), ("north", 8 - a)):
            for rot, uu in ((0, uC), (45, uP), (-45, uN)):
                add(face, (8 - s / 2, yb, z), (8 + s / 2, yt, z), [uu[0], v0, uu[1], v1], "#0", rot)
        add("east", (8 + a, yb, 8 - s / 2), (8 + a, yt, 8 + s / 2), [uE[0], v0, uE[1], v1], "#0")
        add("west", (8 - a, yb, 8 - s / 2), (8 - a, yt, 8 + s / 2), [uW[0], v0, uW[1], v1], "#0")
    a_top_out = A(H - hs / 2)

    # ---- sciana wewnetrzna (zwrocona do srodka, szyba #1) ----
    hi = (H - base) / NI
    for i in range(NI):
        yt = H - i * hi; yb = yt - hi
        a = A((yt + yb) / 2) - wall; s = 2 * a * T22
        for face, z in (("north", 8 + a), ("south", 8 - a)):
            for rot in (0, 45, -45):
                add(face, (8 - s / 2, yb, z), (8 + s / 2, yt, z), FULL, "#1", rot)
        add("west", (8 + a, yb, 8 - s / 2), (8 + a, yt, 8 + s / 2), FULL, "#1")
        add("east", (8 - a, yb, 8 - s / 2), (8 - a, yt, 8 + s / 2), FULL, "#1")
    a_top_in = a_top_out - wall

    # ---- plyty (osmiokat z prostokatow) ----
    def plate(face, a, y):
        s = 2 * a * T22; h = (a - s / 2) / math.sqrt(2); dy = 0.003 if face == "up" else -0.003
        add(face, (8 - a, y, 8 - s / 2), (8 + a, y, 8 + s / 2), FULL, "#1")
        add(face, (8 - s / 2, y, 8 - a), (8 + s / 2, y, 8 + a), FULL, "#1")
        for ang in (45, -45):
            add(face, (8 - s / 2, y + dy, 8 + a - h), (8 + s / 2, y + dy, 8 + a), FULL, "#1", ang)
            add(face, (8 - s / 2, y + dy, 8 - a), (8 + s / 2, y + dy, 8 - a + h), FULL, "#1", ang)
    plate("down", A(hs / 2), 0.0)                      # spod
    plate("up", A(H - hi * NI + hi / 2) - wall, base)  # podloga srodka

    # ---- brzeg (gorna obrecz) ----
    so = 2 * a_top_out * T22; si = 2 * a_top_in * T22; w = (so + si) / 2
    yr = H + 0.0
    rects = [  # (from, to, rot)
        ((8 - w / 2, yr, 8 + a_top_in), (8 + w / 2, yr, 8 + a_top_out), 0),
        ((8 - w / 2, yr, 8 - a_top_out), (8 + w / 2, yr, 8 - a_top_in), 0),
        ((8 + a_top_in, yr, 8 - w / 2), (8 + a_top_out, yr, 8 + w / 2), 0),
        ((8 - a_top_out, yr, 8 - w / 2), (8 - a_top_in, yr, 8 + w / 2), 0),
        ((8 - w / 2, yr, 8 + a_top_in), (8 + w / 2, yr, 8 + a_top_out), 45),
        ((8 - w / 2, yr, 8 + a_top_in), (8 + w / 2, yr, 8 + a_top_out), -45),
        ((8 - w / 2, yr, 8 - a_top_out), (8 + w / 2, yr, 8 - a_top_in), 45),
        ((8 - w / 2, yr, 8 - a_top_out), (8 + w / 2, yr, 8 - a_top_in), -45),
    ]
    for f, t, rot in rects:
        add("up", f, t, FULL, "#1", rot)
    return els

# ---------- renderer z mieszaniem alfa i wieloma teksturami ----------
def render(els, texmap, yaw=0, pitch=0, scale=26, size=(420, 420), bg=(120, 150, 120)):
    W, Hh = size
    out = np.zeros((Hh, W, 3), dtype=float); out[:] = bg
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))
    ctr = np.array([8., 5.5, 8.])
    def cam(p):
        x, y, z = p[0] - ctr[0], p[1] - ctr[1], p[2] - ctr[2]
        x2 = x * cy + z * sy; z2 = -x * sy + z * cy
        y2 = y * cp - z2 * sp; z3 = y * sp + z2 * cp
        return np.array([x2, y2, z3])
    items = []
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
            if nc[2] <= 1e-6: continue
            c0 = cam(P0 + E1 / 2 + E2 / 2)
            items.append((c0[2], P0, E1, E2, fd["uv"], fd["texture"]))
    items.sort(key=lambda q: q[0])
    for _, P0, E1, E2, uv, tn in items:
        tex = texmap[tn]; TH, TW = tex.shape[:2]
        a0 = cam(P0); a1 = cam(P0 + E1) - a0; a2 = cam(P0 + E2) - a0
        s0 = np.array([W / 2 + a0[0] * scale, Hh / 2 - a0[1] * scale])
        d1 = np.array([a1[0] * scale, -a1[1] * scale]); d2 = np.array([a2[0] * scale, -a2[1] * scale])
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
                    p = tex[ty, tx]; al = p[3] / 255.0
                    if al > 0: out[py, px] = out[py, px] * (1 - al) + p[:3] * al
    return Image.fromarray(out.astype('uint8'))


def liquid(fill=8.5, H=11.0, a_t=2.6, a_b=2.1, wall=0.4, base=1.0, NS=4, tex="#2", margin=0.07):
    """Plyn wewnatrz szklanki: slupek osmioboczny od dna do poziomu `fill` + powierzchnia."""
    els = []
    FULL = [0, 0, 16, 16]
    A = lambda y: a_b + (a_t - a_b) * (y / H)

    def add(face, f, t, uv, rot=0):
        e = {"from": [R4(v) for v in f], "to": [R4(v) for v in t],
             "faces": {face: {"uv": [R4(v) for v in uv], "texture": tex}}}
        if rot:
            e["rotation"] = {"origin": [8, 8, 8], "axis": "y", "angle": rot}
        els.append(e)

    hs = (fill - base) / NS
    for i in range(NS):
        yb = base + i * hs; yt = yb + hs
        a = A((yb + yt) / 2) - wall - margin; s = 2 * a * T22
        v0 = 16.0 - (yt - base) / (fill - base) * 16.0; v1 = v0 + 16.0 / NS
        SV = [0, v0, 16, v1]
        for face, z in (("south", 8 + a), ("north", 8 - a)):
            for rot in (0, 45, -45):
                add(face, (8 - s / 2, yb, z), (8 + s / 2, yt, z), SV, rot)
        add("east", (8 + a, yb, 8 - s / 2), (8 + a, yt, 8 + s / 2), SV)
        add("west", (8 - a, yb, 8 - s / 2), (8 - a, yt, 8 + s / 2), SV)
    a = A(fill - hs / 2) - wall - margin; s = 2 * a * T22; h = (a - s / 2) / math.sqrt(2); y = fill
    add("up", (8 - a, y, 8 - s / 2), (8 + a, y, 8 + s / 2), FULL)
    add("up", (8 - s / 2, y, 8 - a), (8 + s / 2, y, 8 + a), FULL)
    for ang in (45, -45):
        add("up", (8 - s / 2, y + 0.003, 8 + a - h), (8 + s / 2, y + 0.003, 8 + a), FULL, ang)
        add("up", (8 - s / 2, y + 0.003, 8 - a), (8 + s / 2, y + 0.003, 8 - a + h), FULL, ang)
    return els
