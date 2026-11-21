package io.github.gamejam.GameJam2026.entity.enemies.behavior;

import io.github.gamejam.GameJam2026.entity.Entity;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;

/** An enemy's moveset: decides how it moves and attacks each frame. */
public interface EnemyBehavior {
    void update(Enemy enemy, Entity target, float delta);
}
