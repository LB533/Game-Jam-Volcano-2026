#!/usr/bin/env python3
"""Genere assets/maps/map_printemps.tmx (arene du printemps, 60x40 tiles de 32 px).

A lancer apres gen_tileset_printemps.py (lit le PNG pour caler les collisions).
Usage : python3 tools/gen_map_printemps.py [dossier_apercu]
  -> si un dossier est donne, y ecrit apercu_map_printemps.png (+ version debug).
"""
import random
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
from gen_tileset_printemps import BIG, COLS, OUT as TILESET_PNG, T, TILECOUNT, TILES, TREES  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "assets" / "maps" / "map_printemps.tmx"
W, H = 60, 40
CX, CY = W // 2, H // 2          # centre de la map (en tiles)
CLEAR_RADIUS = 8.5               # zone degagee autour du centre (en tiles)
PX, PY = CX, H - 3               # le joueur apparait en bas, au debut du chemin (en tiles)
BX, BY = CX, 4                   # le boss garde la porte, en haut au bout du chemin (en tiles)
rng = random.Random(2026)

# ---------- sol ----------

def build_terrain():
    g = [["g"] * W for _ in range(H)]

    def fill(kind, x0, y0, x1, y1):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                g[y][x] = kind

    fill("d", 24, 15, 35, 24)              # place centrale (arene)
    fill("m", 7, 6, 15, 10)               # marais nord-ouest (en L)
    fill("m", 10, 11, 15, 13)
    fill("m", 43, 27, 52, 32)              # marais sud-est (en L)
    fill("m", 43, 25, 47, 26)
    for pts in PATHS:                      # chemins de 2 tiles de large
        for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
            for y in range(min(y0, y1), max(y0, y1) + 2):
                for x in range(min(x0, x1), max(x0, x1) + 2):
                    if g[y][x] == "g":
                        g[y][x] = "d"
    fix_terrain(g)
    return g


# Points = coin haut gauche du pinceau 2x2, relies en segments droits.
# Le 1er chemin va du joueur (bas) a la porte du boss (haut). Les autres forment un reseau de
# boucles reliees entre elles, qui rejoignent toutes le chemin principal AVANT le croisement (47, 11) :
# la montee finale vers la porte reste la seule route vers le boss.
PATHS = [
    [(CX - 1, H - 2), (CX - 1, 34), (12, 34), (12, 27), (24, 27), (24, 20),     # depart -> place
     (34, 20), (34, 11), (47, 11), (47, 5), (CX - 1, 5), (CX - 1, 0)],          # place -> porte
    [(12, 27), (5, 27), (5, 17), (24, 17)],                                     # boucle ouest
    [(26, 15), (26, 10), (18, 10), (18, 17)],                                   # boucle nord-ouest
    [(34, 23), (39, 23), (39, 34), (CX, 34)],                                   # boucle sud-est
    [(40, 12), (40, 16), (54, 16), (54, 34), (39, 34)],                         # grande boucle est
]


def fix_terrain(g):
    """Elargit les passages trop fins pour que l'autotile ait toujours un tile adapte."""
    changed = True
    while changed:
        changed = False
        for y in range(H):
            for x in range(W):
                k = g[y][x]
                if k == "g":
                    continue

                def other(dx, dy):
                    nx, ny = x + dx, y + dy
                    return 0 <= nx < W and 0 <= ny < H and g[ny][nx] != k

                todo = []
                if other(0, -1) and other(0, 1):
                    todo.append((0, 1))
                if other(1, 0) and other(-1, 0):
                    todo.append((1, 0))
                if not any(other(dx, dy) for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0))):
                    diag = [(dx, dy) for dx, dy in ((1, -1), (-1, -1), (1, 1), (-1, 1)) if other(dx, dy)]
                    if len(diag) > 1:
                        todo += diag
                for dx, dy in todo:
                    if g[y + dy][x + dx] == "g":
                        g[y + dy][x + dx] = k
                        changed = True


