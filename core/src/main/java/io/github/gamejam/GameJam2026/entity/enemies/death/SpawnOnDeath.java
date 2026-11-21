package io.github.gamejam.GameJam2026.entity.enemies.death;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.combat.EnemySpawner;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;

/** The dying enemy releases a new generation (e.g. the moldy fly bursting into larvae). */
public class SpawnOnDeath implements DeathEffect {
    private static final float SPREAD = 24f;

    private final EnemySpawner spawner;
    private final EnemyType childType;
    private final int count;
    private final Vector2 center = new Vector2();

    public SpawnOnDeath(EnemySpawner spawner, EnemyType childType, int count) {
        this.spawner = spawner;
        this.childType = childType;
        this.count = count;
    }

    @Override
    public void trigger(Enemy enemy) {
        enemy.getHitbox().getCenter(center);
        for (int i = 0; i < count; i++) {
            float angle = MathUtils.random(MathUtils.PI2);
            spawner.spawnEnemy(childType, center.x + MathUtils.cos(angle) * SPREAD,
                    center.y + MathUtils.sin(angle) * SPREAD);
        }
    }
}
