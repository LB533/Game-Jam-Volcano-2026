#!/usr/bin/env python3
"""Genere assets/tilesets/tileset_printemps.png (style "Printemps pourri").

Tiles 32x32, 8 colonnes. Palette maitresse uniquement, contour 1 px #2A1420
sur les 4 voisins pour la deco, lumiere en haut a gauche.
Usage : python3 tools/gen_tileset_printemps.py [saison ...]
  saisons : printemps (defaut), ete, automne, hiver, ou "toutes".
  Les autres saisons reprennent les memes sprites avec une palette recoloree
  -> assets/tilesets/tileset_<saison>.png
"""
import math
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "assets" / "tilesets" / "tileset_printemps.png"
T, COLS, ROWS = 32, 8, 10


def hx(s):
    return (int(s[1:3], 16), int(s[3:5], 16), int(s[5:7], 16), 255)


# Palette maitresse (guide de style, section 4). "water*" = eau des marais (memes couleurs
# que le vert toxique au printemps, separees pour pouvoir devenir de la glace en hiver).
BASE = {
    "out": "#2A1420", "deep": "#1A0810", "hi": "#FFF0EC",
    "flesh_d": "#7A2232", "flesh": "#B8404A", "flesh_l": "#E07C84", "flesh_p": "#F4B8B4",
    "pale_d": "#B0A070", "pale": "#E2D6A0", "pale_l": "#F4F0D8",
    "vio_d": "#5C2862", "vio": "#8C4A8E", "vio_l": "#CC708C",
    "rot": "#CCBA4A",
    "tox_d": "#7A9A1E", "tox": "#B8D43A", "tox_l": "#E2EE68",
    "veg_d": "#1E3A24", "veg": "#426C3A",
    "water": "#7A9A1E", "water_d": "#426C3A", "water_hi": "#B8D43A", "water_hi2": "#E2EE68",
    "earth_k": "#1C0E0A", "earth_d": "#422818", "earth": "#644226", "earth_l": "#8A623C",
    "stone": "#9C8C78",
}
# Recoloration par saison (d'apres la maquette des 4 biomes). vio* = feuillage du "cerisier",
# veg*/tox_d = herbe + feuillage du chene, water* = marais.
SEASONS = {
    "printemps": {},
    "ete": {"veg_d": "#3E4A1A", "veg": "#6E7A2C", "tox_d": "#9AA040",
            "water": "#B4B65A", "water_d": "#8E9440", "water_hi": "#D4D488", "water_hi2": "#EEEAB0",
            "vio_d": "#8A2438", "vio": "#C8445A", "vio_l": "#EE8A96"},
    "automne": {"veg_d": "#4E2C14", "veg": "#7E4E22", "tox_d": "#A86A2C",
                "water": "#C8862E", "water_d": "#9A6020", "water_hi": "#E2AC52", "water_hi2": "#F2D08A",
                "vio_d": "#8C2E12", "vio": "#C85A1E", "vio_l": "#EE9440",
                "earth_d": "#2E1A0C", "earth": "#46301A", "earth_l": "#5E4026"},
    "hiver": {"veg_d": "#9AA8BC", "veg": "#D6DEE8", "tox_d": "#F2F6FA",
              "water": "#9CB2C8", "water_d": "#7890AA", "water_hi": "#C2D2E2", "water_hi2": "#E6EEF6",
              "vio_d": "#3E3452", "vio": "#62587E", "vio_l": "#9088AE"},
}
P = {}


def use_season(season):
    P.clear()
    P.update({k: hx(v) for k, v in {**BASE, **SEASONS[season]}.items()})


def tileset_path(season):
    return ROOT / "assets" / "tilesets" / f"tileset_{season}.png"


use_season("printemps")

# Index des tiles (0-based, ligne par ligne). Les arbres occupent 2x2 tiles.
EDGES = ["N", "S", "E", "W", "NE", "NW", "SE", "SW"]
INNER = ["iNE", "iNW", "iSE", "iSW"]
TILES = {}
for i, n in enumerate(["grass0", "grass1", "grass2", "grass3", "grass_fl_violet",
                       "grass_fl_yellow", "tall_grass", "dirt0",
                       "dirt1", "dirt_rocks", "marsh", "marsh_bubbles", "marsh_eggs"]):
    TILES[n] = i
