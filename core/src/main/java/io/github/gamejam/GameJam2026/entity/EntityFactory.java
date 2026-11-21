package io.github.gamejam.GameJam2026.entity;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import io.github.gamejam.GameJam2026.combat.EnemySpawner;
import io.github.gamejam.GameJam2026.combat.ProjectileSpawner;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyAssets;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;
import io.github.gamejam.GameJam2026.entity.enemies.bosses.EarthwormBoss;
import io.github.gamejam.GameJam2026.entity.enemies.bosses.HornetBoss;
import io.github.gamejam.GameJam2026.entity.enemies.behavior.ChaseBehavior;
import io.github.gamejam.GameJam2026.entity.enemies.behavior.ShootBehavior;
import io.github.gamejam.GameJam2026.entity.enemies.behavior.ZigzagBehavior;

/**
 * Single place where entities are created, so stats and sprites are configured
 * in one spot. Fill each method once the matching class (Hero, Enemy, Boss)
 * exists.
 */
public final class EntityFactory {

    private static final float SPORE_FRAME_DURATION = 0.15f;
    private static final float SPORE_FLOWER_SHOT_INTERVAL = 2f;
    private static final float SEED_FRAME_DURATION = 0.1f;
    private static final float SUNFLOWER_SHOT_INTERVAL = 3f;
    private static final int SUNFLOWER_SHOT_COUNT = 3;
    private static final float SUNFLOWER_SPREAD_DEGREES = 20f;

    private EntityFactory() {
    }

    /** Creates the hero for the given age stage (0 = young … 3 = very old). */
    public static Entity createHero(int age, float x, float y) {
        throw new UnsupportedOperationException("TODO: return new Hero(...)");
    }

    /**
     * Creates a regular enemy of the given type, with its moveset and
     * animation. Shooting enemies fire through the spawner.
     */
    public static Enemy createEnemy(EnemyType type, EnemyAssets assets, ProjectileSpawner spawner,
                                    float x, float y) {
        Animation<TextureRegion> animation = assets.getAnimation(type);
        switch (type) {
            case SPRING_LARVA:
                return new Enemy(type, new ChaseBehavior(), animation, x, y);
            case SPRING_SPORE_FLOWER:
                Animation<TextureRegion> spore = assets.getAnimation(EnemyAssets.SPORE_REGION, SPORE_FRAME_DURATION);
                return new Enemy(type, new ShootBehavior(spawner, spore, SPORE_FLOWER_SHOT_INTERVAL),
                        animation, x, y);
            case SUMMER_FLY:
                return new Enemy(type, new ZigzagBehavior(), animation, x, y);
            case SUMMER_SUNFLOWER:
                Animation<TextureRegion> seed = assets.getAnimation(EnemyAssets.SEED_REGION, SEED_FRAME_DURATION);
                return new Enemy(type, new ShootBehavior(spawner, seed, SUNFLOWER_SHOT_INTERVAL,
                        SUNFLOWER_SHOT_COUNT, SUNFLOWER_SPREAD_DEGREES), animation, x, y);
            default:
                throw new IllegalArgumentException("Unknown enemy type: " + type);
        }
    }

    /**
     * Creates the boss of the given season (0 = spring … 3 = winter), from that season's boss atlas.
     * Bosses that lay enemies or shoot use the spawners.
     */
    public static Enemy createBoss(int season, EnemyAssets bossAssets, EnemySpawner enemySpawner,
                                   ProjectileSpawner projectileSpawner, float x, float y) {
        switch (season) {
            case 0:
                return new EarthwormBoss(bossAssets, x, y);
            case 1:
                return new HornetBoss(bossAssets, enemySpawner, projectileSpawner, x, y);
            default:
                // TODO: autumn and winter bosses.
                throw new IllegalArgumentException("No boss yet for season " + season);
        }
    }
}
