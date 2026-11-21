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
    private final Rectangle hitbox = new Rectangle();
    private final Vector2 hitboxOffset = new Vector2();

    protected Entity(float x, float y, float speed, int maxHealth) {
        this.position.set(x, y);
        this.speed = speed;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    /** Called once per frame with the time elapsed since the last frame, in seconds. */
    public abstract void update(float delta);

    public void render(SpriteBatch batch) {
        if (sprite != null) {
            batch.draw(sprite, position.x, position.y);
        }
    }

    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    public boolean isDead() {
        return health <= 0;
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

    public Vector2 getPosition() {
        return position;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }
}
