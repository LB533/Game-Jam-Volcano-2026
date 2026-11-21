package io.github.gamejam.GameJam2026.entity.enemies.bosses;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.combat.Projectile;
import io.github.gamejam.GameJam2026.combat.ProjectileSpawner;
import io.github.gamejam.GameJam2026.entity.Entity;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyAssets;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;

/**
 * Winter and final boss: the Grim Reaper, the end of the hero's life. She drifts toward the hero,
 * raises her scythe (shaking: the warning), sweeps a wide zone in front of her, then stays
 * exhausted. Below half health she appears behind the hero before each swing and releases souls.
 */
public class ReaperBoss extends Enemy implements Boss {
    public static final String DISPLAY_NAME = "Grim Reaper";

    private static final String ATTACK_REGION = "reaper_attack";
    private static final String SOUL_REGION = "soul";
    private static final float ATTACK_FRAME_DURATION = 0.25f;   // 4 frames: raise, raise, swing, end
    private static final float SOUL_FRAME_DURATION = 0.1f;
    private static final float FRAME_SIZE = 64f;

    private static final float DRIFT_DURATION = 3f;
    private static final float WINDUP_DURATION = 1f;
    private static final float SWEEP_DURATION = 0.4f;
    private static final float EXHAUSTED_DURATION = 1.2f;
    private static final float WINDUP_SHAKE = 2f;
    private static final float TELEPORT_DISTANCE = 70f;   // behind the hero, enraged only

    // Sweep zone in front of the body, in world pixels.
    private static final float SWEEP_WIDTH = 110f;
    private static final float SWEEP_EXTRA_HEIGHT = 20f;
    private static final int SWEEP_DAMAGE = 25;

    private static final int SOUL_COUNT = 8;
    private static final float SOUL_SPEED = 150f;
    private static final float SOUL_LIFETIME = 3f;
    private static final float SOUL_SIZE = 10f;
    private static final float SOUL_SCALE = 2f;
    private static final int SOUL_DAMAGE = 10;

    private enum State { DRIFTING, WINDUP, SWEEP, EXHAUSTED }

    private final ProjectileSpawner projectileSpawner;
    private final Animation<TextureRegion> floatAnimation;
    private final Animation<TextureRegion> attackAnimation;
    private final Animation<TextureRegion> soulAnimation;
    private final Rectangle sweepZone = new Rectangle();
    private final Vector2 center = new Vector2();
    private final Vector2 targetCenter = new Vector2();
    private State state = State.DRIFTING;
    private float stateTimer;
    private boolean isFacingLeft;
    private boolean hasSwept;

    public ReaperBoss(EnemyAssets bossAssets, ProjectileSpawner projectileSpawner, float x, float y) {
        // The boss drives itself in update(); the behavior slot is never used.
        super(EnemyType.WINTER_REAPER, (enemy, target, delta) -> { },
                bossAssets.getAnimation(EnemyType.WINTER_REAPER), x, y);
        this.projectileSpawner = projectileSpawner;
        this.floatAnimation = bossAssets.getAnimation(EnemyType.WINTER_REAPER);
        this.attackAnimation = bossAssets.getAnimation(ATTACK_REGION, ATTACK_FRAME_DURATION);
        this.soulAnimation = bossAssets.getAnimation(SOUL_REGION, SOUL_FRAME_DURATION);
    }

    @Override
    public void update(float delta) {
        updateTimers(delta);
        Entity target = getTarget();
        if (target == null || isDead()) {
            return;
        }
        stateTimer += delta;
        switch (state) {
            case DRIFTING:
                driftToward(target, delta);
                applyContactDamage(target);
                if (stateTimer >= DRIFT_DURATION) {
                    if (isEnraged()) {
                        teleportBehind(target);
                    }
                    faceTarget(target);   // the swing direction is locked from here
                    changeState(State.WINDUP);
                }
                break;
            case WINDUP:
                if (stateTimer >= WINDUP_DURATION) {
                    hasSwept = false;
                    changeState(State.SWEEP);
                }
                break;
            case SWEEP:
                if (!hasSwept) {
                    sweep(target);
                    hasSwept = true;
                }
                if (stateTimer >= SWEEP_DURATION) {
                    changeState(State.EXHAUSTED);
                }
                break;
            case EXHAUSTED:
                if (stateTimer >= EXHAUSTED_DURATION) {
                    changeState(State.DRIFTING);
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
        if (state == State.WINDUP) {
            x += MathUtils.random(-WINDUP_SHAKE, WINDUP_SHAKE);
            y += MathUtils.random(-WINDUP_SHAKE, WINDUP_SHAKE);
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

    private void driftToward(Entity target, float delta) {
        getHitbox().getCenter(center);
        target.getHitbox().getCenter(targetCenter);
        move(targetCenter.x - center.x, targetCenter.y - center.y, delta);
        isFacingLeft = targetCenter.x < center.x;
    }

    /** Hits the hero if they stand in the wide zone in front of the reaper, then releases souls. */
    private void sweep(Entity target) {
        Rectangle body = getHitbox();
        float zoneX = isFacingLeft ? body.x - SWEEP_WIDTH : body.x + body.width;
        sweepZone.set(zoneX, body.y - SWEEP_EXTRA_HEIGHT / 2f, SWEEP_WIDTH, body.height + SWEEP_EXTRA_HEIGHT);
        if (sweepZone.overlaps(target.getHitbox())) {
            target.takeDamage(SWEEP_DAMAGE);
        }
        if (isEnraged()) {
            releaseSouls();
        }
    }

    private void releaseSouls() {
        getHitbox().getCenter(center);
        for (int i = 0; i < SOUL_COUNT; i++) {
            float angle = i * MathUtils.PI2 / SOUL_COUNT;
            projectileSpawner.spawn(new Projectile(center.x, center.y, MathUtils.cos(angle),
                    MathUtils.sin(angle), SOUL_SPEED, SOUL_DAMAGE, SOUL_LIFETIME, SOUL_SIZE,
                    soulAnimation, SOUL_SCALE));
        }
    }

    /** Reappears on the other side of the hero, so the hero has to turn around. */
    private void teleportBehind(Entity target) {
        getHitbox().getCenter(center);
        target.getHitbox().getCenter(targetCenter);
        float side = targetCenter.x < center.x ? -1f : 1f;   // currently on the hero's left or right
        float newCenterX = targetCenter.x + side * TELEPORT_DISTANCE;
        setPosition(position.x + newCenterX - center.x, position.y + targetCenter.y - center.y);
    }

    private void faceTarget(Entity target) {
        getHitbox().getCenter(center);
        target.getHitbox().getCenter(targetCenter);
        isFacingLeft = targetCenter.x < center.x;
    }

    private boolean isEnraged() {
        return health <= maxHealth / 2;
    }

    private TextureRegion currentFrame() {
        switch (state) {
            case WINDUP:
                // The two "raise" frames.
                return attackAnimation == null ? null
                        : attackAnimation.getKeyFrame(Math.min(stateTimer, WINDUP_DURATION) / 2f, false);
            case SWEEP:
                return attackAnimation == null ? null
                        : attackAnimation.getKeyFrame(2f * ATTACK_FRAME_DURATION + stateTimer / 2f, false);
            case EXHAUSTED:
                // Holds the end of the swing.
                return attackAnimation == null ? null
                        : attackAnimation.getKeyFrame(3f * ATTACK_FRAME_DURATION, false);
            default:
                return floatAnimation == null ? null : floatAnimation.getKeyFrame(stateTimer, true);
        }
    }

    private void changeState(State newState) {
        state = newState;
        stateTimer = 0f;
    }
}
