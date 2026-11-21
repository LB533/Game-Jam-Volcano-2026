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
from gen_tileset_printemps import BIG, COLS, T, TILECOUNT, TILES, TREES, tileset_path  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
W, H = 60, 40
CX, CY = W // 2, H // 2          # centre de la map (en tiles)
CLEAR_RADIUS = 8.5               # zone degagee autour du centre (en tiles)

# Disposition de la map. Les valeurs ci-dessous = le printemps (fait a la main).
# gen_maps_saisons.py remplace ces variables par une disposition aleatoire pour les autres saisons.
SEASON = "printemps"
SEASON_EN = {"printemps": "spring", "ete": "summer", "automne": "autumn", "hiver": "winter"}
NEXT_SEASON = {"printemps": "ete", "ete": "automne", "automne": "hiver", "hiver": None}  # ordre des niveaux
OUT = ROOT / "assets" / "maps" / "map_printemps.tmx"
PX, PY = CX, H - 3               # le joueur apparait en bas, au debut du chemin (en tiles)
BX, BY = CX, 4                   # le boss garde la porte, en haut au bout du chemin (en tiles)
PLAZA = (24, 15, 35, 24)         # place centrale (x0, y0, x1, y1)
MARSHES = [(7, 6, 15, 10), (10, 11, 15, 13), (43, 27, 52, 32), (43, 25, 47, 26)]
FENCES = [("fence_h", [(x, 24) for x in range(11, 16)]), ("fence_v", [(45, y) for y in range(18, 23)])]
SIGN = (32, 9)
GROVES = ((21, 7), (44, 9), (12, 29), (35, 31))
SPAWN_WANTED = [(22, 36), (37, 37), (24, 31), (34, 30), (18, 31), (44, 36),   # pres du joueur
                (20, 3), (40, 3), (3, 10), (56, 30), (56, 12), (3, 24),
                (6, 17), (13, 21), (21, 33), (26, 5), (36, 10), (52, 8), (45, 21), (40, 36),
                (51, 23), (6, 4), (53, 4), (5, 32), (18, 22), (42, 17), (25, 10)]   # arene
# Tiles poses a la main dans Tiled avec le tileset externe flood1 (assets/tilesets/flood1.tsx),
# remis a chaque generation : (x, y) -> gid brut (avec les bits de retournement de Tiled).
EXTRA_TSX, EXTRA_FIRSTGID = "flood1.tsx", TILECOUNT + 1
EXTRA_DECOR = {(59, 5): 0x60000000 | 1114, (59, 6): 565, (59, 19): 1481, (59, 22): 1481,
               (59, 24): 0x60000000 | 1114, (59, 26): 0x60000000 | 285}
# Props ajoutes a la main dans Tiled sur le bord (gid du tileset de la saison), remis eux aussi.
MANUAL_DECOR = {(59, 33): 49, (47, 38): 53, (38, 39): 49, (40, 39): 53, (44, 39): 51,
                (50, 39): 53, (55, 39): 53}
rng = random.Random(2026)

# ---------- sol ----------

def build_terrain():
    g = [["g"] * W for _ in range(H)]

    def fill(kind, x0, y0, x1, y1):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                g[y][x] = kind

    fill("d", *PLAZA)                      # place centrale (arene)
    for rect in MARSHES:                   # marais (rectangles, assembles en L)
        fill("m", *rect)
    for pts in PATHS:                     # chemins de 2 tiles de large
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
                if abs(cx + 0.5 - BX) < 5 and cy < 8:                 # zone du boss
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

    fences = FENCES
    if fences is None:                                         # barrieres a une place libre au hasard
        fences = []
        for name, (dx, dy) in (("fence_h", (1, 0)), ("fence_v", (0, 1))):
            for _ in range(300):
                x, y = rng.randint(4, W - 10), rng.randint(4, H - 10)
                cells = [(x + k * dx, y + k * dy) for k in range(5)]
                if all(d.free(cx, cy, 1, 1) for cx, cy in cells):
                    fences.append((name, cells))
                    break
    for name, cells in fences:                                 # barrieres (en entier ou pas du tout)
        if all(d.free(x, y, 1, 0) for x, y in cells):
            for x, y in cells:
                d.place(name, x, y, margin=0)
    if SIGN:
        d.place("sign", *SIGN)
    else:
        d.scatter("sign", 1)

    for gx, gy in GROVES:                                      # bosquets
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

    # porte d'entree derriere le joueur (decor, pour l'ambiance) : posee en dernier, en liberant
    # sa place sur le bord, pour ne pas changer le tirage du reste de la map
    gx, gy = PX - 1, H - 2
    for item in list(d.items):
        name, x, y, size, border = item
        cells = [(x + i, y + j) for i in range(size) for j in range(size)]
        if border and any(gx <= cx < gx + 2 and gy <= cy < gy + 2 for cx, cy in cells):
            d.items.remove(item)
            for cx, cy in cells:
                d.layer[cy][cx], d.occ[cy][cx] = 0, False
    d.place("gate", gx, gy, border=True)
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

def layer_csv(layer, ground, raw=None):
    """raw : {(x, y): gid brut} qui remplace la case (tiles du tileset externe)."""
    raw = raw or {}
    rows = []
    for y, row in enumerate(layer):
        rows.append(",".join(str(raw[(x, y)]) if (x, y) in raw else str(v + 1) if (ground or v) else "0"
                             for x, v in enumerate(row)))
    return ",\n".join(rows)


