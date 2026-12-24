"""Generator modelu 3D Robcia (blok) + tekstury 64x64."""
import json, sys
from PIL import Image, ImageDraw
R = 'src/main/resources/assets/wojan_shop/'
# ---------- tekstura (1 jednostka uv = 4 px) ----------
GRAY=(172,172,182,255); WHITE=(238,238,242,255); DARK=(40,40,46,255); LAV=(138,138,154,255); BLK=(30,30,35,255)
t = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(t)
def reg(x0, y0, x1, y1, c): d.rectangle([x0*4, y0*4, x1*4-1, y1*4-1], fill=c)
reg(0,0,2,2,GRAY); reg(2,0,4,2,WHITE); reg(4,0,6,2,DARK); reg(6,0,8,2,LAV)
# gasienica (bok): poziome pasy
reg(8,0,12,4,DARK)
for y in range(0, 16, 4): d.rectangle([32, y, 47, y+1], fill=(95,95,108,255))
# ekran z oczami: region (0,4)-(8,12) = 32x32 px
reg(0,4,8,12,BLK)
def eye(cx, cy, tilt):
    pts=[(cx-5,cy-6+tilt),(cx+5,cy-6-tilt),(cx+5,cy+6-tilt),(cx-5,cy+6+tilt)]
    d.polygon(pts, fill=(245,245,248,255))
    d.polygon([(cx-2,cy-4+tilt//2),(cx+2,cy-4-tilt//2),(cx+2,cy+4-tilt//2),(cx-2,cy+4+tilt//2)], fill=(215,35,45,255))
eye(9, 4*4+14, -2); eye(23, 4*4+14, 2)
# przod korpusu: region (8,4)-(14,10)... = 24x24 px, biale z szelkami
reg(8,4,14,10,WHITE)
d.rectangle([8*4+4, 16, 8*4+6, 39], fill=LAV); d.rectangle([8*4+17, 16, 8*4+19, 39], fill=LAV)
d.rectangle([8*4+4, 16+10, 8*4+19, 16+12], fill=LAV)
d.rectangle([8*4+8, 16+16, 8*4+15, 16+22], fill=(250,250,252,255))
t.save(R+'textures/block/robcio.png')

# ---------- model ----------
els = []
def box(name, f, to, faces):
    e = {"name": name, "from": f, "to": to, "faces": {}}
    for k, (uv, ) in faces.items():
        e["faces"][k] = {"uv": uv, "texture": "#0"}
    els.append(e)
def flat(c):  # kolor plaski z regionu
    return {k: ([c[0], c[1], c[0]+1.5, c[1]+1.5],) for k in ("north","south","east","west","up","down")}
G=(0.25,0.25); W=(2.25,0.25); D=(4.25,0.25); L=(6.25,0.25)
# gasienice (strona boczna z pasami)
for nm, x0, x1, side in (("gasienica_l", 1, 5, "west"), ("gasienica_p", 11, 15, "east")):
    f = flat(D); f[side] = ([8, 0, 12, 4],)
    other = "east" if side == "west" else "west"
    f[other] = ([8, 0, 12, 4],)
    box(nm, [x0, 0, 3], [x1, 6, 13], f)
    box(nm+"_kolo", [x0+0.5 if side=="west" else x0+0.5, 0, 2.2], [x1-0.5, 4, 3], flat(D))
    box(nm+"_kolo2", [x0+0.5, 0, 13], [x1-0.5, 4, 13.8], flat(D))
# korpus
f = flat(W); f["north"] = ([8, 4, 14, 10],)
box("korpus", [5, 1, 5], [11, 8.2, 11], f)
# glowa
box("glowa", [3.5, 8, 4], [12.5, 15, 12], flat(G))
# ekran
f = flat(D); f["north"] = ([0, 4, 8, 12],)
box("ekran", [4.5, 8.8, 3.7], [11.5, 14.2, 4], f)
# dolna ramka ekranu (jasnofioletowa)
box("broda", [4, 8.2, 3.8], [12, 8.8, 4.1], flat(L))
# sluchawki
box("sluchawka_l", [2, 10, 5.5], [3.5, 13.5, 10.5], flat(W))
box("sluchawka_p", [12.5, 10, 5.5], [14, 13.5, 10.5], flat(W))
# antenki (uszy)
box("antenka_l", [6, 15, 7.5], [7.4, 16, 8.5], flat(W))
box("antenka_p", [8.6, 15, 7.5], [10, 16, 8.5], flat(W))
model = {"parent": "minecraft:block/block", "textures": {"0": "wojan_shop:block/robcio", "particle": "wojan_shop:block/robcio"}, "elements": els}
json.dump(model, open(R+'models/block/robcio.json', 'w'), indent=1)
json.dump({"parent": "wojan_shop:block/robcio"}, open(R+'models/item/robcio.json', 'w'))
json.dump({"variants": {"facing=north": {"model": "wojan_shop:block/robcio"},
                        "facing=east": {"model": "wojan_shop:block/robcio", "y": 90},
                        "facing=south": {"model": "wojan_shop:block/robcio", "y": 180},
                        "facing=west": {"model": "wojan_shop:block/robcio", "y": 270}}}, open(R+'blockstates/robcio.json', 'w'), indent=1)
# podglad
sys.path.insert(0, '/home/claude/gen'); import glass, numpy as np
tm = {"#0": np.asarray(t)}
ims = [np.asarray(glass.render(els, tm, y, 20, 17, (300, 360), (70, 90, 70))).astype(np.uint8) for y in (0, 90, 180, 270)]
Image.fromarray(np.hstack(ims)).save('/tmp/claude-0/-home-claude/95cf053c-39bc-5b5f-8f73-9a3008945b87/scratchpad/robcio_prev.png')
