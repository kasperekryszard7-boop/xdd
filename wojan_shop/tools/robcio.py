"""Generator modelu 3D Robcia (blok) + tekstury 64x64 - wedlug screenow z gry."""
import json, sys
from PIL import Image, ImageDraw
R = 'src/main/resources/assets/wojan_shop/'
t = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(t)
def rect(x0, y0, x1, y1, c): d.rectangle([x0, y0, x1-1, y1-1], fill=c)   # w pikselach, x1/y1 wylacznie
WHITE=(232,232,240,255); LAV=(150,150,172,255); DLAV=(98,98,124,255); SIDE=(192,192,206,255); CAV=(50,52,70,255)
# regiony 8x8 px (2x2 jednostki uv): (0,0)=lawendowy (2,0)=bialy (4,0)=ciemny (6,0)=szyja (8,0)=ucho z boku (10,0)=bok korpusu (12,0)... 
rect(0,0,8,8,LAV); rect(8,0,16,8,WHITE); rect(16,0,24,8,(30,30,36,255)); rect(24,0,32,8,DLAV)
rect(32,0,40,8,WHITE); rect(35,3,38,6,LAV)           # ucho: zewnetrzna sciana z szarym kwadratem
rect(40,0,48,8,SIDE); rect(16,8,24,16,CAV); rect(24,8,32,16,(178,178,198,255))  # bok korpusu, wnetrze, antena
# gasienica: pasy poziome (48..64,0..16) i pionowe (48..64,16..32)
for y in range(16):
    c = (36,38,56,255) if y % 4 < 3 else (118,124,156,255)
    rect(48,y,64,y+1,c)
for x in range(16):
    c = (36,38,56,255) if x % 4 < 3 else (118,124,156,255)
    rect(48+x,16,48+x+1,32,c)
# gradient boku glowy (0..16, 16..32): jasny gora -> lawendowy dol
for y in range(16):
    k = y/15.0; c = tuple(int(a+(b-a)*k) for a,b in zip((214,214,224),(150,150,172))) + (255,)
    rect(0,16+y,16,17+y,c)
# ekran (0,32)-(32,58): czarny z zoltymi oczami
rect(0,32,32,58,(14,14,18,255))
for cx in (8,23):
    rect(cx-5,34,cx+5,47,(245,245,248,255)); rect(cx-2,37,cx+2,45,(240,165,20,255))
# przod korpusu (32,16)-(48,44): jasny z szelkami
rect(32,16,48,44,WHITE)
rect(32,16,36,44,DLAV); rect(44,16,48,44,DLAV)                 # szelki pionowe
rect(36,26,44,28,DLAV); rect(36,16,44,19,(170,170,192,255))     # pasek, gorna plytka
rect(37,35,43,40,(250,250,252,255)); rect(36,40,44,44,(176,176,196,255))
t.save(R+'textures/block/robcio.png')

els = []
def uvr(x0, y0, x1, y1): return [x0/4.0, y0/4.0, x1/4.0, y1/4.0]
REG = {"lav": (0,0,8,8), "white": (8,0,16,8), "dark": (16,0,24,8), "neck": (24,0,32,8), "ear": (32,0,40,8),
       "side": (40,0,48,8), "cav": (16,8,24,16), "ant": (24,8,32,16), "hb": (48,0,64,16), "vb": (48,16,64,32), "grad": (0,16,16,32)}
def box(name, f, to, base, over=None, rot=None):
    faces = {}
    for k in ("north","south","east","west","up","down"):
        r = (over or {}).get(k, base); faces[k] = {"uv": uvr(*REG[r]) if isinstance(r, str) else uvr(*r), "texture": "#0"}
    e = {"name": name, "from": f, "to": to, "faces": faces}
    if rot: e["rotation"] = rot
    els.append(e)
# ---- gasienice (pierscien: gora, dol, przod, tyl, rogi, wnetrze) ----
for nm, x0, x1 in (("gl", 3.95, 5.95), ("gp", 10.05, 12.05)):
    ov = lambda: {"east": "vb", "west": "vb", "up": "hb", "down": "hb", "north": "hb", "south": "hb"}
    side = {"east": "vb", "west": "vb"}
    for tag, (y0, y1, z0, z1) in (("a", (4.8, 5.8, 5.6, 10.4)), ("e", (0.0, 1.0, 5.6, 10.4)),
                                  ("b1", (4.4, 4.8, 5.0, 6.0)), ("b2", (4.4, 4.8, 10.0, 11.0)),
                                  ("c1", (1.4, 4.4, 4.5, 5.5)), ("c2", (1.4, 4.4, 10.5, 11.5)),
                                  ("d1", (1.0, 1.4, 5.0, 6.0)), ("d2", (1.0, 1.4, 10.0, 11.0))):
        box(nm+"_"+tag, [x0, y0, z0], [x1, y1, z1], "hb", dict(side, up="hb", down="hb"))
    box(nm+"_wnetrze", [x0+0.5, 1.0, 5.4], [x1-0.5, 4.8, 10.6], "cav")
# piasty kol (biale, wystaja z wnetrza)
box("piasta_l", [4.6, 1.8, 6.6], [5.4, 4.0, 9.4], "white")
box("piasta_p", [10.6, 1.8, 6.6], [11.4, 4.0, 9.4], "white")
# ---- korpus, szyja, glowa ----
box("korpus", [5.95, 1.0, 6.0], [10.05, 7.5, 10.0], "side", {"north": (32,16,48,44), "south": "side"})
box("szyja", [6.2, 7.3, 6.3], [9.8, 8.0, 9.7], "neck")
box("glowa", [4.55, 7.9, 4.5], [11.45, 13.7, 11.5], "grad", {"up": "white", "down": "lav"})
box("ekran", [5.0, 8.4, 4.4], [11.0, 13.2, 4.5], "dark", {"north": (0,32,32,58)})
box("ucho_l", [3.4, 9.2, 6.5], [4.55, 12.1, 9.5], "white", {"west": "ear"})
box("ucho_p", [11.45, 9.2, 6.5], [12.6, 12.1, 9.5], "white", {"east": "ear"})
# ---- antenki (cienkie, lekko rozchylone) ----
box("antena_l", [6.8, 13.7, 7.7], [7.3, 14.8, 8.3], "ant")
box("antena_p", [8.7, 13.7, 7.7], [9.2, 14.8, 8.3], "ant")
box("antena_l2", [6.3, 14.8, 7.7], [6.8, 15.8, 8.3], "ant")
box("antena_p2", [9.2, 14.8, 7.7], [9.7, 15.8, 8.3], "ant")
box("antena_l_czub", [5.3, 15.5, 7.7], [6.8, 16.0, 8.3], "ant")
box("antena_p_czub", [9.2, 15.5, 7.7], [10.7, 16.0, 8.3], "ant")
model = {"parent": "minecraft:block/block", "textures": {"0": "wojan_shop:block/robcio", "particle": "wojan_shop:block/robcio"}, "elements": els}
json.dump(model, open(R+'models/block/robcio.json', 'w'), indent=1)
sys.path.insert(0, '/home/claude/gen'); import glass, numpy as np
tm = {"#0": np.asarray(t)}
ims = [np.asarray(glass.render(els, tm, y, 20, 17, (300, 360), (70, 90, 70))).astype(np.uint8) for y in (180, 90, 0, 45)]
Image.fromarray(np.hstack(ims)).save('/tmp/claude-0/-home-claude/95cf053c-39bc-5b5f-8f73-9a3008945b87/scratchpad/robcio_prev.png')
