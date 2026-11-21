#!/usr/bin/env python3
"""Genere les maps ete / automne / hiver, sur le modele du printemps mais avec une disposition
aleatoire (chemins, marais, place, porte du boss, barrieres, terriers) pour ne pas se repeter.

Regles gardees : joueur en bas, place centrale degagee, reseau de boucles reliees entre elles,
et UNE SEULE route vers la porte du boss (le dernier troncon n'est touche par aucune boucle).
A lancer apres : python3 tools/gen_tileset_printemps.py toutes
Usage : python3 tools/gen_maps_saisons.py [dossier_apercu]
"""
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_map_printemps as gm  # noqa: E402

W, H, CX, CY = gm.W, gm.H, gm.CX, gm.CY
SEEDS = {"ete": 101, "automne": 202, "hiver": 303}


def brush(pts):
    """Cases couvertes par un chemin (pinceau 2x2 entre chaque point)."""
    cells = set()
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        for y in range(min(y0, y1), max(y0, y1) + 2):
            for x in range(min(x0, x1), max(x0, x1) + 2):
                cells.add((x, y))
    return cells


def near(cells, others, dist):
    return any(abs(x - a) <= dist and abs(y - b) <= dist for x, y in cells for a, b in others)


def route(r, a, b):
    """Relie a et b en L (horizontal puis vertical, ou l'inverse)."""
    return [a, (b[0], a[1]), b] if r.random() < 0.5 else [a, (a[0], b[1]), b]


def random_layout(r):
    """Tire une disposition valide. Renvoie None si les contraintes ne passent pas (on retente)."""
    px = r.randrange(12, 48)
    bx = r.randrange(10, 50)
    plaza = (CX - r.randint(4, 6), CY - r.randint(3, 5), CX + r.randint(3, 5), CY + r.randint(3, 5))
    x0, y0, x1, y1 = plaza

    marshes, marsh_cells = [], set()
    for qx, qy in r.sample([(0, 0), (1, 0), (0, 1), (1, 1)], 2):      # 2 marais, 2 quarts differents
        w, h = r.randint(6, 10), r.randint(4, 6)
        mx = r.randint(5, 22 - w) if qx == 0 else r.randint(38, 54 - w)
        my = r.randint(6, 15 - h) if qy == 0 else r.randint(25, 34 - h)
        rects = [(mx, my, mx + w - 1, my + h - 1)]
        if r.random() < 0.6:                                         # bout en L
            lw = r.randint(3, w - 2)
            lx = mx if r.random() < 0.5 else mx + w - lw
            rects.append((lx, my + h, lx + lw - 1, my + h + 1))
        marshes += rects
        for a, b, c, d in rects:
            marsh_cells |= {(x, y) for x in range(a, c + 1) for y in range(b, d + 1)}

    # chemin principal : joueur -> place -> ... -> carrefour J -> porte (troncon final unique)
    jy = r.randint(9, 12)
    final = [(bx - 1, jy), (bx - 1, 0)]
    low = (r.randint(5, 52), r.randint(27, 33))
    high = (r.randint(5, 52), r.randint(jy + 1, 13))
    main = [(px - 1, H - 2), (px - 1, r.randint(33, 35))]
    main += route(r, main[-1], low)[1:]
    main += route(r, low, (r.randint(x0, x1 - 1), y1 - 1))[1:]       # entree de la place (bas)
    main += route(r, main[-1], (r.randint(x0, x1 - 1), y0))[1:]      # sortie de la place (haut)
    main += route(r, main[-1], high)[1:]
    main += route(r, high, final[0])[1:] + final[1:]
    main_cells = brush(main)
    if near(main_cells, marsh_cells, 1):
        return None
    final_cells = brush(final)

    # boucles : relient deux points du reseau, jamais pres du troncon final
    paths, net = [main], [p for p in main_cells if not near({p}, final_cells, 5) and p[1] < H - 3]
    for _ in range(r.randint(3, 4)):
        for _ in range(60):
            a, b = r.choice(net), r.choice(net)
            mid = (r.randint(4, W - 6), r.randint(4, H - 6))
            pts = route(r, a, mid) + route(r, mid, b)[1:]
            cells = brush(pts)
            if abs(a[0] - b[0]) + abs(a[1] - b[1]) < 12 or near(cells, marsh_cells, 1) \
                    or near(cells, final_cells, 3) \
                    or any(not (3 <= x <= W - 4 and 3 <= y <= H - 4) for x, y in cells):
                continue
            paths.append(pts)
            net += [p for p in cells if not near({p}, final_cells, 5)]
            break

    groves = [(r.randint(8, 24), r.randint(6, 16)), (r.randint(36, 52), r.randint(6, 16)),
              (r.randint(8, 24), r.randint(24, 33)), (r.randint(36, 52), r.randint(24, 33))]
    return dict(PX=px, BX=bx, PLAZA=plaza, MARSHES=marshes, PATHS=paths, GROVES=groves)


def build(season, preview_dir):
    r = random.Random(SEEDS[season])
    for attempt in range(500):
        layout = random_layout(r)
        if not layout:
            continue
        for k, v in layout.items():
            setattr(gm, k, v)
        try:                                    # la disposition doit s'autotiler sans erreur
            g = gm.build_terrain()
            for y in range(H):
                for x in range(W):
                    if g[y][x] != "g":
                        gm.autotile(g, x, y)
        except ValueError:
            continue
        break
    else:
        raise SystemExit(f"{season} : aucune disposition valide trouvee")
    gm.SEASON = season
    gm.OUT = gm.ROOT / "assets" / "maps" / f"map_{season}.tmx"
    gm.FENCES, gm.SIGN, gm.SPAWN_WANTED = None, None, None
    gm.EXTRA_DECOR, gm.MANUAL_DECOR = {}, {}    # retouches faites a la main : printemps seulement
    gm.rng = random.Random(SEEDS[season] * 7)
    print(f"--- {season} (essai {attempt + 1}) : {len(layout['PATHS'])} chemins, "
          f"porte en x={layout['BX']}, joueur en x={layout['PX']}")
    gm.generate(preview_dir)


def main():
    preview_dir = Path(sys.argv[1]) if len(sys.argv) > 1 else None
    for season in SEEDS:
        build(season, preview_dir)


if __name__ == "__main__":
    main()
