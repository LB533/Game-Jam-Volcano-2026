package io.github.gamejam.GameJam2026.entity.enemies.bosses;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.combat.Projectile;
import io.github.gamejam.GameJam2026.combat.ProjectileSpawner;
import io.github.gamejam.GameJam2026.entity.Entity;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyAssets;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;

/**
 * Autumn boss: the scarecrow guarding a dead field. Planted, it fires straw volleys (the only
 * time it can be hurt); then it collapses into straw, a straw pile marks where it will rise
 * next to the hero, and it bursts out in a ring of straw.
 */
public class ScarecrowBoss extends Enemy implements Boss {
    public static final String DISPLAY_NAME = "Scarecrow";

    private static final String VANISH_REGION = "scarecrow_vanish";
    private static final String STRAW_REGION = "straw";
    private static final int VANISH_FRAME_COUNT = 4;
    private static final float STRAW_FRAME_DURATION = 0.1f;
    private static final float FRAME_SIZE = 64f;

    private static final float PLANTED_DURATION = 3f;
    private static final float ENRAGED_PLANTED_DURATION = 2f;
    private static final float VANISH_DURATION = 0.6f;
    private static final float MARKED_DURATION = 0.8f;
    private static final float REAPPEAR_DISTANCE = 120f;   // from the hero: close, but not on top

    private static final float VOLLEY_INTERVAL = 1f;
    private static final int VOLLEY_COUNT = 3;
    private static final float VOLLEY_SPREAD_DEGREES = 15f;
    private static final int RING_COUNT = 12;
    private static final int ENRAGED_RING_COUNT = 16;
    private static final float STRAW_SPEED = 160f;
    private static final float STRAW_LIFETIME = 3f;
    private static final float STRAW_SIZE = 10f;
    private static final float STRAW_SCALE = 2f;
    private static final int STRAW_DAMAGE = 8;

    private enum State { PLANTED, VANISHING, MARKED, APPEARING }

    private final ProjectileSpawner projectileSpawner;
    private final Animation<TextureRegion> idleAnimation;
    private final Animation<TextureRegion> vanishAnimation;
    private final Animation<TextureRegion> strawAnimation;
    private final Vector2 center = new Vector2();
    private final Vector2 aim = new Vector2();
    private State state = State.PLANTED;
    private float stateTimer;
    private float volleyTimer;

    public ScarecrowBoss(EnemyAssets bossAssets, ProjectileSpawner projectileSpawner, float x, float y) {
        // The boss drives itself in update(); the behavior slot is never used.
        super(EnemyType.AUTUMN_SCARECROW, (enemy, target, delta) -> { },
                bossAssets.getAnimation(EnemyType.AUTUMN_SCARECROW), x, y);
        this.projectileSpawner = projectileSpawner;
        this.idleAnimation = bossAssets.getAnimation(EnemyType.AUTUMN_SCARECROW);
        this.vanishAnimation = bossAssets.getAnimation(VANISH_REGION, VANISH_DURATION / VANISH_FRAME_COUNT);
        this.strawAnimation = bossAssets.getAnimation(STRAW_REGION, STRAW_FRAME_DURATION);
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
            case PLANTED:
                fireVolley(target, delta);
                applyContactDamage(target);
                if (stateTimer >= (isEnraged() ? ENRAGED_PLANTED_DURATION : PLANTED_DURATION)) {
                    changeState(State.VANISHING);
                }
                break;
            case VANISHING:
                if (stateTimer >= VANISH_DURATION) {
                    moveNear(target);
                    changeState(State.MARKED);
                }
                break;
            case MARKED:
                // The straw pile on the ground is the warning: the hero should step away.
                if (stateTimer >= MARKED_DURATION) {
                    changeState(State.APPEARING);
                }
                break;
            case APPEARING:
                if (stateTimer >= VANISH_DURATION) {
                    fireRing();
                    changeState(State.PLANTED);
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion frame = currentFrame();
        if (frame != null) {
            float size = FRAME_SIZE * getType().scale;
            batch.draw(frame, position.x, position.y, size, size);
        }
    }

    /** Only hurt while planted: collapsing, hidden or rising, hits are ignored. */
    @Override
    public void takeDamage(int amount) {
        if (state == State.PLANTED) {
            super.takeDamage(amount);
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public String getDisplayName() {
        return DISPLAY_NAME;
    }

    private void fireVolley(Entity target, float delta) {
        volleyTimer += delta;
        if (volleyTimer < VOLLEY_INTERVAL) {
            return;
        }
        volleyTimer = 0f;
        getHitbox().getCenter(center);
        target.getHitbox().getCenter(aim);
        aim.sub(center);
        float firstAngle = -VOLLEY_SPREAD_DEGREES * (VOLLEY_COUNT - 1) / 2f;
        for (int i = 0; i < VOLLEY_COUNT; i++) {
            float angle = aim.angleDeg() + firstAngle + i * VOLLEY_SPREAD_DEGREES;
            fireStraw(MathUtils.cosDeg(angle), MathUtils.sinDeg(angle));
        }
    }

    private void fireRing() {
        getHitbox().getCenter(center);
        int count = isEnraged() ? ENRAGED_RING_COUNT : RING_COUNT;
        for (int i = 0; i < count; i++) {
            float angle = i * MathUtils.PI2 / count;
            fireStraw(MathUtils.cos(angle), MathUtils.sin(angle));
        }
    }

    private void fireStraw(float dirX, float dirY) {
        projectileSpawner.spawn(new Projectile(center.x, center.y, dirX, dirY, STRAW_SPEED, STRAW_DAMAGE,
                STRAW_LIFETIME, STRAW_SIZE, strawAnimation, STRAW_SCALE));
    }

    /** Picks the spot where it will rise: a random point at a fixed distance from the hero. */
    private void moveNear(Entity target) {
        target.getHitbox().getCenter(aim);
        float angle = MathUtils.random(MathUtils.PI2);
        float spotX = aim.x + MathUtils.cos(angle) * REAPPEAR_DISTANCE;
        float spotY = aim.y + MathUtils.sin(angle) * REAPPEAR_DISTANCE;
        // Keep the same offset between the body center and the sprite's bottom-left corner.
        getHitbox().getCenter(center);
        setPosition(position.x + spotX - center.x, position.y + spotY - center.y);
    }

    private boolean isEnraged() {
        return health <= maxHealth / 2;
    }

    private TextureRegion currentFrame() {
        switch (state) {
            case VANISHING:
                return vanishAnimation == null ? null : vanishAnimation.getKeyFrame(stateTimer, false);
            case MARKED:
                // The last vanish frame: just a pile of straw on the ground.
                return vanishAnimation == null ? null : vanishAnimation.getKeyFrame(VANISH_DURATION, false);
            case APPEARING:
                float progress = Math.min(stateTimer / VANISH_DURATION, 1f);
                return vanishAnimation == null ? null
                        : vanishAnimation.getKeyFrame(VANISH_DURATION * (1f - progress), false);
            default:
                return idleAnimation == null ? null : idleAnimation.getKeyFrame(stateTimer, true);
        }
    }

    private void changeState(State newState) {
        state = newState;
        stateTimer = 0f;
        volleyTimer = 0f;
    }
}
