package io.github.gamejam.GameJam2026.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** Base class for everything that lives in the world: hero, enemies, bosses. */
public abstract class Entity {
    protected final Vector2 position = new Vector2();
    protected final Vector2 velocity = new Vector2();
    protected float speed;
    protected int maxHealth;
    protected int health;
    protected TextureRegion sprite;
    protected final Rectangle hitbox = new Rectangle();
    private final Vector2 hitboxOffset = new Vector2();
    protected float invincibilityDuration = 0.5f;   // en secondes
    protected float invincibilityTimer = 0f;
    protected int attackDamage = 1;
    protected float attackRange = 24f;      // distance max en pixels
    protected float attackCooldown = 0.6f;  // temps entre deux attaques
    protected float attackTimer = 0f;

    protected Entity(float x, float y, float speed, int maxHealth) {
        this.position.set(x, y);
        this.speed = speed;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        hitbox.set(x, y, 16, 16);
    }

    /** Called once per frame with the time elapsed since the last frame, in seconds. */
    public abstract void update(float delta);

    public void render(SpriteBatch batch) {
        if (sprite != null) {
            batch.draw(sprite, position.x, position.y);
        }
    }

    /** Counts down cooldowns. Call at the start of update() in every subclass. */
    protected void updateTimers(float delta) {
        if (invincibilityTimer > 0f) invincibilityTimer -= delta;
        if (attackTimer > 0f) attackTimer -= delta;
    }

    /** Moves in the direction (dx, dy) at this entity's speed. Diagonals are not faster. */
    public void move(float dx, float dy, float delta) {
        velocity.set(dx, dy);
        if (!velocity.isZero()) {
            velocity.nor().scl(speed);           // longueur 1, puis vitesse
        }
        position.mulAdd(velocity, delta);        // position += velocity * delta
    }

    public boolean canAttack() {
        return attackTimer <= 0f;
    }

    /** Hits the target if it is in range and the cooldown is over. Returns true if the hit landed. */
    public boolean attack(Entity target) {
        if (!canAttack() || position.dst(target.position) > attackRange) {
            return false;
        }
        target.takeDamage(attackDamage);
        attackTimer = attackCooldown;
        return true;
    }

    public boolean collidesWith(Entity other) {
        return getHitbox().overlaps(other.getHitbox());
    }

    /** Sets the hitbox size and its offset from {@link #position} (the bottom-left corner). */
    protected void setHitbox(float offsetX, float offsetY, float width, float height) {
        hitboxOffset.set(offsetX, offsetY);
        hitbox.setSize(width, height);
    }

    /** Returns the hitbox in world coordinates, following the entity's current position. */
    public Rectangle getHitbox() {
        return hitbox.setPosition(position.x + hitboxOffset.x, position.y + hitboxOffset.y);
    }

    /** Zone currently hurting others, or null when this entity is not striking. */
    public Rectangle getAttackHitbox() {
        return null;
    }

    public void takeDamage(int amount) {
        if (isInvincible() || isDead()) {
            return;
        }
        health = Math.max(0, health - amount);
        invincibilityTimer = invincibilityDuration;
    }

    /** Heals the entity by the specified amount. */
    public void heal(int amount) {
        if (isDead()) {
            return;
        }
        health = Math.min(maxHealth, health + amount);
    }

    public boolean isInvincible() {
        return invincibilityTimer > 0f;
    }

    public boolean isDead() {
        return health <= 0;
    }

    public Vector2 getPosition() {
        return position;
    }

    /** Teleports the entity (spawn, knockback...); the hitbox follows via {@link #getHitbox()}. */
    public void setPosition(float x, float y) {
        position.set(x, y);
    }

    public int getHealth() {
        return health;
    }

    public int getAttackDamage() {
        return attackDamage;
    }

    public int getMaxHealth() {
        return maxHealth;
    }
}
