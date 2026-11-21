package io.github.gamejam.GameJam2026.entity.hero;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.entity.Entity;

/**
 * The player's character: moves, attacks and plays the animation of its current state.
 */
public class Hero extends Entity {

    private static final float SPEED = 200f;
    private static final int MAX_HEALTH = 100;
    private static final float ATTACK_MOVE_FACTOR = 0.3f;
    private static final int COMBO_LENGTH = 3;
    private static final float COMBO_WINDOW = 0.3f;
    private static final float THRUST_LUNGE_SPEED = 150f;
    private static final float SCALE = 0.5f;
    private static final float HITBOX_WIDTH = 30f;
    private static final float HITBOX_HEIGHT = 60f;
    // Width of the body alone, so mirrored attack frames (with long sword effects) stay in place.
    private static final float BODY_WIDTH = 95f * SCALE;

    private final HeroAnimations animations;
    private final Vector2 moveInput = new Vector2();
    private boolean isAttackRequested;
    private boolean isAttackBuffered;
    private int currentAttackIndex;
    private int nextAttackIndex;
    private float comboWindowTimer;
    private HeroState state = HeroState.IDLE;
    private Facing facing = Facing.DOWN;
    private float stateTime;

    public Hero(HeroAnimations animations, float x, float y) {
        super(x, y, SPEED, MAX_HEALTH);
        this.animations = animations;
        // Centered on the body (not on the sword effects), feet at the sprite's bottom.
        setHitbox((BODY_WIDTH - HITBOX_WIDTH) / 2f, 0f, HITBOX_WIDTH, HITBOX_HEIGHT);
    }

    /** Stores what the player wants this frame; applied in {@link #update(float)}. */
    public void handleInput(Vector2 direction, boolean attackPressed) {
        moveInput.set(direction);
        isAttackRequested = attackPressed;
    }

    @Override
    public void update(float delta) {
        updateTimers(delta);
        stateTime += delta;
        if (state == HeroState.DEAD) {
            return;
        }
        if (isDead()) {
            changeState(HeroState.DEAD);
        } else if (isBusy()) {
            finishBusyState(delta);
        } else {
            updateFreeState(delta);
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion frame = getCurrentAnimation().getKeyFrame(stateTime);
        float width = frame.getRegionWidth() * SCALE;
        float height = frame.getRegionHeight() * SCALE;
        if (isMirrored()) {
            batch.draw(frame, position.x + BODY_WIDTH, position.y, -width, height);
        } else {
            batch.draw(frame, position.x, position.y, width, height);
        }
    }

    @Override
    public void takeDamage(int amount) {
        int healthBefore = health;
        super.takeDamage(amount);
        // No hurt reaction when the hit was ignored (invincible) or killed the hero.
        if (health < healthBefore && !isDead()) {
            nextAttackIndex = 0;
            isAttackBuffered = false;
            changeState(HeroState.HURT);
        }
    }

    public HeroState getState() {
        return state;
    }

    private boolean isBusy() {
        return state == HeroState.ATTACK || state == HeroState.HURT;
    }

    private void finishBusyState(float delta) {
        if (state == HeroState.ATTACK) {
            updateAttack(delta);
            return;
        }
        if (getCurrentAnimation().isAnimationFinished(stateTime)) {
            changeState(HeroState.IDLE);
        }
    }

    private void updateAttack(float delta) {
        // Slow drift during a strike; facing stays locked so the sprite does not flip mid-swing.
        position.mulAdd(moveInput, speed * ATTACK_MOVE_FACTOR * delta);
        if (currentAttackIndex == HeroAnimations.THRUST_INDEX) {
            position.x += (isMirrored() ? -1f : 1f) * THRUST_LUNGE_SPEED * delta;
        }
        if (isAttackRequested) {
            isAttackBuffered = true;
        }
        if (!getCurrentAnimation().isAnimationFinished(stateTime)) {
            return;
        }
        if (isAttackBuffered) {
            startAttack();
        } else {
            comboWindowTimer = COMBO_WINDOW;
            changeState(HeroState.IDLE);
        }
    }

    private void updateFreeState(float delta) {
        if (comboWindowTimer > 0f) {
            comboWindowTimer -= delta;
            if (comboWindowTimer <= 0f) {
                nextAttackIndex = 0;
            }
        }
        if (isAttackRequested) {
            startAttack();
        } else if (moveInput.isZero()) {
            changeState(HeroState.IDLE);
        } else {
            updateFacing();
            changeState(HeroState.WALK);
            position.mulAdd(moveInput, speed * delta);
        }
    }

    private void startAttack() {
        currentAttackIndex = nextAttackIndex;
        nextAttackIndex = (nextAttackIndex + 1) % COMBO_LENGTH;
        isAttackBuffered = false;
        comboWindowTimer = 0f;
        // Set directly: a chained attack keeps the ATTACK state but must restart its animation.
        state = HeroState.ATTACK;
        stateTime = 0f;
    }

    private Animation<TextureRegion> getCurrentAnimation() {
        if (state == HeroState.ATTACK) {
            return animations.getAttack(currentAttackIndex);
        }
        return animations.get(state, facing);
    }

    private boolean isMirrored() {
        // Walk-side and attack frames face right, so they are mirrored when looking left.
        return facing == Facing.LEFT && (state == HeroState.WALK || state == HeroState.ATTACK);
    }

    private void updateFacing() {
        if (Math.abs(moveInput.x) > Math.abs(moveInput.y)) {
            facing = moveInput.x > 0 ? Facing.RIGHT : Facing.LEFT;
        } else {
            facing = moveInput.y > 0 ? Facing.UP : Facing.DOWN;
        }
    }

    private void changeState(HeroState newState) {
        if (newState != state) {
            state = newState;
            stateTime = 0f;
        }
    }
}
