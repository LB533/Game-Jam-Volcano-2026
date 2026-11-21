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
import io.github.gamejam.GameJam2026.entity.enemies.bosses.ReaperBoss;
import io.github.gamejam.GameJam2026.entity.enemies.bosses.ScarecrowBoss;
import io.github.gamejam.GameJam2026.entity.enemies.behavior.ChaseBehavior;
import io.github.gamejam.GameJam2026.entity.enemies.behavior.ShootBehavior;
import io.github.gamejam.GameJam2026.entity.enemies.behavior.ZigzagBehavior;
import io.github.gamejam.GameJam2026.entity.enemies.death.BurstOnDeath;
import io.github.gamejam.GameJam2026.entity.enemies.death.SpawnOnDeath;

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
    private static final int MOLDY_FLY_LARVA_COUNT = 2;
    private static final float MUSHROOM_SHOT_INTERVAL = 3.5f;
    private static final int RING_SHOT_COUNT = 8;
    private static final float RING_SPREAD_DEGREES = 45f;   // 8 x 45 = a full ring
    private static final float SHARD_FRAME_DURATION = 0.1f;
    private static final float FROZEN_FLOWER_SHOT_INTERVAL = 2.5f;
    private static final float FROZEN_FLOWER_SHOT_SPEED = 320f;
    private static final float FROZEN_FLOWER_RANGE = 500f;

    private EntityFactory() {
    }

    /** Creates the hero for the given age stage (0 = young … 3 = very old). */
    public static Entity createHero(int age, float x, float y) {
        throw new UnsupportedOperationException("TODO: return new Hero(...)");
    }

    /**
     * Creates a regular enemy of the given type, with its moveset, animation and death effect.
     * Shooting enemies fire through {@code spawner}; enemies that leave others behind use
     * {@code enemySpawner}.
     */
    public static Enemy createEnemy(EnemyType type, EnemyAssets assets, ProjectileSpawner spawner,
                                    EnemySpawner enemySpawner, float x, float y) {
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
            case AUTUMN_MOLDY_FLY:
                Enemy moldyFly = new Enemy(type, new ChaseBehavior(), animation, x, y);
                // Decay feeds the next generation: the dying fly releases larvae.
                moldyFly.setDeathEffect(new SpawnOnDeath(enemySpawner, EnemyType.SPRING_LARVA,
                        MOLDY_FLY_LARVA_COUNT));
                return moldyFly;
            case AUTUMN_MUSHROOM:
                Animation<TextureRegion> autumnSpore =
                        assets.getAnimation(EnemyAssets.AUTUMN_SPORE_REGION, SPORE_FRAME_DURATION);
                return new Enemy(type, new ShootBehavior(spawner, autumnSpore, MUSHROOM_SHOT_INTERVAL,
                        RING_SHOT_COUNT, RING_SPREAD_DEGREES), animation, x, y);
            case WINTER_FROZEN_CARCASS:
                Enemy carcass = new Enemy(type, new ChaseBehavior(), animation, x, y);
                Animation<TextureRegion> shard =
                        assets.getAnimation(EnemyAssets.ICE_SHARD_REGION, SHARD_FRAME_DURATION);
                carcass.setDeathEffect(new BurstOnDeath(spawner, shard, RING_SHOT_COUNT, type.damage));
                return carcass;
            case WINTER_FROZEN_FLOWER:
                Animation<TextureRegion> iceShard =
                        assets.getAnimation(EnemyAssets.ICE_SHARD_REGION, SHARD_FRAME_DURATION);
                return new Enemy(type, new ShootBehavior(spawner, iceShard, FROZEN_FLOWER_SHOT_INTERVAL,
                        1, 0f, FROZEN_FLOWER_SHOT_SPEED, FROZEN_FLOWER_RANGE), animation, x, y);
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
            case 2:
                return new ScarecrowBoss(bossAssets, projectileSpawner, x, y);
            case 3:
                return new ReaperBoss(bossAssets, projectileSpawner, x, y);
            default:
                throw new IllegalArgumentException("No boss yet for season " + season);
        }
    }
}
