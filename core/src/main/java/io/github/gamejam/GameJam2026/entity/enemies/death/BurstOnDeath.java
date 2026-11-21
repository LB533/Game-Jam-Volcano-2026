package io.github.gamejam.GameJam2026.entity.enemies.death;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.combat.Projectile;
import io.github.gamejam.GameJam2026.combat.ProjectileSpawner;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;

/** The dying enemy shatters into a ring of shots flying outward (e.g. the frozen carcass). */
public class BurstOnDeath implements DeathEffect {
    private static final float SHOT_SPEED = 180f;
    private static final float SHOT_LIFETIME = 2f;
    private static final float SHOT_SIZE = 10f;
    private static final float SHOT_SCALE = 2f;

    private final ProjectileSpawner spawner;
    private final Animation<TextureRegion> shotAnimation;
    private final int shotCount;
    private final int damage;
    private final Vector2 center = new Vector2();

    public BurstOnDeath(ProjectileSpawner spawner, Animation<TextureRegion> shotAnimation, int shotCount,
                        int damage) {
        this.spawner = spawner;
        this.shotAnimation = shotAnimation;
        this.shotCount = shotCount;
        this.damage = damage;
    }

    @Override
    public void trigger(Enemy enemy) {
        enemy.getHitbox().getCenter(center);
        for (int i = 0; i < shotCount; i++) {
            float angle = i * MathUtils.PI2 / shotCount;
            spawner.spawn(new Projectile(center.x, center.y, MathUtils.cos(angle), MathUtils.sin(angle),
                    SHOT_SPEED, damage, SHOT_LIFETIME, SHOT_SIZE, shotAnimation, SHOT_SCALE));
        }
    }
}
