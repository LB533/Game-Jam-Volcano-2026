package io.github.gamejam.GameJam2026.entity.enemies;

/** Stats, atlas region and hitbox of every enemy. Tweak numbers here to balance the game. */
public enum EnemyType {
    //                  speed, health, damage, atlas region,          s/frame, scale, hitbox in frame pixels (x, y, w, h)
    SPRING_LARVA(        35f,   3,      10,     "spring_larva",        0.12f,   2f,    2, 4, 28, 14),
    SPRING_SPORE_FLOWER(  0f,   4,      8,      "spring_spore_flower", 0.15f,   2f,    5, 0, 22, 28),
    // Boss: its own atlas (boss_spring.atlas); 64x64 frames, the body rising out of the hole.
    SPRING_EARTHWORM(    80f,   30,     15,     "earthworm_idle",      0.15f,   2f,    15, 9, 26, 54);

    public final float speed;
    public final int maxHealth;
    public final int damage;
    public final String regionName;
    public final float frameDuration;
    /** Draw scale; an integer keeps the pixel art crisp. */
    public final float scale;
    /** Hitbox measured on the unscaled 32x32 frame, from its bottom-left corner. */
    public final float hitboxX;
    public final float hitboxY;
    public final float hitboxWidth;
    public final float hitboxHeight;

    EnemyType(float speed, int maxHealth, int damage, String regionName, float frameDuration, float scale,
              float hitboxX, float hitboxY, float hitboxWidth, float hitboxHeight) {
        this.speed = speed;
        this.maxHealth = maxHealth;
        this.damage = damage;
        this.regionName = regionName;
        this.frameDuration = frameDuration;
        this.scale = scale;
        this.hitboxX = hitboxX;
        this.hitboxY = hitboxY;
        this.hitboxWidth = hitboxWidth;
        this.hitboxHeight = hitboxHeight;
    }

    /** Enemies that never move (turrets): other enemies cannot push them. */
    public boolean isStatic() {
        return speed == 0f;
    }
}
