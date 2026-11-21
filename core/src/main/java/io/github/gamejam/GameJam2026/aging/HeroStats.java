package io.github.gamejam.GameJam2026.aging;

import java.util.EnumMap;
import java.util.Map;

/**
 * Multipliers applied to the hero's base stats, accumulated from the chosen modifiers.
 */
public class HeroStats {

    /** The stats a modifier can change. */
    public enum Stat {
        DAMAGE,
        MOVE_SPEED,
        MAX_HEALTH,
        ATTACK_SPEED,
        COMBO_WINDOW,
        INVINCIBILITY,
        ATTACK_REACH
    }

    private final Map<Stat, Float> multipliers = new EnumMap<>(Stat.class);

    public void multiply(Stat stat, float factor) {
        multipliers.put(stat, get(stat) * factor);
    }

    /** Returns the current multiplier of a stat; 1 means unchanged. */
    public float get(Stat stat) {
        return multipliers.getOrDefault(stat, 1f);
    }
}
