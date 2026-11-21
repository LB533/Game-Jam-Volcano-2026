package io.github.gamejam.GameJam2026.entity.enemies.bosses;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.entity.Entity;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyAssets;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;

/**
 * Spring boss: a giant earthworm that tunnels toward the hero, bursts out of the ground,
 * then stays exposed (the only time it can be hurt) before burrowing again.
 */
public class EarthwormBoss extends Enemy implements Boss {
    public static final String DISPLAY_NAME = "Giant Earthworm";

    private static final String EMERGE_REGION = "earthworm_emerge";
    private static final String MOUND_REGION = "earthworm_mound";
    private static final int EMERGE_FRAME_COUNT = 4;
    private static final float MOUND_FRAME_DURATION = 0.2f;

    private static final float UNDERGROUND_DURATION = 3f;
    private static final float EMERGE_DURATION = 1f;
    private static final float EXPOSED_DURATION = 3f;
    private static final float BURROW_DURATION = 0.5f;
    private static final int EMERGE_DAMAGE = 20;

    // Frame sizes and the burst zone around the hole, in unscaled sprite pixels.
    private static final float FRAME_SIZE = 64f;
    private static final float MOUND_SIZE = 32f;
    private static final float BURST_X = 4f;
    private static final float BURST_Y = 0f;
    private static final float BURST_WIDTH = 56f;
    private static final float BURST_HEIGHT = 40f;

    private enum State { UNDERGROUND, EMERGING, EXPOSED, BURROWING }

    private final Animation<TextureRegion> idleAnimation;
    private final Animation<TextureRegion> emergeAnimation;
    private final Animation<TextureRegion> moundAnimation;
    private final Rectangle burstZone = new Rectangle();
    private final Vector2 from = new Vector2();
    private final Vector2 to = new Vector2();
    private State state = State.UNDERGROUND;
    private float stateTimer;

    public EarthwormBoss(EnemyAssets bossAssets, float x, float y) {
        // The boss drives itself in update(); the behavior slot is never used.
        super(EnemyType.SPRING_EARTHWORM, (enemy, target, delta) -> { },
                bossAssets.getAnimation(EnemyType.SPRING_EARTHWORM), x, y);
        this.idleAnimation = bossAssets.getAnimation(EnemyType.SPRING_EARTHWORM);
        this.emergeAnimation = bossAssets.getAnimation(EMERGE_REGION, EMERGE_DURATION / EMERGE_FRAME_COUNT);
        this.moundAnimation = bossAssets.getAnimation(MOUND_REGION, MOUND_FRAME_DURATION);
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
            case UNDERGROUND:
                tunnelToward(target, delta);
                if (stateTimer >= UNDERGROUND_DURATION) {
                    changeState(State.EMERGING);
                }
                break;
            case EMERGING:
                // The cracking ground of the first frames is the warning: the hero must step away.
                if (stateTimer >= EMERGE_DURATION) {
                    burst(target);
                    changeState(State.EXPOSED);
                }
                break;
            case EXPOSED:
                applyContactDamage(target);
                if (stateTimer >= EXPOSED_DURATION) {
                    changeState(State.BURROWING);
                }
                break;
            case BURROWING:
                if (stateTimer >= BURROW_DURATION) {
                    changeState(State.UNDERGROUND);
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        float scale = getType().scale;
        if (state == State.UNDERGROUND) {
            if (moundAnimation != null) {
                TextureRegion mound = moundAnimation.getKeyFrame(stateTimer, true);
                float offset = (FRAME_SIZE - MOUND_SIZE) / 2f * scale;   // centered on the hole
                batch.draw(mound, position.x + offset, position.y, MOUND_SIZE * scale, MOUND_SIZE * scale);
            }
            return;
        }
        TextureRegion frame = currentFrame();
        if (frame != null) {
            batch.draw(frame, position.x, position.y, FRAME_SIZE * scale, FRAME_SIZE * scale);
        }
    }

    /** Only hurt while above ground: underground and while rising, hits are ignored. */
    @Override
    public void takeDamage(int amount) {
        if (state == State.EXPOSED) {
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

    private void tunnelToward(Entity target, float delta) {
        getHitbox().getCenter(from);
        target.getHitbox().getCenter(to);
        move(to.x - from.x, to.y - from.y, delta);
    }

    private void burst(Entity target) {
        float scale = getType().scale;
        burstZone.set(position.x + BURST_X * scale, position.y + BURST_Y * scale,
                BURST_WIDTH * scale, BURST_HEIGHT * scale);
        if (burstZone.overlaps(target.getHitbox())) {
            target.takeDamage(EMERGE_DAMAGE);
        }
    }

    private TextureRegion currentFrame() {
        switch (state) {
            case EMERGING:
                return emergeAnimation == null ? null : emergeAnimation.getKeyFrame(stateTimer, false);
            case BURROWING:
                // The emerge animation played backwards.
                float progress = Math.min(stateTimer / BURROW_DURATION, 1f);
                return emergeAnimation == null ? null
                        : emergeAnimation.getKeyFrame(EMERGE_DURATION * (1f - progress), false);
            default:
                return idleAnimation == null ? null : idleAnimation.getKeyFrame(stateTimer, true);
        }
    }

    private void changeState(State newState) {
        state = newState;
        stateTimer = 0f;
    }
}