for i, d in enumerate(EDGES + INNER):
    TILES["dirt_" + d] = 16 + i
    TILES["marsh_" + d] = 32 + i
for i, n in enumerate(["bush", "bush_flowers", "rock", "rock_small", "stump",
                       "mushrooms", "eggs", "sign", "log_larvae", "fence_h", "fence_v", "burrow"]):
    TILES[n] = 48 + i
TREES = {"tree_cherry": 64, "tree_oak": 66}  # coin haut gauche, bloc 2x2
BIG = dict(TREES, gate=68)                   # tous les sprites 64x64 (2x2 tiles)
for name, top in BIG.items():
    TILES[name] = top
TILECOUNT = COLS * ROWS


# ---------- outils de dessin (canvas = liste 2D de couleurs ou None) ----------

def canvas(w=T, h=T, fill=None):
    return [[fill] * w for _ in range(h)]


def put(c, x, y, col):
    if 0 <= y < len(c) and 0 <= x < len(c[0]):
        c[y][x] = col


def blob(c, cx, cy, rx, ry, tones):
    """Ellipse ombree en 3 tons (clair en haut a gauche, sombre en bas a droite)."""
    light, mid, dark = (P[t] for t in tones)
    for y in range(int(cy - ry) - 1, int(cy + ry) + 2):
        for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
            nx, ny = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
            if nx * nx + ny * ny > 1:
                continue
            v = -(nx + ny) * 0.7
            put(c, x, y, light if v > 0.35 else dark if v < -0.3 else mid)


def rect_x(c, x0, y0, x1, y1, tones):
    """Rectangle (tronc, poteau) ombre par colonnes : clair a gauche, sombre a droite."""
    light, mid, dark = (P[t] for t in tones)
    w = x1 - x0 + 1
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            f = (x - x0) / max(1, w - 1)
            put(c, x, y, light if f < 0.3 else dark if f > 0.7 else mid)


def rect_y(c, x0, y0, x1, y1, tones):
    """Rectangle (planche, rondin) ombre par lignes : clair en haut, sombre en bas."""
    light, mid, dark = (P[t] for t in tones)
    h = y1 - y0 + 1
    for y in range(y0, y1 + 1):
        f = (y - y0) / max(1, h - 1)
        for x in range(x0, x1 + 1):
            put(c, x, y, light if f < 0.3 else dark if f > 0.7 else mid)


