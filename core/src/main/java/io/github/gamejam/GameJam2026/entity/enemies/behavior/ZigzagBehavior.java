package io.github.gamejam.GameJam2026.entity.enemies.behavior;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.entity.Entity;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;

/** Flies toward the target while swinging from side to side, which makes it hard to hit. */
public class ZigzagBehavior implements EnemyBehavior {
    private static final float FREQUENCY = 6f;     // radians per second: about one swing per second
    private static final float AMPLITUDE = 0.9f;   // sideways weight compared to forward (1)

    private final Vector2 from = new Vector2();
    private final Vector2 forward = new Vector2();
    private float time = MathUtils.random(MathUtils.PI2);   // flies don't all swing in sync

    @Override
    public void update(Enemy enemy, Entity target, float delta) {
        time += delta;
        enemy.getHitbox().getCenter(from);
        target.getHitbox().getCenter(forward);
        forward.sub(from).nor();
        float side = MathUtils.sin(time * FREQUENCY) * AMPLITUDE;
        // Forward + side * perpendicular; move() normalizes, so the speed stays the same.
        enemy.move(forward.x - forward.y * side, forward.y + forward.x * side, delta);
    }
}
