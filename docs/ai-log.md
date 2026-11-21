# AI usage log

| Date & time | Tool | Purpose | Files / assets concerned | Human review |
|---|---|---|---|---|
| 2026-11-20 | Claude | Move `hero/` and `enemies/` into `entity/`, add `Entity` base class and `EntityFactory` skeleton | `entity/Entity.java`, `entity/EntityFactory.java`, `entity/hero/`, `entity/enemies/`, `CLAUDE.md` | To review |
| 2026-11-21 | Claude | Propose Entity move, hitbox, damage/invincibility, heal, melee attack; review student code | `entity/Entity.java` | Written by hand from the proposal, reviewed, compiles |
| 2026-11-21 | Claude | Generate spring larva pixel-art sprite sheet (4 frames, 32x32) | `assets/sprites/enemies/enemies.png` | Chosen among several outputs, kept as is |
| 2026-11-21 | Claude | Write enemies atlas by hand, verified with libGDX parser | `assets/sprites/enemies/enemies.atlas` | Checked frames load correctly |
| 2026-11-21 | Claude | Propose enemy architecture (type + behavior + atlas animation), review student code, clean up EntityFactory | `entity/enemies/*`, `entity/EntityFactory.java` | Written by hand from the proposal, reviewed, compiles |
| 2026-11-21 | Claude | Review entity package; fix larva contact damage, hitbox size, add Entity.setPosition | `entity/enemies/Enemy.java`, `entity/Entity.java` | Reviewed diff, compiles |
