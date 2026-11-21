package io.github.gamejam.GameJam2026.entity.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;

/** Loads the enemies atlas once and hands out shared animations. */
public class EnemyAssets implements Disposable {
    public static final String ATLAS_PATH = "sprites/enemies/enemies.atlas";
    public static final String SPORE_REGION = "spore";

    private TextureAtlas atlas;   // null until load(), or if the file is missing
    private final ObjectMap<String, Animation<TextureRegion>> animations = new ObjectMap<>();

    /** Call once at startup. A missing atlas is logged, not fatal: enemies are just invisible. */
    public void load() {
        if (Gdx.files.internal(ATLAS_PATH).exists()) {
            atlas = new TextureAtlas(Gdx.files.internal(ATLAS_PATH));
        } else {
            Gdx.app.log("EnemyAssets", "Missing atlas, enemies will be invisible: " + ATLAS_PATH);
        }
    }

    /** Returns the looping animation for this enemy type, or null if its art is not there yet. */
    public Animation<TextureRegion> getAnimation(EnemyType type) {
        return getAnimation(type.regionName, type.frameDuration);
    }

    /** Same, for any region of the enemies atlas (e.g. a projectile like {@link #SPORE_REGION}). */
    public Animation<TextureRegion> getAnimation(String regionName, float frameDuration) {
        if (animations.containsKey(regionName)) {
            return animations.get(regionName);
        }
        Animation<TextureRegion> animation = null;
        if (atlas != null) {
            Array<TextureAtlas.AtlasRegion> frames = atlas.findRegions(regionName);
            if (frames.size > 0) {
                animation = new Animation<TextureRegion>(frameDuration, frames, Animation.PlayMode.LOOP);
            }
        }
        animations.put(regionName, animation);
        return animation;
    }

    @Override
    public void dispose() {
        if (atlas != null) {
            atlas.dispose();
        }
    }
}
