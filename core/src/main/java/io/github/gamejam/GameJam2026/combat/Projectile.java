package io.github.gamejam.GameJam2026.combat;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** A shot flying in a straight line until it hits something or its lifetime runs out. */
public class Projectile {
    private final Vector2 position = new Vector2();   // center of the shot
    private final Vector2 velocity = new Vector2();
    private final Rectangle hitbox = new Rectangle();
    private final Animation<TextureRegion> animation;  // null = invisible (missing art)
    private final float size;
    private final float scale;
    private final int damage;
    private float lifetime;
    private float stateTime;
    private boolean alive = true;

    /**
     * @param x, y        start position (center)
     * @param dirX, dirY  direction, any length (normalized here)
     * @param size        hitbox side, in world pixels
     * @param scale       draw scale of the animation frames
     */
    public Projectile(float x, float y, float dirX, float dirY, float speed, int damage,
                      float lifetime, float size, Animation<TextureRegion> animation, float scale) {
        position.set(x, y);
        velocity.set(dirX, dirY);
        if (!velocity.isZero()) {
            velocity.nor().scl(speed);
        }
        this.damage = damage;
        this.lifetime = lifetime;
        this.size = size;
        this.animation = animation;
        this.scale = scale;
    }

    public void update(float delta) {
        position.mulAdd(velocity, delta);
        stateTime += delta;
        lifetime -= delta;
        if (lifetime <= 0f) {
            alive = false;
        }
    }

    public void render(SpriteBatch batch) {
        if (animation == null) {
            return;
        }
        TextureRegion frame = animation.getKeyFrame(stateTime, true);
        float w = frame.getRegionWidth() * scale;
        float h = frame.getRegionHeight() * scale;
        // Sprites are drawn pointing right; rotate them to face where the shot flies.
        batch.draw(frame, position.x - w / 2f, position.y - h / 2f, w / 2f, h / 2f, w, h,
                1f, 1f, velocity.angleDeg());
    }

    /** Hitbox in world coordinates, centered on the shot. */
    public Rectangle getHitbox() {
        return hitbox.set(position.x - size / 2f, position.y - size / 2f, size, size);
    }

    /** Called when the shot touches its target: it disappears. */
    public void hit() {
        alive = false;
    }

    public boolean isAlive() {
        return alive;
    }

    public int getDamage() {
        return damage;
    }
}