def outline(c):
    """Contour 1 px sur les 4 voisins (jamais en diagonale)."""
    h, w = len(c), len(c[0])
    res = [row[:] for row in c]
    for y in range(h):
        for x in range(w):
            if c[y][x] is None and any(
                    0 <= y + dy < h and 0 <= x + dx < w and c[y + dy][x + dx] is not None
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                res[y][x] = P["out"]
    return res


# ---------- sol ----------

def grass(seed):
    r = random.Random(seed)
    c = canvas(fill=P["veg"])
    for _ in range(70):  # petites touffes sombres
        put(c, r.randrange(T), r.randrange(T), P["veg_d"])
    for _ in range(22):  # brins eclaires en haut, base sombre
        x, y = r.randrange(T), r.randrange(T)
        c[y][x] = P["tox_d"]
        c[(y + 1) % T][x] = P["veg_d"]
    for _ in range(4):  # brins morts
        x, y = r.randrange(T), r.randrange(T)
        c[y][x] = P["rot"]
        c[(y + 1) % T][x] = P["pale_d"]
    return c


def flower(c, x, y, petals, shade, center):
    for dx, dy in ((0, -1), (-1, 0)):
        put(c, x + dx, y + dy, P[petals])
    for dx, dy in ((1, 0), (0, 1)):
        put(c, x + dx, y + dy, P[shade])
    put(c, x, y, P[center])
    put(c, x + 1, y + 1, P["veg_d"])  # petale tombe / ombre de la tige


def grass_flowers(seed, petals, shade, center):
    c = grass(seed)
    for x, y in ((6, 7), (22, 5), (13, 18), (26, 22), (5, 26)):
        flower(c, x, y, petals, shade, center)
    put(c, 23, 8, P[shade])  # petale fane tombe
    return c


def tall_grass(seed):
    r = random.Random(seed)
    c = grass(seed)
    for _ in range(9):
        bx, by = r.randrange(3, 29), r.randrange(6, 30)
        for dx, h in ((-2, 3), (0, 5), (2, 4)):
            lean = 1 if dx > 0 else -1 if dx < 0 else 0
            for k in range(h):
                x = bx + dx + (lean if k > h // 2 else 0)
                put(c, x, by - k, P["tox_d"] if k > 0 else P["veg_d"])
            put(c, bx + dx + (lean if h > 1 else 0), by - h, P["rot"] if r.random() < 0.25 else P["tox_d"])
    return c


def dirt(seed, rocks=False):
    r = random.Random(seed)
    c = canvas(fill=P["earth"])
    for _ in range(45):
        x, y = r.randrange(T), r.randrange(T)
        c[y][x] = P["earth_d"]
        if r.random() < 0.4:
            c[y][(x + 1) % T] = P["earth_d"]
    for _ in range(30):
        c[r.randrange(T)][r.randrange(T)] = P["earth_l"]
    for _ in range(5):
        c[r.randrange(T)][r.randrange(T)] = P["earth_k"]
    if rocks:  # cailloux places a la main (pas de "visage")
        for cx, cy, rx, ry in ((8, 9, 2.5, 2), (23, 6, 1.8, 1.5), (19, 21, 3, 2.2), (6, 25, 1.8, 1.5)):
            pebble = canvas()
            blob(pebble, cx, cy, rx, ry, ("pale", "stone", "earth_d"))
            pebble = outline(pebble)
            for y in range(T):
                for x in range(T):
                    if pebble[y][x] is not None:
                        c[y][x] = pebble[y][x]
    return c


def marsh(seed):
    r = random.Random(seed)
    c = canvas(fill=P["water"])
    for _ in range(14):  # zones plus profondes
        cx, cy = r.randrange(T), r.randrange(T)
        for k in range(r.randrange(3, 7)):
            c[cy][(cx + k) % T] = P["water_d"]
    for _ in range(9):  # vaguelettes : eclat en haut, creux dessous
        x, y = r.randrange(T), r.randrange(T)
        for k in range(3):
            c[y][(x + k) % T] = P["water_hi"]
            c[(y + 1) % T][(x + k + 1) % T] = P["water_d"]
    return c


def marsh_bubbles(seed):
    c = marsh(seed)
    for cx, cy, rad in ((9, 10, 3), (22, 19, 2), (12, 24, 1)):
        for y in range(cy - rad, cy + rad + 1):
            for x in range(cx - rad, cx + rad + 1):
                d = math.hypot(x - cx, y - cy)
                if rad - 0.6 <= d <= rad + 0.4:
                    put(c, x, y, P["water_hi2"] if (x - cx) + (y - cy) < 0 else P["water_hi"])
    put(c, 8, 9, P["hi"])
    put(c, 26, 7, P["water_hi2"])  # bulle qui eclate
    put(c, 27, 6, P["water_hi"])
    return c


def eggs_cluster(c, spots, cracked):
    layer = canvas()
    for cx, cy in spots:
        blob(layer, cx, cy, 2.6, 3.2, ("pale_l", "pale", "pale_d"))
    cx, cy = cracked  # oeuf ou l'embryon se voit par transparence
    put(layer, cx, cy, P["flesh_d"])
    put(layer, cx + 1, cy, P["flesh"])
    put(layer, cx, cy + 1, P["flesh_d"])
    layer = outline(layer)
    for y in range(T):
        for x in range(T):
            if layer[y][x] is not None:
                c[y][x] = layer[y][x]
    sx, sy = spots[0]
    put(c, sx - 1, sy - 2, P["hi"])


def marsh_eggs(seed):
    c = marsh(seed)
    eggs_cluster(c, [(12, 13), (17, 12), (14, 18), (20, 17), (9, 18)], (19, 16))
    return c


# ---------- transitions herbe -> terre / marais ----------

def border(t, phase):
    t %= T
    return 9 + round(1.3 * math.sin(2 * math.pi * t / T + phase) + 0.8 * math.sin(4 * math.pi * t / T))


def is_grass(kind, x, y, phase):
    """True si le pixel est de l'herbe. kind = direction du bord (cote herbe)."""
    n = y < border(x, phase)
    s = y > T - 1 - border(x, phase + 1)
    w = x < border(y, phase + 2)
    e = x > T - 1 - border(y, phase + 3)
    return {"N": n, "S": s, "E": e, "W": w,
            "NE": n or e, "NW": n or w, "SE": s or e, "SW": s or w,
            "iNE": n and e, "iNW": n and w, "iSE": s and e, "iSW": s and w}[kind]


def transition(kind, inner, rim_grass, rims_inner):
    g = grass(1000 + len(kind))
    mask = [[is_grass(kind, x, y, 0.7) for x in range(T)] for y in range(T)]
    c = [[g[y][x] if mask[y][x] else inner[y][x] for x in range(T)] for y in range(T)]

    def dist_to_grass(x, y, d):
        return any(0 <= y + dy < T and 0 <= x + dx < T and mask[y + dy][x + dx]
                   for dx in range(-d, d + 1) for dy in range(-d, d + 1) if abs(dx) + abs(dy) <= d)

    for y in range(T):
        for x in range(T):
            if mask[y][x]:
                if any(0 <= y + dy < T and 0 <= x + dx < T and not mask[y + dy][x + dx]
                       for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    c[y][x] = P[rim_grass]
            else:
                for d, col in enumerate(rims_inner, 1):
                    if dist_to_grass(x, y, d):
                        c[y][x] = P[col]
                        break
    return c


# ---------- deco (fond transparent, contour, base en bas du tile) ----------

def bush(flowers=False):
    c = canvas()
    for cx, cy, rx, ry in ((10, 20, 7, 6), (22, 20, 7, 6), (16, 14, 8, 6), (16, 23, 11, 7)):
        blob(c, cx, cy, rx, ry, ("tox_d", "veg", "veg_d"))
    for x, y in ((20, 17), (8, 24), (24, 26)):  # feuilles mortes
        put(c, x, y, P["rot"])
    put(c, 12, 11, P["hi"])
    if flowers:
        for x, y in ((11, 15), (19, 12), (23, 19), (14, 22), (7, 19)):
            flower(c, x, y, "vio_l", "vio_d", "rot")
    return outline(c)


def rock(small=False):
    c = canvas()
    if small:
        blob(c, 16, 25.5, 7, 5, ("pale", "stone", "earth"))
        put(c, 14, 23, P["hi"])
    else:
        blob(c, 16, 22, 13, 8.5, ("pale", "stone", "earth"))
        blob(c, 13, 16, 8, 6, ("pale", "stone", "earth"))
        for x, y in ((19, 15), (20, 16), (20, 17), (21, 18), (22, 19)):  # une seule fissure
            put(c, x, y, P["earth_k"])
        for x, y in ((8, 13), (9, 13), (10, 12), (8, 14)):  # mousse
            put(c, x, y, P["veg"])
        put(c, 11, 12, P["hi"])
    return outline(c)


def stump():
    c = canvas()
    rect_x(c, 9, 15, 23, 29, ("earth_l", "earth", "earth_d"))
    for x0 in (6, 24):  # racines
        rect_x(c, x0, 26, x0 + 2, 29, ("earth_l", "earth", "earth_d"))
    blob(c, 16, 15, 7.5, 3.5, ("pale", "pale_d", "pale_d"))
    blob(c, 16, 15, 4, 1.8, ("earth_l", "earth_l", "earth_l"))
    put(c, 16, 15, P["earth_d"])
    for x, y in ((10, 22), (11, 23), (10, 24)):  # mousse
        put(c, x, y, P["veg"])
    put(c, 21, 20, P["rot"])
    return outline(c)


def log_larvae():
    c = canvas()
    rect_y(c, 4, 15, 29, 29, ("earth_l", "earth", "earth_d"))
    for x in (12, 19, 26):  # stries d'ecorce
        for y in range(18, 27):
            put(c, x, y, P["earth_d"])
    blob(c, 4.5, 22, 3.5, 7.5, ("pale", "pale_d", "pale_d"))  # bout coupe
    blob(c, 4.5, 22, 1.8, 4, ("earth_l", "earth_l", "earth_l"))
    blob(c, 20, 23, 3, 2.5, ("deep", "deep", "deep"))  # un seul trou (pas de "visage")
    # larve qui sort du trou et rampe sur le dessus du rondin
    for x, y, rx, ry in ((19, 21, 2, 2), (17, 18, 2, 2), (14, 16, 2.2, 2), (11, 14, 2, 1.8)):
        blob(c, x, y, rx, ry, ("pale_l", "pale", "pale_d"))
    for x, y in ((18, 20), (16, 17), (13, 15)):  # plis entre les anneaux
        put(c, x, y, P["pale_d"])
    put(c, 10, 14, P["flesh_d"])  # bouche
    put(c, 14, 15, P["hi"])
    for x, y in ((8, 15), (9, 15), (10, 14)):
        put(c, x, y, P["veg"])
    return outline(c)


def mushrooms():
    c = canvas()
    for x0, x1, y0, cx, cy, rx, ry in ((13, 15, 17, 14, 17, 8, 6), (21, 22, 22, 22, 22, 5, 4), (8, 9, 26, 8.5, 26, 3.5, 2.5)):
        rect_x(c, x0, y0, x1, 30, ("pale_l", "pale", "pale_d"))
        cap = canvas()
        blob(cap, cx, cy, rx, ry, ("flesh_l", "flesh", "flesh_d"))
        for y in range(T):
            for x in range(T):
                if cap[y][x] is not None and y < cy:
                    c[y][x] = cap[y][x]
    for x, y in ((11, 14), (16, 13), (13, 15), (21, 19)):  # taches pourries
        put(c, x, y, P["rot"])
    put(c, 10, 13, P["hi"])
    return outline(c)


def eggs():
    c = canvas()
    eggs_cluster(c, [(12, 24), (18, 23), (15, 18), (21, 18), (9, 19)], (20, 22))
    # eggs_cluster a deja pose le contour : les pixels transparents restent None
    return c


def sign():
    c = canvas()
    rect_x(c, 14, 17, 17, 30, ("earth_l", "earth", "earth_d"))
    rect_y(c, 5, 6, 26, 17, ("earth_l", "earth", "earth_d"))
    for x in range(5, 27):  # jointure des planches
        put(c, x, 11, P["earth_d"])
    put(c, 22, 8, P["earth_k"])  # un seul clou
    for x, y in ((7, 15), (8, 15), (8, 14), (24, 9)):  # moisissure
        put(c, x, y, P["rot"])
    return outline(c)


def fence_h():
    c = canvas()
    for y0 in (13, 21):
        rect_y(c, 0, y0, 31, y0 + 3, ("earth_l", "earth", "earth_d"))
    for x0 in (6, 22):
        rect_x(c, x0, 9, x0 + 3, 30, ("earth_l", "earth", "earth_d"))
    put(c, 14, 15, P["rot"])
    return outline(c)


def fence_v():
    c = canvas()
    rect_x(c, 14, 0, 17, 31, ("earth_l", "earth", "earth_d"))
    for y0 in (3, 19):
        rect_x(c, 11, y0, 20, y0 + 8, ("earth_l", "earth", "earth_d"))
        rect_y(c, 12, y0, 19, y0 + 1, ("pale_d", "earth_l", "earth_l"))
    put(c, 15, 14, P["rot"])
    return outline(c)


def burrow():
    """Terrier d'ou sortent les ennemis : butte de terre, trou sombre, bave toxique."""
    c = canvas()
    blob(c, 16, 23, 14, 7, ("earth_l", "earth", "earth_d"))
    blob(c, 16, 22, 7.5, 3.8, ("deep", "deep", "deep"))
    for x in range(10, 23):                    # levre du trou eclairee
        if c[19][x] == P["deep"]:
            c[18][x] = P["earth_l"]
    for x, y in ((11, 24), (12, 25), (12, 26), (20, 25), (21, 25)):  # bave qui deborde
        put(c, x, y, P["tox"])
    put(c, 12, 27, P["tox_d"])
    put(c, 11, 23, P["hi"])
    for x, y in ((5, 20), (27, 22), (24, 27)):  # mottes
        put(c, x, y, P["earth_d"])
    put(c, 7, 26, P["earth_k"])
    return outline(c)


def gate():
    """Porte en bois dans le mur de foret, piliers de pierre et lianes malades (64x64)."""
    c = canvas(64, 64)
    stone = ("pale", "stone", "earth")
    rect_x(c, 18, 16, 45, 62, ("earth_l", "earth", "earth_d"))      # battants
    for x in (24, 31, 32, 39):                                        # planches + jointure centrale
        for y in range(16, 63):
            put(c, x, y, P["earth_d"] if x not in (31, 32) else P["deep"])
    for y in (30, 52):                                                # traverses
        rect_y(c, 18, y, 45, y + 2, ("earth_l", "earth_d", "earth_k"))
    put(c, 36, 41, P["earth_k"])                                      # une seule poignee
    put(c, 36, 42, P["earth_k"])
    rect_x(c, 7, 14, 17, 62, stone)                                   # piliers
    rect_x(c, 46, 14, 56, 62, stone)
    rect_y(c, 4, 8, 59, 15, stone)                                    # linteau
    for x, y in ((12, 26), (13, 27), (51, 40), (50, 41), (10, 48)):   # fissures
        put(c, x, y, P["earth_d"])
    vine = [(5, 9), (6, 10), (7, 11), (8, 12), (8, 13), (9, 14), (9, 15), (10, 16), (10, 17), (9, 18),
            (9, 19), (10, 20), (20, 9), (21, 10), (22, 11), (22, 12), (23, 13), (23, 14), (23, 15),
            (24, 16), (24, 17), (40, 10), (41, 11), (41, 12), (42, 13), (42, 14), (55, 9), (54, 10),
            (54, 11), (53, 12), (53, 13), (54, 14), (54, 15), (55, 16), (55, 17), (55, 18), (54, 19),
            (54, 20), (55, 21), (55, 22)]
    for i, (x, y) in enumerate(vine):                                 # lianes sur le haut
        put(c, x, y, P["veg"] if i % 3 else P["tox_d"])
    for x, y in ((10, 9), (30, 9), (47, 9)):                          # fleurs corrompues
        flower(c, x, y, "vio_l", "vio_d", "rot")
    put(c, 9, 15, P["rot"])
    put(c, 6, 9, P["hi"])
    return outline(c)


def tree(kind):
    c = canvas(64, 64)
    if kind == "cherry":
        bark, leaves = ("earth", "earth_d", "earth_k"), ("vio_l", "vio", "vio_d")
        lumps = ((32, 30, 22, 13), (14, 26, 10, 9), (50, 25, 9, 9), (24, 15, 12, 9), (42, 14, 11, 8), (33, 38, 15, 6))
        spots = ((20, 20, "rot"), (21, 20, "rot"), (40, 30, "flesh_d"), (41, 31, "flesh_d"), (30, 12, "rot"),
                 (48, 22, "flesh_p"), (16, 30, "flesh_p"), (34, 24, "flesh_p"), (27, 35, "rot"))
    else:
        bark, leaves = ("earth_l", "earth", "earth_d"), ("tox_d", "veg", "veg_d")
        lumps = ((32, 29, 23, 14), (15, 24, 10, 10), (49, 24, 10, 10), (25, 13, 12, 9), (40, 12, 12, 8), (32, 38, 16, 6))
        spots = ((22, 18, "rot"), (23, 18, "rot"), (22, 19, "pale_d"), (44, 28, "rot"), (45, 28, "pale_d"),
                 (30, 33, "rot"), (12, 26, "pale_d"), (38, 9, "rot"))
    rect_x(c, 27, 38, 36, 62, bark)
    rect_x(c, 22, 57, 26, 62, bark)  # racines
    rect_x(c, 37, 58, 41, 62, bark)
    if kind == "cherry":  # tronc tordu
        rect_x(c, 25, 44, 27, 50, bark)
    for cx, cy, rx, ry in lumps:
        blob(c, cx, cy, rx, ry, leaves)
    for x, y, col in spots:
        put(c, x, y, P[col])
    for y in range(47, 54):  # ecorce fendue
        put(c, 33, y, P["earth_k"])
    put(c, 19, 12, P["hi"])
    return outline(c)


# ---------- assemblage ----------

def build():
    tiles = {
        "grass0": grass(1), "grass1": grass(2), "grass2": grass(3), "grass3": grass(4),
        "grass_fl_violet": grass_flowers(5, "vio_l", "vio_d", "rot"),
        "grass_fl_yellow": grass_flowers(6, "rot", "pale_d", "earth_l"),
        "tall_grass": tall_grass(7), "dirt0": dirt(8), "dirt1": dirt(9),
        "dirt_rocks": dirt(10, rocks=True), "marsh": marsh(11),
        "marsh_bubbles": marsh_bubbles(11), "marsh_eggs": marsh_eggs(11),
        "bush": bush(), "bush_flowers": bush(True), "rock": rock(), "rock_small": rock(True),
        "stump": stump(), "mushrooms": mushrooms(), "eggs": eggs(), "sign": sign(),
        "log_larvae": log_larvae(), "fence_h": fence_h(), "fence_v": fence_v(), "burrow": burrow(),
    }
    for d in EDGES + INNER:
        tiles["dirt_" + d] = transition(d, dirt(8), "veg_d", ["earth_d"])
        tiles["marsh_" + d] = transition(d, marsh(11), "veg_d", ["earth_d", "water_d"])

    img = Image.new("RGBA", (COLS * T, ROWS * T), (0, 0, 0, 0))

    def paste(c, index):
        ox, oy = (index % COLS) * T, (index // COLS) * T
        for y, row in enumerate(c):
            for x, col in enumerate(row):
                if col is not None:
                    img.putpixel((ox + x, oy + y), col)

    for name, c in tiles.items():
        paste(c, TILES[name])
    for name, top in BIG.items():
        big = gate() if name == "gate" else tree(name.split("_")[1])
        for ty in range(2):
            for tx in range(2):
                part = [row[tx * T:(tx + 1) * T] for row in big[ty * T:(ty + 1) * T]]
                paste(part, top + ty * COLS + tx)
    return img


def pixels(img):
    return [img.getpixel((x, y)) for y in range(img.height) for x in range(img.width)]


def check_palette(img):
    bad = {}
    for px in pixels(img):
        if px[3] == 0:
            continue
        if px[3] != 255 or px not in set(P.values()):
            bad[px] = bad.get(px, 0) + 1
    return bad


def generate(season):
    use_season(season)
    img = build()
    out = tileset_path(season)
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)
    bad = check_palette(img)
    used = {px for px in pixels(img) if px[3] == 255}
    print(f"Tileset : {out.relative_to(ROOT)} ({img.width}x{img.height}, {TILECOUNT} tiles de {T}x{T})")
    print(f"  couleurs utilisees : {len(used)} / {len(set(P.values()))} de la palette ({season})")
    if bad:
        print("ERREUR : couleurs hors palette :", bad)
        raise SystemExit(1)
    print("  OK : aucun pixel hors palette.")


def main():
    import sys
    args = sys.argv[1:] or ["printemps"]
    for season in (list(SEASONS) if args == ["toutes"] else args):
        generate(season)
    use_season("printemps")


if __name__ == "__main__":
    main()
