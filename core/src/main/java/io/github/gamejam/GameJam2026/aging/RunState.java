package io.github.gamejam.GameJam2026.aging;

import java.util.ArrayList;
import java.util.List;

/**
 * What the player keeps from one map to the next: the chosen modifiers and their total effect.
 */
public class RunState {

    private final HeroStats stats = new HeroStats();
    private final List<Modifier> chosen = new ArrayList<>();

    public void choose(Modifier modifier) {
        chosen.add(modifier);
        modifier.applyTo(stats);
    }

    public HeroStats getStats() {
        return stats;
    }

    public List<Modifier> getChosen() {
        return chosen;
    }
}