def enemy_spawns(g, d):
    """Zones de spawn ennemis 2x2, chacune avec un terrier, reparties dans l'arene.
    Aucune pres du depart du joueur, du boss ou dans la zone degagee du centre."""
    zones = []
    wanted = SPAWN_WANTED
    if wanted is None:                     # au hasard : 6 pres du joueur, le reste partout, espaces
        wanted = []
        while len(wanted) < 6:
            x, y = PX + rng.randint(-14, 14), PY + rng.randint(-10, 0)
            if 6 <= ((x - PX) ** 2 + (y - PY) ** 2) ** 0.5 <= 12:
                wanted.append((x, y))
        for _ in range(400):
            if len(wanted) >= 28:
                break
            x, y = rng.randint(3, W - 5), rng.randint(3, H - 5)
            if all(abs(x - a) + abs(y - b) >= 7 for a, b in wanted):
                wanted.append((x, y))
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
           f'width="{W}" height="{H}" tilewidth="{T}" tileheight="{T}" infinite="0" nextlayerid="6" nextobjectid="@@">',
           ' <properties>', f'  <property name="season" value="{SEASON_EN[SEASON]}"/>', ' </properties>',
           f' <tileset firstgid="1" name="tileset_{SEASON}" tilewidth="{T}" tileheight="{T}" '
           f'tilecount="{TILECOUNT}" columns="{COLS}">',
           f'  <image source="../tilesets/{tileset_path(SEASON).name}" width="{COLS * T}" height="{TILECOUNT // COLS * T}"/>',
           ' </tileset>']
    if EXTRA_DECOR:
        out.append(f' <tileset firstgid="{EXTRA_FIRSTGID}" source="../tilesets/{EXTRA_TSX}"/>')
    for lid, name, layer, ground in ((1, "ground", sol, True), (2, "decor", decor, False)):
        out += [f' <layer id="{lid}" name="{name}" width="{W}" height="{H}">',
                '  <data encoding="csv">', layer_csv(layer, ground, None if ground else {**MANUAL_DECOR, **EXTRA_DECOR}),
                '</data>', ' </layer>']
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
    out.append(' </objectgroup>')
    out.append(' <objectgroup id="5" name="gates">')         # zones devant les portes
    # Proprietes perso des portes (meme format que les sorties de l'autre projet) :
    # map = map suivante, spawn = objet ou apparaitre, type = exit/victory/entrance
    nxt = NEXT_SEASON[SEASON]
    exit_props = {"map": f"maps/map_{nxt}.tmx", "spawn": "player_spawn", "type": "exit"} if nxt else \
                 {"map": "", "spawn": "", "type": "victory"}
    entry_props = {"map": "", "spawn": "", "type": "entrance"}
    for name, gx, gy, props in (("exit_gate", BX - 1, 2, exit_props), ("entry_gate", PX - 1, H - 3, entry_props)):
        out.append(f'  <object id="{oid}" name="{name}" x="{gx * T}" y="{gy * T}" width="{2 * T}" height="{T}">')
        out.append('   <properties>')
        out += [f'    <property name="{k}" value="{v}"/>' for k, v in props.items()]
        out += ['   </properties>', '  </object>']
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
        gids = [int(v) & 0x0FFFFFFF for v in layer.find("data").text.replace("\n", "").split(",")]
        assert len(gids) == W * H, f"{layer.get('name')} : {len(gids)} cases"
        extra = ROOT / "assets" / "tilesets" / EXTRA_TSX
        bad = {gid for gid in gids if gid and (gid - 1) not in non_empty
               and not (EXTRA_DECOR and gid >= EXTRA_FIRSTGID and extra.exists())}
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
    for name in ("ground", "decor"):
        for k, gid in enumerate(layers[name]):
            if gid and gid <= TILECOUNT:
                out.alpha_composite(tiles[gid - 1], ((k % W) * T, (k // W) * T))
    if EXTRA_DECOR:                              # tiles du tileset externe (avec retournements Tiled)
        src = Image.open(ROOT / "assets" / "tilesets" / "flood1.png").convert("RGBA")
        for (x, y), raw in EXTRA_DECOR.items():
            local = (raw & 0x0FFFFFFF) - EXTRA_FIRSTGID
            tile = src.crop(((local % 60) * T, (local // 60) * T, (local % 60 + 1) * T, (local // 60 + 1) * T))
            if raw & 0x20000000:
                tile = tile.transpose(Image.Transpose.TRANSPOSE)
            if raw & 0x80000000:
                tile = tile.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
            if raw & 0x40000000:
                tile = tile.transpose(Image.Transpose.FLIP_TOP_BOTTOM)
            out.alpha_composite(tile, (x * T, y * T))
    preview_dir.mkdir(parents=True, exist_ok=True)
    out.save(preview_dir / f"apercu_map_{SEASON}.png")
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
    dbg.save(preview_dir / f"apercu_map_{SEASON}_debug.png")
    print(f"Apercus : {preview_dir / f'apercu_map_{SEASON}.png'} (+ _debug)")


def main():
    generate(Path(sys.argv[1]) if len(sys.argv) > 1 else None)


def generate(preview_dir=None):
    img = Image.open(tileset_path(SEASON)).convert("RGBA")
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
    print(f"Map : {OUT.name} ({W}x{H}), deco : {counts}")
    layers = verify(img)
    if preview_dir:
        render(img, layers, preview_dir)


if __name__ == "__main__":
    main()
