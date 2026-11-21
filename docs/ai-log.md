# AI usage log

| Date & time | Tool | Purpose | Files / assets concerned | Human review |
|---|---|---|---|---|
| 2026-11-20 | Claude | Move `hero/` and `enemies/` into `entity/`, add `Entity` base class and `EntityFactory` skeleton | `entity/Entity.java`, `entity/EntityFactory.java`, `entity/hero/`, `entity/enemies/`, `CLAUDE.md` | To review |
| 2026-11-21 09:15 | Claude | Replace libGDX logo with a square moved by ZQSD | `core/src/main/java/io/github/gamejam/GameJam2026/Main.java` | To review |
| 2026-11-21 09:30 | Claude | Fix ZQSD on AZERTY (use physical W/A keys) | `core/src/main/java/io/github/gamejam/GameJam2026/Main.java` | To review |
| 2026-11-21 09:50 | Claude | Generate `hero.atlas` from the samurai sheet (sprite detection script) and draw the idle sprite instead of the square | `assets/sprites/hero/hero.atlas`, `Main.java` | To review |
| 2026-11-21 10:20 | Claude | Split hero code: `Main` wiring, `GameScreen`, `GameInput`, `Hero`, `HeroAnimations`; atlas regions renamed per animation | `Main.java`, `screens/GameScreen.java`, `input/GameInput.java`, `entity/hero/*`, `assets/sprites/hero/hero.atlas` | To review |
| 2026-11-21 10:40 | Claude | Allow slow movement (30% speed) while the hero attacks | `entity/hero/Hero.java` | To review |
| 2026-11-21 11:00 | Claude | Add entity hitbox, hero hitbox and F1 debug overlay (`DebugRenderer`) | `entity/Entity.java`, `entity/hero/Hero.java`, `input/GameInput.java`, `screens/GameScreen.java`, `ui/DebugRenderer.java` | To review |
| 2026-11-21 11:30 | Claude | Add top-left pixel heart + segmented health bar HUD and F1+H debug damage key | `ui/HealthBar.java`, `screens/GameScreen.java`, `input/GameInput.java` | To review |
| 2026-11-21 12:00 | Claude | Add camera + ExtendViewport so the world, health bar and debug overlay scale with window/fullscreen | `screens/GameScreen.java`, `ui/HealthBar.java`, `ui/DebugRenderer.java` | To review |
| 2026-11-21 12:40 | Claude | 3-hit combo (slash, slash, thrust) with input buffer and 0.3 s chain window; atlas split into `hero_attack` / `hero_thrust` | `entity/hero/Hero.java`, `entity/hero/HeroAnimations.java`, `assets/sprites/hero/hero.atlas` | To review |
