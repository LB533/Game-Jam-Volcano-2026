package io.github.gamejam.GameJam2026.entity.enemies.bosses;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.combat.EnemySpawner;
import io.github.gamejam.GameJam2026.combat.Projectile;
import io.github.gamejam.GameJam2026.combat.ProjectileSpawner;
import io.github.gamejam.GameJam2026.entity.Entity;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyAssets;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;

/**
 * Summer boss: the hornet queen, mother of the flies. She circles the hero firing stingers,
 * hovers to aim, dives through the hero, then stays stunned (the moment to strike back).
 * Below half health she circles faster. Laying flies exists but is disabled (IS_LAYING_ENABLED).
 */
public class HornetBoss extends Enemy implements Boss {
    public static final String DISPLAY_NAME = "Hornet Queen";

    private static final String DIVE_REGION = "hornet_dive";
    private static final String STINGER_REGION = "stinger";
    private static final float DIVE_FRAME_DURATION = 0.1f;
    private static final float FRAME_SIZE = 64f;

    private static final float ORBIT_DURATION = 4f;
    private static final float AIM_DURATION = 0.8f;
    private static final float DIVE_DURATION = 0.6f;
    private static final float STUNNED_DURATION = 1.5f;
    private static final float ORBIT_RADIUS = 200f;
    private static final float ORBIT_TURN_SPEED = 1.2f;          // radians per second
    private static final float ENRAGED_ORBIT_TURN_SPEED = 1.8f;
    private static final float DIVE_SPEED = 520f;
    private static final float AIM_SHAKE = 2f;                    // pixels, the warning before a dive

    private static final float STING_INTERVAL = 1.6f;   // seconds between stingers: room to get close
    private static final float STING_SPEED = 200f;
    private static final float STING_LIFETIME = 3f;
    private static final float STING_SIZE = 10f;
    private static final float STING_SCALE = 2f;
    private static final int STING_DAMAGE = 8;

    /** Laying flies is turned off for now; set to true to bring it back. */
    private static final boolean IS_LAYING_ENABLED = false;
    private static final float LAY_INTERVAL = 8f;
    private static final int LAY_COUNT = 2;
    private static final int ENRAGED_LAY_COUNT = 3;
    private static final float LAY_SPREAD = 40f;

    private enum State { ORBITING, AIMING, DIVING, STUNNED }

    private final EnemySpawner enemySpawner;
    private final ProjectileSpawner projectileSpawner;
    private final Animation<TextureRegion> flyAnimation;
    private final Animation<TextureRegion> diveAnimation;
    private final Animation<TextureRegion> stingerAnimation;
    private final Vector2 center = new Vector2();
    private final Vector2 targetCenter = new Vector2();
    private final Vector2 diveDirection = new Vector2();
    private State state = State.ORBITING;
    private float stateTimer;
    private float orbitAngle;
    private float stingTimer;
    private float layTimer;
    private boolean isFacingLeft;

    public HornetBoss(EnemyAssets bossAssets, EnemySpawner enemySpawner, ProjectileSpawner projectileSpawner,
                      float x, float y) {
        // The boss drives itself in update(); the behavior slot is never used.
        super(EnemyType.SUMMER_HORNET_QUEEN, (enemy, target, delta) -> { },
                bossAssets.getAnimation(EnemyType.SUMMER_HORNET_QUEEN), x, y);
        this.enemySpawner = enemySpawner;
        this.projectileSpawner = projectileSpawner;
        this.flyAnimation = bossAssets.getAnimation(EnemyType.SUMMER_HORNET_QUEEN);
        this.diveAnimation = bossAssets.getAnimation(DIVE_REGION, DIVE_FRAME_DURATION);
        this.stingerAnimation = bossAssets.getAnimation(STINGER_REGION, DIVE_FRAME_DURATION);
    }

