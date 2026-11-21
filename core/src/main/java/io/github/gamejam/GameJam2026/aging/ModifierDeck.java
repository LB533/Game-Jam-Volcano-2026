package io.github.gamejam.GameJam2026.aging;

import io.github.gamejam.GameJam2026.aging.HeroStats.Stat;
import io.github.gamejam.GameJam2026.aging.Modifier.Effect;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Every modifier card of the game and the random draw offered after a boss.
 */
public final class ModifierDeck {

    private static final List<Modifier> ALL = Arrays.asList(
            new Modifier("Sword Mastery",
                    new Effect(Stat.DAMAGE, 1.3f, "Damage +30%"),
                    new Effect(Stat.MOVE_SPEED, 0.85f, "Move speed -15%")),
            new Modifier("Short Breath",
                    new Effect(Stat.ATTACK_SPEED, 1.25f, "Attack speed +25%"),
                    new Effect(Stat.MAX_HEALTH, 0.8f, "Max health -20%")),
            new Modifier("Wisdom of Years",
                    new Effect(Stat.COMBO_WINDOW, 1.5f, "Combo window +50%"),
                    new Effect(Stat.MOVE_SPEED, 0.9f, "Move speed -10%")),
            new Modifier("Armor of Age",
                    new Effect(Stat.INVINCIBILITY, 2f, "Invincibility time x2"),
                    new Effect(Stat.MAX_HEALTH, 0.85f, "Max health -15%")),
            new Modifier("Steady Hands",
                    new Effect(Stat.ATTACK_REACH, 1.4f, "Attack reach +40%"),
                    new Effect(Stat.ATTACK_SPEED, 0.8f, "Attack speed -20%")));

    private ModifierDeck() {
    }

    /** Draws up to {@code count} different cards, skipping the ones already chosen. */
    public static List<Modifier> draw(int count, Collection<Modifier> excluded, Random random) {
        List<Modifier> available = new ArrayList<>(ALL);
        available.removeAll(excluded);
        Collections.shuffle(available, random);
        return new ArrayList<>(available.subList(0, Math.min(count, available.size())));
    }
}
