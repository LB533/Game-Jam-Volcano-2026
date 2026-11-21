package io.github.gamejam.GameJam2026.entity.hero;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

/**
 * Loads the hero atlas and gives the animation matching a state and a facing.
 */
public class HeroAnimations {

    /** Index in the combo of the thrust, the last hit. */
    public static final int THRUST_INDEX = 2;

    private static final String PHASE_1_ATLAS = "sprites/hero/hero_phase1.atlas";
    private static final String PHASE_2_ATLAS = "sprites/hero/hero_phase2.atlas";

    private final TextureAtlas atlas;
    private final Animation<TextureRegion> idle;
    private final Animation<TextureRegion> walkDown;
    private final Animation<TextureRegion> walkUp;
    private final Animation<TextureRegion> walkSide;
    private final Animation<TextureRegion> attack;
    private final Animation<TextureRegion> thrust;
    private final Animation<TextureRegion> hurt;
    private final Animation<TextureRegion> dead;

    public HeroAnimations(String atlasPath) {
        atlas = new TextureAtlas(atlasPath);
        idle = load("hero_idle", 0.3f, PlayMode.LOOP);
        walkDown = load("hero_walk_down", 0.12f, PlayMode.LOOP);
        walkUp = load("hero_walk_up", 0.12f, PlayMode.LOOP);
        walkSide = load("hero_walk_side", 0.12f, PlayMode.LOOP);
        attack = load("hero_attack", 0.1f, PlayMode.NORMAL);
        thrust = load("hero_thrust", 0.14f, PlayMode.NORMAL);
        hurt = load("hero_hurt", 0.3f, PlayMode.NORMAL);
        dead = load("hero_dead", 1f, PlayMode.NORMAL);
    }

    /**
     * Picks the hero sprites for a map: the spring map uses the first phase, every later map
     * the second one (TODO: dedicated sprites for autumn and winter).
     */
    public static String atlasForMap(String mapFile) {
        return mapFile.endsWith("map_printemps.tmx") ? PHASE_1_ATLAS : PHASE_2_ATLAS;
    }

    public Animation<TextureRegion> get(HeroState state, Facing facing) {
        switch (state) {
            case WALK:
                return getWalk(facing);
            case ATTACK:
                return attack;
            case HURT:
                return hurt;
            case DEAD:
                return dead;
            default:
                return idle;
        }
    }

    /** Animation of the combo hit at the given index (0, 1 = slash, 2 = thrust). */
    public Animation<TextureRegion> getAttack(int comboIndex) {
        return comboIndex == THRUST_INDEX ? thrust : attack;
    }

    public void dispose() {
        atlas.dispose();
    }

    private Animation<TextureRegion> getWalk(Facing facing) {
        switch (facing) {
            case UP:
                return walkUp;
            case DOWN:
                return walkDown;
            default:
                return walkSide;
        }
    }

    private Animation<TextureRegion> load(String name, float frameDuration, PlayMode mode) {
        Array<TextureAtlas.AtlasRegion> frames = atlas.findRegions(name);
        if (frames.isEmpty()) {
            throw new IllegalStateException("Missing hero animation in atlas: " + name);
        }
        return new Animation<TextureRegion>(frameDuration, frames, mode);
    }
}