def autotile(g, x, y):
    kind = g[y][x]
    prefix = "dirt_" if kind == "d" else "marsh_"

    def other(dx, dy):
        nx, ny = x + dx, y + dy
        return 0 <= nx < W and 0 <= ny < H and g[ny][nx] != kind

    n, s, e, w = other(0, -1), other(0, 1), other(1, 0), other(-1, 0)
    if (n and s) or (e and w):
        raise ValueError(f"terrain trop fin en ({x},{y})")
    key = ("N" if n else "S" if s else "") + ("E" if e else "W" if w else "")
    if key:
        return TILES[prefix + key]
    inner = [k for k, (dx, dy) in (("iNE", (1, -1)), ("iNW", (-1, -1)), ("iSE", (1, 1)), ("iSW", (-1, 1)))
             if other(dx, dy)]
    if len(inner) > 1:
        raise ValueError(f"coin interieur double en ({x},{y})")
    if inner:
        return TILES[prefix + inner[0]]
    return None


def ground_layer(g):
    sol = [[0] * W for _ in range(H)]
    clumps = {}                                 # touffes : herbes hautes ou fleurs regroupees
    for _ in range(45):
        cx, cy = rng.randrange(W), rng.randrange(H)
        kind = rng.choice(["tall_grass", "tall_grass", "grass_fl_violet", "grass_fl_yellow"])
        for y in range(cy - 2, cy + 3):
            for x in range(cx - 2, cx + 3):
                if (x - cx) ** 2 + (y - cy) ** 2 <= 5 and rng.random() < 0.6:
                    clumps[(x, y)] = kind
    for y in range(H):
        for x in range(W):
            if g[y][x] == "g":
                r = rng.random()
                band = x < 2 or y < 2 or x >= W - 2 or y >= H - 2   # bord : herbes hautes
                name = ("tall_grass" if band and r < 0.7 else None) or clumps.get((x, y)) or (
                    "grass_fl_violet" if r < 0.02 else "grass_fl_yellow" if r < 0.04
                    else "tall_grass" if r < 0.06 else f"grass{rng.randrange(4)}")
                sol[y][x] = TILES[name]
            else:
                t = autotile(g, x, y)
                if t is None:
                    r = rng.random()
                    if g[y][x] == "d":
                        t = TILES["dirt_rocks" if r < 0.06 else "dirt0" if r < 0.55 else "dirt1"]
                    else:
                        t = TILES["marsh_bubbles" if r < 0.12 else "marsh_eggs" if r < 0.17 else "marsh"]
                sol[y][x] = t
    return sol


# ---------- deco ----------

class Decor:
    def __init__(self, g):
        self.g = g
        self.layer = [[0] * W for _ in range(H)]
        self.occ = [[False] * W for _ in range(H)]
        self.items = []  # (nom, x, y, taille, bord)

    def free(self, x, y, size, margin=1, border=False):
        for cy in range(y, y + size):
            for cx in range(x, x + size):
                if not (0 <= cx < W and 0 <= cy < H) or self.occ[cy][cx]:
                    return False
                if border:
                    continue
                if not (4 <= cx <= W - 5 and 4 <= cy <= H - 5):      # bandes de spawn ennemis
                    return False
                if self.g[cy][cx] != "g":                             # pas sur chemin/marais
                    return False
                if (cx + 0.5 - CX) ** 2 + (cy + 0.5 - CY) ** 2 < CLEAR_RADIUS ** 2:
                    return False
                if abs(cx + 0.5 - CX) < 5 and cy < 8:                 # zone du boss
                    return False
                if (cx + 0.5 - PX) ** 2 + (cy + 0.5 - PY) ** 2 < 25:  # depart du joueur
                    return False
        for cy in range(y - margin, y + size + margin):               # un tile d'air autour
            for cx in range(x - margin, x + size + margin):
                if 0 <= cx < W and 0 <= cy < H and self.occ[cy][cx] and not border:
                    return False
        return True

    def place(self, name, x, y, border=False, margin=1):
        size = 2 if name in BIG else 1
        if not self.free(x, y, size, margin, border):
            return False
        top = TILES[name]
        for dy in range(size):
            for dx in range(size):
                self.layer[y + dy][x + dx] = top + dy * COLS + dx
                self.occ[y + dy][x + dx] = True
        self.items.append((name, x, y, size, border))
        return True

    def scatter(self, name, count, x0=4, y0=4, x1=W - 5, y1=H - 5):
        placed, tries = 0, 0
        while placed < count and tries < 2000:
            tries += 1
            placed += self.place(name, rng.randint(x0, x1), rng.randint(y0, y1))
        return placed


