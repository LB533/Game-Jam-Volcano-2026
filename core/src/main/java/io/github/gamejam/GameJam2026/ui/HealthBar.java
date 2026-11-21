package io.github.gamejam.GameJam2026.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Matrix4;

/**
 * HUD health bar in the top-left corner: a pixel heart followed by a segmented bar.
 */
public class HealthBar {

    private static final int SEGMENT_COUNT = 10;
    private static final float MARGIN = 12f;
    private static final float PIXEL = 3f;
    private static final float SEGMENT_WIDTH = 14f;
    private static final float SEGMENT_GAP = 2f;
    private static final float FRAME_PADDING = 4f;
    private static final float BAR_HEIGHT = 22f;
    private static final float HEART_GAP = 8f;

    private static final Color FRAME_LIGHT = new Color(0.9f, 0.9f, 0.95f, 1f);
    private static final Color FRAME_DARK = new Color(0.4f, 0.4f, 0.48f, 1f);
    private static final Color EMPTY = new Color(0.2f, 0.12f, 0.2f, 1f);
    private static final Color FULL = new Color(0.9f, 0.1f, 0.4f, 1f);
    private static final Color FULL_SHINE = new Color(1f, 0.45f, 0.65f, 1f);
    private static final Color OUTLINE = new Color(0.35f, 0.02f, 0.15f, 1f);

    private static final String[] HEART = {
        ".XX...XX.",
        "XXXX.XXXX",
        "XXXXXXXXX",
        "XXXXXXXXX",
        ".XXXXXXX.",
        "..XXXXX..",
        "...XXX...",
        "....X...."
    };

    private final ShapeRenderer shapes = new ShapeRenderer();

    /** Draws the bar; {@code worldTop} is the top edge of the visible area in world units. */
    public void render(Matrix4 projection, float worldTop, int health, int maxHealth) {
        float heartWidth = HEART[0].length() * PIXEL;
        float heartHeight = HEART.length * PIXEL;
        float top = worldTop - MARGIN;

        shapes.setProjectionMatrix(projection);
        shapes.begin(ShapeType.Filled);
        drawHeart(MARGIN, top - heartHeight);
        drawBar(MARGIN + heartWidth + HEART_GAP, top - BAR_HEIGHT, health, maxHealth);
        shapes.end();
    }

    public void dispose() {
        shapes.dispose();
    }

    private void drawHeart(float x, float y) {
        // Outline first (each pixel grown by 1), then the fill on top.
        for (int row = 0; row < HEART.length; row++) {
            for (int col = 0; col < HEART[row].length(); col++) {
                if (HEART[row].charAt(col) == 'X') {
                    shapes.setColor(OUTLINE);
                    shapes.rect(x + col * PIXEL - 1f, heartPixelY(y, row) - 1f,
                            PIXEL + 2f, PIXEL + 2f);
                }
            }
        }
        for (int row = 0; row < HEART.length; row++) {
            for (int col = 0; col < HEART[row].length(); col++) {
                if (HEART[row].charAt(col) == 'X') {
                    boolean isShine = row == 1 && col <= 2;
                    shapes.setColor(isShine ? FULL_SHINE : FULL);
                    shapes.rect(x + col * PIXEL, heartPixelY(y, row), PIXEL, PIXEL);
                }
            }
        }
    }

    private float heartPixelY(float bottom, int row) {
        return bottom + (HEART.length - 1 - row) * PIXEL;
    }

    private void drawBar(float x, float y, int health, int maxHealth) {
        float innerWidth = SEGMENT_COUNT * SEGMENT_WIDTH + (SEGMENT_COUNT - 1) * SEGMENT_GAP;
        float width = innerWidth + FRAME_PADDING * 2f;
        shapes.setColor(FRAME_LIGHT);
        shapes.rect(x, y, width, BAR_HEIGHT);
        shapes.setColor(FRAME_DARK);
        shapes.rect(x + 1f, y + 1f, width - 2f, BAR_HEIGHT - 2f);

        // Round up so any remaining health still shows one segment.
        int filled = maxHealth > 0
                ? (int) Math.ceil((double) health * SEGMENT_COUNT / maxHealth)
                : 0;
        float segmentHeight = BAR_HEIGHT - FRAME_PADDING * 2f;
        for (int i = 0; i < SEGMENT_COUNT; i++) {
            float segmentX = x + FRAME_PADDING + i * (SEGMENT_WIDTH + SEGMENT_GAP);
            float segmentY = y + FRAME_PADDING;
            shapes.setColor(i < filled ? FULL : EMPTY);
            shapes.rect(segmentX, segmentY, SEGMENT_WIDTH, segmentHeight);
            if (i < filled) {
                shapes.setColor(FULL_SHINE);
                shapes.rect(segmentX, segmentY + segmentHeight - 3f, SEGMENT_WIDTH, 2f);
            }
        }
    }
}
