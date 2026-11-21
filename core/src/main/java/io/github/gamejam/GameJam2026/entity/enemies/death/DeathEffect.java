package io.github.gamejam.GameJam2026.entity.enemies.death;

import io.github.gamejam.GameJam2026.entity.enemies.Enemy;

/** Something an enemy leaves behind when it dies (new enemies, a burst of shots...). */
public interface DeathEffect {
    void trigger(Enemy enemy);
}
