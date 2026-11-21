package io.github.gamejam.GameJam2026.entity.enemies;

/** Stats and atlas region of every enemy. Tweak numbers here to balance the game. */
public enum EnemyType {
    //            speed, health, damage, atlas region,   seconds per frame
    SPRING_LARVA( 35f,   3,      1,      "spring_larva", 0.12f);

    public final float speed;
    public final int maxHealth;
    public final int damage;
    public final String regionName;
    public final float frameDuration;

    EnemyType(float speed, int maxHealth, int damage, String regionName, float frameDuration) {
        this.speed = speed;
        this.maxHealth = maxHealth;
        this.damage = damage;
        this.regionName = regionName;
        this.frameDuration = frameDuration;
    }
}