def build_decor(g):
    d = Decor(g)
    slots = [(x, y) for x in range(0, W, 2) for y in (0, H - 2)] + \
            [(x, y) for y in range(2, H - 2, 2) for x in (0, W - 2)]
    props = ["bush"] * 4 + ["bush_flowers"] * 2 + ["rock"] * 2 + ["stump", "log_larvae"]
    d.place("gate", BX - 1, 0, border=True)                    # porte gardee par le boss, mur du haut
    for x, y in slots:                                         # bord : un arbre OU un seul prop
        if not (rng.random() < 0.5 and d.place(rng.choice(["tree_oak"] * 2 + ["tree_cherry"]), x, y, border=True)):
            cells = [(x + dx, y + dy) for dy in range(2) for dx in range(2)
                     if not d.occ[y + dy][x + dx]]
            if cells:
                d.place(rng.choice(props), *rng.choice(cells), border=True)

    for x in range(11, 16):                                    # barrieres
        d.place("fence_h", x, 24, margin=0)
    for y in range(18, 23):
        d.place("fence_v", 45, y, margin=0)
    d.place("sign", 32, 9)

    for gx, gy in ((21, 7), (44, 9), (12, 29), (35, 31)):      # bosquets
        d.scatter("tree_cherry" if (gx + gy) % 2 else "tree_oak", 1, gx - 3, gy - 3, gx + 3, gy + 3)
        d.scatter("tree_oak", 2, gx - 4, gy - 4, gx + 4, gy + 3)
        d.scatter("bush", 2, gx - 5, gy - 5, gx + 5, gy + 5)
        d.scatter("bush_flowers", 1, gx - 5, gy - 5, gx + 5, gy + 5)

    # props au bord des chemins
    edge = [(x, y) for y in range(H) for x in range(W) if g[y][x] == "g" and any(
        0 <= x + dx < W and 0 <= y + dy < H and g[y + dy][x + dx] == "d"
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
    rng.shuffle(edge)
    roadside = ["mushrooms", "rock_small", "bush_flowers", "stump", "mushrooms", "eggs", "rock_small"]
    placed = 0
    for x, y in edge:
        if placed >= 22:
            break
        placed += d.place(roadside[placed % len(roadside)], x, y)

    for name, count in (("rock", 6), ("rock_small", 6), ("stump", 4), ("mushrooms", 8),
                        ("eggs", 6), ("log_larvae", 4), ("bush", 8), ("bush_flowers", 5)):
        d.scatter(name, count)
    return d


# ---------- collisions ----------

def alpha_bbox(img, name):
    """Boite englobante des pixels opaques du sprite (pixels, relative au coin du sprite)."""
    size = 2 if name in BIG else 1
    i = TILES[name]
    ox, oy = (i % COLS) * T, (i // COLS) * T
    return img.crop((ox, oy, ox + size * T, oy + size * T)).getchannel("A").getbbox()


def collisions(g, d, img):
    objs = []
    for name, x, y, size, border in d.items:
        if name in ("mushrooms", "eggs", "burrow") or border:   # traversable, ou deja couvert par border_*
            continue
        bx0, by0, bx1, by1 = alpha_bbox(img, name)
        if name in TREES:                        # seulement le bas de l'arbre (tronc + bas du feuillage)
            by0 = by0 + (by1 - by0) * 55 // 100
            bx0, bx1 = bx0 + 12, bx1 - 12
        objs.append((name, name.split("_")[0], x * T + bx0, y * T + by0, bx1 - bx0, by1 - by0))
    for y in range(H):                           # marais : rectangles fusionnes par ligne
        x = 0
        while x < W:
            if g[y][x] == "m":
                x0 = x
                while x < W and g[y][x] == "m":
                    x += 1
                objs.append(("marsh", "marsh", x0 * T, y * T, (x - x0) * T, T))
            else:
                x += 1
    for name, rx, ry, rw, rh in (("border_top", 0, 0, W, 2), ("border_bottom", 0, H - 2, W, 2),
                                 ("border_left", 0, 2, 2, H - 4), ("border_right", W - 2, 2, 2, H - 4)):
        objs.append((name, "border", rx * T, ry * T, rw * T, rh * T))
    return merge(objs)


def merge(objs):
    """Fusionne les rectangles du meme type qui se touchent bord a bord (meme hauteur ou meme largeur)."""
    objs = list(objs)
    changed = True
    while changed:
        changed = False
        for i, a in enumerate(objs):
            for j, b in enumerate(objs):
                if i == j or a[1] != b[1]:
                    continue
                _, typ, ax, ay, aw, ah = a
                _, _, bx, by, bw, bh = b
                if ay == by and ah == bh and ax + aw == bx:
                    objs[i] = (a[0], typ, ax, ay, aw + bw, ah)
                elif ax == bx and aw == bw and ay + ah == by:
                    objs[i] = (a[0], typ, ax, ay, aw, ah + bh)
                else:
                    continue
                del objs[j]
                changed = True
                break
            if changed:
                break
    return objs


# ---------- ecriture TMX ----------

def layer_csv(layer, ground):
    rows = []
    for row in layer:
        rows.append(",".join(str(v + 1) if (ground or v) else "0" for v in row))
    return ",\n".join(rows)


def enemy_spawns(g, d):
    """Zones de spawn ennemis 2x2, chacune avec un terrier, reparties dans l'arene.
    Aucune pres du depart du joueur, du boss ou dans la zone degagee du centre."""
    zones = []
    wanted = [(22, 36), (37, 37), (24, 31), (34, 30), (18, 31), (44, 36),   # pres du joueur
              (20, 3), (40, 3), (3, 10), (56, 30), (56, 12), (3, 24),
              (6, 17),(13, 21), (21, 33), (26, 5), (36, 10), (52, 8), (45, 21), (40, 36),
               (51, 23), (6, 4), (53, 4), (5, 32), (18, 22), (42, 17), (25, 10)]              # arene
    for x0, y0 in wanted:
        for x, y in sorted(((x0 + dx, y0 + dy) for dx in range(-2, 3) for dy in range(-2, 3)),
                           key=lambda p: abs(p[0] - x0) + abs(p[1] - y0)):
            cells = [(x + i, y + j) for i in range(2) for j in range(2)]
            if all(2 <= cx < W - 2 and 2 <= cy < H - 2 and not d.occ[cy][cx] and g[cy][cx] != "m"
                   for cx, cy in cells) \
                    and (x + 1 - CX) ** 2 + (y + 1 - CY) ** 2 >= CLEAR_RADIUS ** 2 \
                    and (x + 1 - PX) ** 2 + (y + 1 - PY) ** 2 >= 6 ** 2 \
                    and (x + 1 - BX) ** 2 + (y + 1 - BY) ** 2 >= 7 ** 2:
                zones.append((x, y, 2, 2))
                d.layer[y][x] = TILES["burrow"]               # terrier visible (traversable)
                for cx, cy in cells:
                    d.occ[cy][cx] = True
                d.items.append(("burrow", x, y, 1, False))
                break
    return zones


def write_tmx(sol, decor, objs, zones):
    oid = 1
    out = ['<?xml version="1.0" encoding="UTF-8"?>',
           f'<map version="1.10" tiledversion="1.10.2" orientation="orthogonal" renderorder="right-down" '
           f'width="{W}" height="{H}" tilewidth="{T}" tileheight="{T}" infinite="0" nextlayerid="5" nextobjectid="@@">',
           ' <properties>', '  <property name="saison" value="printemps"/>', ' </properties>',
           f' <tileset firstgid="1" name="tileset_printemps" tilewidth="{T}" tileheight="{T}" '
           f'tilecount="{TILECOUNT}" columns="{COLS}">',
           f'  <image source="../tilesets/{TILESET_PNG.name}" width="{COLS * T}" height="{TILECOUNT // COLS * T}"/>',
           ' </tileset>']
    for lid, name, layer, ground in ((1, "sol", sol, True), (2, "decor", decor, False)):
        out += [f' <layer id="{lid}" name="{name}" width="{W}" height="{H}">',
                '  <data encoding="csv">', layer_csv(layer, ground), '</data>', ' </layer>']
    out.append(' <objectgroup id="3" name="collisions">')
    for name, typ, x, y, w, h in objs:
        out.append(f'  <object id="{oid}" name="{name}" type="{typ}" x="{x}" y="{y}" width="{w}" height="{h}"/>')
        oid += 1
    out.append(' </objectgroup>')
    out.append(' <objectgroup id="4" name="spawns">')
    spawns = [("player_spawn", PX * T, PY * T + T // 2, None), ("boss_spawn", BX * T, BY * T + T // 2, None)]
    spawns += [("enemy_spawn", x * T, y * T, (w, h)) for x, y, w, h in zones]
    for name, x, y, size in spawns:
        if size is None:
            out.append(f'  <object id="{oid}" name="{name}" x="{x}" y="{y}">\n   <point/>\n  </object>')
        else:
            out.append(f'  <object id="{oid}" name="{name}" x="{x}" y="{y}" width="{size[0] * T}" height="{size[1] * T}"/>')
        oid += 1
    out += [' </objectgroup>', '</map>', '']
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text("\n".join(out).replace("@@", str(oid)), encoding="utf-8")


# ---------- verification + apercu ----------

def verify(img):
    root = ET.parse(OUT).getroot()                       # leve une erreur si XML invalide
    count = int(root.find("tileset").get("tilecount"))
    non_empty = {i for i in range(count)
                 if img.crop(((i % COLS) * T, (i // COLS) * T, (i % COLS + 1) * T, (i // COLS + 1) * T))
                 .getchannel("A").getbbox()}
    layers = {}
    for layer in root.iter("layer"):
        gids = [int(v) for v in layer.find("data").text.replace("\n", "").split(",")]
        assert len(gids) == W * H, f"{layer.get('name')} : {len(gids)} cases"
        bad = {gid for gid in gids if gid and (gid - 1) not in non_empty}
        assert not bad, f"{layer.get('name')} utilise des tiles vides/inexistants : {bad}"
        layers[layer.get("name")] = gids
    for obj in root.iter("object"):
        x, y = float(obj.get("x")), float(obj.get("y"))
        w, h = float(obj.get("width", 0)), float(obj.get("height", 0))
        assert 0 <= x and 0 <= y and x + w <= W * T and y + h <= H * T, f"objet hors map : {obj.attrib}"
    groups = [g.get("name") for g in root.iter("objectgroup")]
    print(f"OK : XML valide, calques {list(layers)} + objets {groups}, "
          f"{sum(1 for _ in root.iter('object'))} objets, tous les tiles existent.")
    return layers


def render(img, layers, preview_dir):
    tiles = [img.crop(((i % COLS) * T, (i // COLS) * T, (i % COLS + 1) * T, (i // COLS + 1) * T))
             for i in range(TILECOUNT)]
    out = Image.new("RGBA", (W * T, H * T), (0, 0, 0, 255))
    for name in ("sol", "decor"):
        for k, gid in enumerate(layers[name]):
            if gid:
                out.alpha_composite(tiles[gid - 1], ((k % W) * T, (k // W) * T))
    preview_dir.mkdir(parents=True, exist_ok=True)
    out.save(preview_dir / "apercu_map_printemps.png")
    dbg = out.copy()
    draw = ImageDraw.Draw(dbg)
    root = ET.parse(OUT).getroot()
    for group in root.iter("objectgroup"):
        color = (255, 0, 0, 255) if group.get("name") == "collisions" else (0, 200, 255, 255)
        for obj in group.iter("object"):
            x, y = float(obj.get("x")), float(obj.get("y"))
            w, h = float(obj.get("width", 0)), float(obj.get("height", 0))
            if obj.find("point") is not None:
                draw.ellipse((x - 8, y - 8, x + 8, y + 8), outline=color, width=3)
            else:
                draw.rectangle((x, y, x + w - 1, y + h - 1), outline=color, width=2)
    r = CLEAR_RADIUS * T
    draw.ellipse((CX * T - r, CY * T - r, CX * T + r, CY * T + r), outline=(255, 255, 0, 255), width=2)
    dbg.save(preview_dir / "apercu_map_printemps_debug.png")
    print(f"Apercus : {preview_dir / 'apercu_map_printemps.png'} (+ _debug)")


def main():
    img = Image.open(TILESET_PNG).convert("RGBA")
    g = build_terrain()
    sol = ground_layer(g)
    d = build_decor(g)
    objs = collisions(g, d, img)
    zones = enemy_spawns(g, d)
    write_tmx(sol, d.layer, objs, zones)
    print(f"Spawns ennemis : {len(zones)} zones")
    counts = {}
    for name, *_ in d.items:
        counts[name] = counts.get(name, 0) + 1
    print(f"Map : {OUT.relative_to(ROOT)} ({W}x{H}), deco : {counts}")
    layers = verify(img)
    if len(sys.argv) > 1:
        render(img, layers, Path(sys.argv[1]))


if __name__ == "__main__":
    main()
