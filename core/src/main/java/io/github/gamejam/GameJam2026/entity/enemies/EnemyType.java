package io.github.gamejam.GameJam2026.entity.enemies;

/** Stats, atlas region and hitbox of every enemy. Tweak numbers here to balance the game. */
public enum EnemyType {
    //                  speed, health, damage, atlas region,          s/frame, scale, hitbox in frame pixels (x, y, w, h)
    SPRING_LARVA(        35f,   3,      10,     "spring_larva",        0.12f,   2f,    2, 4, 28, 14),
    SPRING_SPORE_FLOWER(  0f,   4,      8,      "spring_spore_flower", 0.15f,   2f,    5, 0, 22, 28),
    // Summer: the adult forms of the spring enemies (the larva became a fly, the flower a sunflower).
    SUMMER_FLY(          90f,   2,      8,      "summer_fly",          0.06f,   2f,    3, 5, 26, 16),
    SUMMER_SUNFLOWER(     0f,   6,      10,     "summer_sunflower",    0.15f,   2f,    3, 0, 24, 28),
    // Autumn: decay. The moldy fly releases larvae on death, the mushroom fires spore rings.
    AUTUMN_MOLDY_FLY(    45f,   5,      10,     "autumn_moldy_fly",    0.12f,   2f,    3, 2, 26, 18),
    AUTUMN_MUSHROOM(      0f,   6,      8,      "autumn_mushroom",     0.18f,   2f,    3, 0, 26, 28),
    // Winter: the last, frozen generation. The carcass shatters on death, the flower snipes.
    WINTER_FROZEN_CARCASS(25f,  10,     12,     "winter_frozen_carcass", 0.2f,  2f,    3, 0, 24, 18),
    WINTER_FROZEN_FLOWER( 0f,   5,      12,     "winter_frozen_flower", 0.2f,   2f,    5, 0, 22, 28),
    // Boss: its own atlas (boss_spring.atlas); 64x64 frames, the body rising out of the hole.
    SPRING_EARTHWORM(    80f,   30,     15,     "earthworm_idle",      0.15f,   2f,    15, 9, 26, 54),
    // Boss: boss_summer.atlas; 64x64 side view, hitbox on the body without the wings.
    SUMMER_HORNET_QUEEN(220f,   40,     15,     "hornet_fly",          0.05f,   2f,    6, 10, 50, 28),
    // Boss: boss_autumn.atlas; 64x64 front view, hitbox on the torso and stake (not the arms).
    AUTUMN_SCARECROW(     0f,   50,     12,     "scarecrow_idle",      0.2f,    2f,    18, 0, 28, 54),
    // Final boss: boss_winter.atlas; 64x64 side view, hitbox on the robe (not the scythe).
    WINTER_REAPER(       60f,   60,     15,     "reaper_float",        0.15f,   2f,    16, 6, 30, 50);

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
