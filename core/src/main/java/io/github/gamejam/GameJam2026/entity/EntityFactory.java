package io.github.gamejam.GameJam2026.entity;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import io.github.gamejam.GameJam2026.entity.enemies.Enemy;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyAssets;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;
import io.github.gamejam.GameJam2026.entity.enemies.behavior.ChaseBehavior;

/**
 * Single place where entities are created, so stats and sprites are configured
 * in one spot. Fill each method once the matching class (Hero, Enemy, Boss)
 * exists.
 */
public final class EntityFactory {

    private EntityFactory() {
    }

    /** Creates the hero for the given age stage (0 = young … 3 = very old). */
    public static Entity createHero(int age, float x, float y) {
        throw new UnsupportedOperationException("TODO: return new Hero(...)");
    }

    /**
     * Creates a regular enemy of the given type, with its moveset and
     * animation.
     */
    public static Enemy createEnemy(EnemyType type, EnemyAssets assets, float x, float y) {
        Animation<TextureRegion> animation = assets.getAnimation(type);
        switch (type) {
            case SPRING_LARVA:
                return new Enemy(type, new ChaseBehavior(), animation, x, y);
            default:
                throw new IllegalArgumentException("Unknown enemy type: " + type);
        }
    }

    /**
     * Creates the boss of the given season (0 = spring … 3 = winter).
     */
    public static Entity createBoss(int season, float x, float y) {
        throw new UnsupportedOperationException("TODO: return new Boss(...)");
    }
}
