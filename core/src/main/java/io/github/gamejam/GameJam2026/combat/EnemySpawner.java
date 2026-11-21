package io.github.gamejam.GameJam2026.combat;

import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;

/**
 * Whoever owns the list of enemies (the game screen). Bosses use it to give birth to
 * new enemies (e.g. the hornet queen laying flies) without knowing where they are stored.
 */
public interface EnemySpawner {
    /** Creates an enemy of this type at (x, y), bottom-left corner, already targeting the hero. */
    void spawnEnemy(EnemyType type, float x, float y);
}
