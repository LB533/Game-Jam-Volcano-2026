package io.github.gamejam.GameJam2026.aging;

import io.github.gamejam.GameJam2026.aging.HeroStats.Stat;

/**
 * A card offered after a boss: one bonus and one malus, each a multiplier on a hero stat.
 */
public class Modifier {

    /** One side of a card: a stat, its multiplier and the text shown to the player. */
    public static class Effect {
        private final Stat stat;
        private final float factor;
        private final String label;

        public Effect(Stat stat, float factor, String label) {
            this.stat = stat;
            this.factor = factor;
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final String name;
    private final Effect bonus;
    private final Effect malus;

    public Modifier(String name, Effect bonus, Effect malus) {
        this.name = name;
        this.bonus = bonus;
        this.malus = malus;
    }

    public void applyTo(HeroStats stats) {
        stats.multiply(bonus.stat, bonus.factor);
        stats.multiply(malus.stat, malus.factor);
    }

    public String getName() {
        return name;
    }

    public Effect getBonus() {
        return bonus;
    }

    public Effect getMalus() {
        return malus;
    }
}