    @Override
    public void update(float delta) {
        updateTimers(delta);
        Entity target = getTarget();
        if (target == null || isDead()) {
            return;
        }
        stateTimer += delta;
        layEggs(delta);
        switch (state) {
            case ORBITING:
                orbit(target, delta);
                sting(target, delta);
                applyContactDamage(target);
                if (stateTimer >= ORBIT_DURATION) {
                    changeState(State.AIMING);
                }
                break;
            case AIMING:
                if (stateTimer >= AIM_DURATION) {
                    // The direction is locked here: the hero can dodge by moving during the dive.
                    getHitbox().getCenter(center);
                    target.getHitbox().getCenter(diveDirection);
                    diveDirection.sub(center).nor();
                    isFacingLeft = diveDirection.x < 0f;
                    changeState(State.DIVING);
                }
                break;
            case DIVING:
                setPosition(position.x + diveDirection.x * DIVE_SPEED * delta,
                        position.y + diveDirection.y * DIVE_SPEED * delta);
                applyContactDamage(target);
                if (stateTimer >= DIVE_DURATION) {
                    changeState(State.STUNNED);
                }
                break;
            case STUNNED:
                if (stateTimer >= STUNNED_DURATION) {
                    changeState(State.ORBITING);
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion frame = currentFrame();
        if (frame == null) {
            return;
        }
        float size = FRAME_SIZE * getType().scale;
        float x = position.x;
        float y = position.y;
        if (state == State.AIMING) {
            x += MathUtils.random(-AIM_SHAKE, AIM_SHAKE);
            y += MathUtils.random(-AIM_SHAKE, AIM_SHAKE);
        }
        // Frames face right; a negative width mirrors them.
        batch.draw(frame, isFacingLeft ? x + size : x, y, isFacingLeft ? -size : size, size);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public String getDisplayName() {
        return DISPLAY_NAME;
    }

    /** Glides toward a point circling the hero, the circle slowly turning. */
    private void orbit(Entity target, float delta) {
        orbitAngle += (isEnraged() ? ENRAGED_ORBIT_TURN_SPEED : ORBIT_TURN_SPEED) * delta;
        target.getHitbox().getCenter(targetCenter);
        getHitbox().getCenter(center);
        float dx = targetCenter.x + MathUtils.cos(orbitAngle) * ORBIT_RADIUS - center.x;
        float dy = targetCenter.y + MathUtils.sin(orbitAngle) * ORBIT_RADIUS - center.y;
        float step = speed * delta;
        if (dx * dx + dy * dy <= step * step) {
            setPosition(position.x + dx, position.y + dy);   // close enough: snap, no jitter
        } else {
            move(dx, dy, delta);
        }
        isFacingLeft = targetCenter.x < center.x;   // always watching the hero
    }

    private void sting(Entity target, float delta) {
        stingTimer += delta;
        if (stingTimer < STING_INTERVAL) {
            return;
        }
        stingTimer = 0f;
        getHitbox().getCenter(center);
        target.getHitbox().getCenter(targetCenter);
        projectileSpawner.spawn(new Projectile(center.x, center.y, targetCenter.x - center.x,
                targetCenter.y - center.y, STING_SPEED, STING_DAMAGE, STING_LIFETIME, STING_SIZE,
                stingerAnimation, STING_SCALE));
    }

    /** The queen gives birth to the next generation of flies around her. */
    private void layEggs(float delta) {
        if (!IS_LAYING_ENABLED) {
            return;
        }
        layTimer += delta;
        if (layTimer < LAY_INTERVAL) {
            return;
        }
        layTimer = 0f;
        getHitbox().getCenter(center);
        int count = isEnraged() ? ENRAGED_LAY_COUNT : LAY_COUNT;
        for (int i = 0; i < count; i++) {
            float angle = MathUtils.random(MathUtils.PI2);
            enemySpawner.spawnEnemy(EnemyType.SUMMER_FLY,
                    center.x + MathUtils.cos(angle) * LAY_SPREAD,
                    center.y + MathUtils.sin(angle) * LAY_SPREAD);
        }
    }

    private boolean isEnraged() {
        return health <= maxHealth / 2;
    }

    private TextureRegion currentFrame() {
        switch (state) {
            case DIVING:
                return diveAnimation == null ? null : diveAnimation.getKeyFrame(stateTimer, true);
            case STUNNED:
                // Crashed pose: the first dive frame, without the motion streaks.
                return diveAnimation == null ? null : diveAnimation.getKeyFrame(0f, false);
            default:
                return flyAnimation == null ? null : flyAnimation.getKeyFrame(stateTimer, true);
        }
    }

    private void changeState(State newState) {
        state = newState;
        stateTimer = 0f;
    }
}
