package io.github.gamejam.GameJam2026.entity.enemies.behavior;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.combat.Projectile;
import io.github.gamejam.GameJam2026.combat.ProjectileSpawner;
import io.github.gamejam.GameJam2026.entity.Entity;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;

/**
 * Stays in place and fires at the target every few seconds, when in range: one shot,
 * or a fan of shots spread around the aim direction.
 */
public class ShootBehavior implements EnemyBehavior {
    private static final float DEFAULT_RANGE = 350f;
    private static final float DEFAULT_SHOT_SPEED = 120f;     // slow enough to dodge
    private static final float SHOT_LIFETIME = 4f;
    private static final float SHOT_SIZE = 12f;
    private static final float SHOT_SCALE = 2f;

    private final ProjectileSpawner spawner;
    private final Animation<TextureRegion> shotAnimation;
    private final float interval;
    private final int shotCount;
    private final float spreadDegrees;
    private final float shotSpeed;
    private final float range;
    private final Vector2 from = new Vector2();
    private final Vector2 to = new Vector2();
    private final Vector2 shotDirection = new Vector2();
    private float cooldown;

    /** One shot straight at the target. */
    public ShootBehavior(ProjectileSpawner spawner, Animation<TextureRegion> shotAnimation, float interval) {
        this(spawner, shotAnimation, interval, 1, 0f);
    }

    /** A fan of {@code shotCount} shots, {@code spreadDegrees} apart, centered on the target. */
    public ShootBehavior(ProjectileSpawner spawner, Animation<TextureRegion> shotAnimation, float interval,
                         int shotCount, float spreadDegrees) {
        this(spawner, shotAnimation, interval, shotCount, spreadDegrees, DEFAULT_SHOT_SPEED, DEFAULT_RANGE);
    }

    /**
     * Full control: also the shot speed and the range. 8 shots 45 degrees apart make a ring;
     * one fast shot with a long range makes a sniper.
     */
    public ShootBehavior(ProjectileSpawner spawner, Animation<TextureRegion> shotAnimation, float interval,
                         int shotCount, float spreadDegrees, float shotSpeed, float range) {
        this.spawner = spawner;
        this.shotAnimation = shotAnimation;
        this.interval = interval;
        this.shotCount = shotCount;
        this.spreadDegrees = spreadDegrees;
        this.shotSpeed = shotSpeed;
        this.range = range;
        this.cooldown = MathUtils.random(interval);   // shooters don't all fire at the same time
    }

    @Override
    public void update(Enemy enemy, Entity target, float delta) {
        cooldown -= delta;
        if (cooldown > 0f) {
            return;
        }
        enemy.getHitbox().getCenter(from);
        target.getHitbox().getCenter(to);
        if (from.dst(to) > range) {
            return;   // ready, waits for the target to come in range
        }
        to.sub(from);
        float firstAngle = -spreadDegrees * (shotCount - 1) / 2f;
        for (int i = 0; i < shotCount; i++) {
            shotDirection.set(to).rotateDeg(firstAngle + i * spreadDegrees);
            spawner.spawn(new Projectile(from.x, from.y, shotDirection.x, shotDirection.y, shotSpeed,
                    enemy.getAttackDamage(), SHOT_LIFETIME, SHOT_SIZE, shotAnimation, SHOT_SCALE));
        }
        cooldown = interval;
    }
}
