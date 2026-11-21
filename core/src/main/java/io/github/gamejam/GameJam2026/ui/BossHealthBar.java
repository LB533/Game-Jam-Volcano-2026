package io.github.gamejam.GameJam2026.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Matrix4;

/**
 * HUD bar for the current boss, centered at the bottom of the screen with its name above it.
 */
public class BossHealthBar {

    private static final float WIDTH_RATIO = 0.6f;
    private static final float BOTTOM_MARGIN = 20f;
    private static final float BAR_HEIGHT = 14f;
    private static final float BORDER = 2f;
    private static final float NAME_GAP = 6f;

    private static final Color FRAME_LIGHT = new Color(0.9f, 0.9f, 0.95f, 1f);
    private static final Color EMPTY = new Color(0.2f, 0.12f, 0.2f, 1f);
    private static final Color FULL = new Color(0.75f, 0.3f, 0.45f, 1f);
    private static final Color FULL_SHINE = new Color(0.95f, 0.55f, 0.65f, 1f);

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final BitmapFont font = new BitmapFont();
    private final GlyphLayout layout = new GlyphLayout();

    /** Draws the bar in HUD coordinates ({@code worldWidth} = visible width in world units). */
    public void render(Matrix4 projection, SpriteBatch batch, float worldWidth, String name,
                       int health, int maxHealth) {
        float width = worldWidth * WIDTH_RATIO;
        float x = (worldWidth - width) / 2f;
        float y = BOTTOM_MARGIN;
        float ratio = maxHealth > 0 ? Math.max(0f, (float) health / maxHealth) : 0f;
        float innerWidth = width - BORDER * 2f;
        float innerHeight = BAR_HEIGHT - BORDER * 2f;

        shapes.setProjectionMatrix(projection);
        shapes.begin(ShapeType.Filled);
        shapes.setColor(FRAME_LIGHT);
        shapes.rect(x, y, width, BAR_HEIGHT);
        shapes.setColor(EMPTY);
        shapes.rect(x + BORDER, y + BORDER, innerWidth, innerHeight);
        shapes.setColor(FULL);
        shapes.rect(x + BORDER, y + BORDER, innerWidth * ratio, innerHeight);
        shapes.setColor(FULL_SHINE);
        shapes.rect(x + BORDER, y + BAR_HEIGHT - BORDER - 2f, innerWidth * ratio, 2f);
        shapes.end();

        layout.setText(font, name);
        batch.setProjectionMatrix(projection);
        batch.begin();
        font.draw(batch, name, (worldWidth - layout.width) / 2f, y + BAR_HEIGHT + NAME_GAP + layout.height);
        batch.end();
    }

    public void dispose() {
        shapes.dispose();
        font.dispose();
    }
}
