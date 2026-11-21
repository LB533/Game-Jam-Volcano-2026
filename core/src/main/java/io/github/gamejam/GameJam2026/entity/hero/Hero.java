package io.github.gamejam.GameJam2026.entity.hero;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.aging.HeroStats;
import io.github.gamejam.GameJam2026.aging.HeroStats.Stat;
import io.github.gamejam.GameJam2026.entity.Entity;

/**
 * The player's character: moves, attacks and plays the animation of its current state.
 */
public class Hero extends Entity {

    private static final float SPEED = 200f;
    private static final int MAX_HEALTH = 100;
    private static final float BASE_INVINCIBILITY = 0.5f;
    private static final float ATTACK_MOVE_FACTOR = 0.3f;
    private static final int COMBO_LENGTH = 3;
    private static final float COMBO_WINDOW = 0.3f;
    private static final float THRUST_LUNGE_SPEED = 150f;
    private static final float SCALE = 0.5f;
    private static final float SLASH_SIZE = 56f;
    private static final float SLASH_OFFSET_Y = 4f;
    private static final float SLASH_ACTIVE_FROM = 0.1f;
    private static final float SLASH_ACTIVE_TO = 0.3f;
    private static final float THRUST_WIDTH = 80f;
    private static final float THRUST_HEIGHT = 16f;
    private static final float THRUST_OFFSET_Y = 28f;
    private static final float THRUST_ACTIVE_FROM = 0.14f;
    private static final float THRUST_ACTIVE_TO = 0.28f;
    private static final float HITBOX_WIDTH = 30f;
    private static final float HITBOX_HEIGHT = 60f;
    // Width of the body alone, so mirrored attack frames (with long sword effects) stay in place.
    private static final float BODY_WIDTH = 95f * SCALE;

    private final HeroAnimations animations;
    private final Vector2 moveInput = new Vector2();
    private final Rectangle attackHitbox = new Rectangle();
    private HeroStats stats = new HeroStats();
    private float damageCarry;
    private int strikeDamage;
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
        this.strikeDamage = attackDamage;
        // Centered on the body (not on the sword effects), feet at the sprite's bottom.
        setHitbox((BODY_WIDTH - HITBOX_WIDTH) / 2f, 0f, HITBOX_WIDTH, HITBOX_HEIGHT);
    }

    /** Applies the modifiers chosen so far: call once, right after creating the hero. */
    public void applyStats(HeroStats newStats) {
        stats = newStats;
        speed = SPEED * stats.get(Stat.MOVE_SPEED);
        maxHealth = Math.round(MAX_HEALTH * stats.get(Stat.MAX_HEALTH));
        health = maxHealth;
        invincibilityDuration = BASE_INVINCIBILITY * stats.get(Stat.INVINCIBILITY);
    }

    /** Stores what the player wants this frame; applied in {@link #update(float)}. */
    public void handleInput(Vector2 direction, boolean attackPressed) {
        moveInput.set(direction);
        isAttackRequested = attackPressed;
    }

    @Override
    public void update(float delta) {
        updateTimers(delta);
        // Attack speed also stretches the strike's hitbox timing, which reads stateTime.
        stateTime += state == HeroState.ATTACK ? delta * stats.get(Stat.ATTACK_SPEED) : delta;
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

    /**
     * Zone hit by the current strike, or null outside its active frames. Slashes are squares
     * in front of the body, the thrust is a long rectangle; both follow the mirrored sprite.
     */
    @Override
    public Rectangle getAttackHitbox() {
        if (state != HeroState.ATTACK) {
            return null;
        }
        boolean isThrust = currentAttackIndex == HeroAnimations.THRUST_INDEX;
        float from = isThrust ? THRUST_ACTIVE_FROM : SLASH_ACTIVE_FROM;
        float to = isThrust ? THRUST_ACTIVE_TO : SLASH_ACTIVE_TO;
        if (stateTime < from || stateTime > to) {
            return null;
        }
        float reach = stats.get(Stat.ATTACK_REACH);
        float width = (isThrust ? THRUST_WIDTH : SLASH_SIZE) * reach;
        float height = (isThrust ? THRUST_HEIGHT : SLASH_SIZE) * reach;
        float offsetY = isThrust ? THRUST_OFFSET_Y : SLASH_OFFSET_Y;
        Rectangle body = getHitbox();
        float x = isMirrored() ? body.x - width : body.x + body.width;
        return attackHitbox.set(x, position.y + offsetY, width, height);
    }

    /** Damage of the current strike, fixed when it starts so one hit never changes mid-swing. */
    @Override
    public int getAttackDamage() {
        return strikeDamage;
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
            comboWindowTimer = COMBO_WINDOW * stats.get(Stat.COMBO_WINDOW);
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
        // Whole-number damage with a carry, so x1.3 gives 2 damage every few hits.
        // shortcut: a multiplier below 1 still deals at least 1; fix when a card cuts damage.
        damageCarry += attackDamage * stats.get(Stat.DAMAGE);
        strikeDamage = Math.max(1, (int) damageCarry);
        damageCarry -= (int) damageCarry;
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
