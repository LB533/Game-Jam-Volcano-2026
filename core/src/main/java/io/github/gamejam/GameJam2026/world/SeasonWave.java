package io.github.gamejam.GameJam2026.world;

import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;

/**
 * The fixed group of regular enemies each season map starts with; the boss only comes once
 * they are all dead. Tweak the counts here to balance a season.
 */
public final class SeasonWave {

    private SeasonWave() {
    }

    /**
     * The enemies of a season (0 = spring ... 3 = winter): turrets first, then the mobile ones,
     * so that if a map has few spawn points the turrets are not the ones left out.
     */
    public static EnemyType[] composition(int season) {
        switch (season) {
            case 1:
                return build(EnemyType.SUMMER_SUNFLOWER, 3, EnemyType.SUMMER_FLY, 8);
            case 2:
                // Each moldy fly also releases 2 larvae on death.
                return build(EnemyType.AUTUMN_MUSHROOM, 3, EnemyType.AUTUMN_MOLDY_FLY, 6);
            case 3:
                return build(EnemyType.WINTER_FROZEN_FLOWER, 3, EnemyType.WINTER_FROZEN_CARCASS, 6);
            default:
                return build(EnemyType.SPRING_SPORE_FLOWER, 3, EnemyType.SPRING_LARVA, 8);
        }
    }

    private static EnemyType[] build(EnemyType turret, int turretCount, EnemyType mobile, int mobileCount) {
        EnemyType[] wave = new EnemyType[turretCount + mobileCount];
        for (int i = 0; i < wave.length; i++) {
            wave[i] = i < turretCount ? turret : mobile;
        }
        return wave;
    }
}
