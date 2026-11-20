package io.github.gamejam.GameJam2026.entity;

/**
 * Single place where entities are created, so stats and sprites are configured in one spot.
 * Fill each method once the matching class (Hero, Enemy, Boss) exists.
 */
public final class EntityFactory {

    private EntityFactory() {
    }

    /** Creates the hero for the given age stage (0 = young … 3 = very old). */
    public static Entity createHero(int age, float x, float y) {
        throw new UnsupportedOperationException("TODO: return new Hero(...)");
    }

    /** Creates a regular enemy of the given type. */
    public static Entity createEnemy(String type, float x, float y) {
        throw new UnsupportedOperationException("TODO: return new Enemy(...)");
    }

    /** Creates the boss of the given season (0 = spring … 3 = winter). */
    public static Entity createBoss(int season, float x, float y) {
        throw new UnsupportedOperationException("TODO: return new Boss(...)");
    }
}
