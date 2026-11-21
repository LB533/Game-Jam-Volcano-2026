package io.github.gamejam.GameJam2026.entity.enemies;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import io.github.gamejam.GameJam2026.entity.Entity;
import io.github.gamejam.GameJam2026.entity.enemies.behavior.EnemyBehavior;
import io.github.gamejam.GameJam2026.entity.enemies.death.DeathEffect;

/** An enemy = a type (stats) + a behavior (moveset) + an animation. */
public class Enemy extends Entity {
    private final EnemyType type;
    private final EnemyBehavior behavior;
    private final Animation<TextureRegion> animation;   // null = no sprite yet
    private Entity target;
    private float stateTime = 0f;
    private boolean facingLeft = false;
    private DeathEffect deathEffect;   // null = nothing happens on death
    private boolean hasTriggeredDeath;

    public Enemy(EnemyType type, EnemyBehavior behavior, Animation<TextureRegion> animation, float x, float y) {
        super(x, y, type.speed, type.maxHealth);
        this.type = type;
        this.behavior = behavior;
        this.animation = animation;
        this.attackDamage = type.damage;
        // hitbox measured on the sprite (see EnemyType), scaled like the drawing
        float s = type.scale;
        setHitbox(type.hitboxX * s, type.hitboxY * s, type.hitboxWidth * s, type.hitboxHeight * s);
    }

    @Override
    public void update(float delta) {
        updateTimers(delta);
        if (target == null || isDead()) {
            return;
        }
        behavior.update(this, target, delta);
        applyContactDamage(target);
        if (velocity.x != 0) {
            facingLeft = velocity.x < 0;   // looks where it crawls, i.e. toward the hero
        } else if (!isPushable()) {
            // Rooted enemies (turrets) never move: they turn to watch the hero instead.
            Rectangle own = getHitbox();
            Rectangle other = target.getHitbox();
            facingLeft = other.x + other.width / 2f < own.x + own.width / 2f;
        }
        if (animation != null) {
            stateTime += delta;
            sprite = animation.getKeyFrame(stateTime, true);
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (sprite == null) {
            return;
        }
        float w = sprite.getRegionWidth() * type.scale;
        float h = sprite.getRegionHeight() * type.scale;
        // negative width = mirrored image
        batch.draw(sprite,
                   facingLeft ? position.x + w : position.x, position.y,
                   facingLeft ? -w : w, h);
    }

    /** Called once by the game screen when it removes this dead enemy. */
    public void onDeath() {
        if (deathEffect != null && !hasTriggeredDeath) {
            hasTriggeredDeath = true;
            deathEffect.trigger(this);
        }
    }

    public void setDeathEffect(DeathEffect deathEffect) {
        this.deathEffect = deathEffect;
    }

    /** Whether other enemies can push this one apart (see EnemySeparation). */
    public boolean isPushable() {
        return !type.isStatic();
    }

    /** Touching is enough, no range check; limited by cooldown + target invincibility. */
    protected void applyContactDamage(Entity target) {
        if (collidesWith(target) && canAttack()) {
            target.takeDamage(attackDamage);
            attackTimer = attackCooldown;
        }
    }

    protected Entity getTarget() {
        return target;
    }

    public void setTarget(Entity target) {
        this.target = target;
    }

    public EnemyType getType() {
        return type;
    }
}
