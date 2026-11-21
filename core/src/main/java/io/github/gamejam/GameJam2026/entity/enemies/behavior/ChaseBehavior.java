package io.github.gamejam.GameJam2026.entity.enemies.behavior;

import io.github.gamejam.GameJam2026.entity.Entity;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;

/** Crawls straight toward the target. Used by the larva. */
public class ChaseBehavior implements EnemyBehavior {
    @Override
    public void update(Enemy enemy, Entity target, float delta) {
        float dx = target.getPosition().x - enemy.getPosition().x;
        float dy = target.getPosition().y - enemy.getPosition().y;
        enemy.move(dx, dy, delta);
    }
}
