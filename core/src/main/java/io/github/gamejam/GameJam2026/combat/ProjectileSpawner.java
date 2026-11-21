package io.github.gamejam.GameJam2026.combat;

/**
 * Whoever owns the list of projectiles (the game screen). Behaviors use it to fire
 * without knowing where projectiles are stored, updated and drawn.
 */
public interface ProjectileSpawner {
    void spawn(Projectile projectile);
}
