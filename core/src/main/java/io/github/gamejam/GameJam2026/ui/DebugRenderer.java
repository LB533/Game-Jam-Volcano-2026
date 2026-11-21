package io.github.gamejam.GameJam2026.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.entity.Entity;

/**
 * Development overlay: each entity's hitbox (red), active attack zone (yellow) and origin
 * (green cross).
 */
public class DebugRenderer {

    private static final float CROSS_SIZE = 4f;
    private static final float GRID_SIZE = 64f;

    private final ShapeRenderer shapes = new ShapeRenderer();

    /** Draws a reference grid over the visible area so camera movement can be seen. */
    public void renderGrid(OrthographicCamera camera) {
        float left = camera.position.x - camera.viewportWidth / 2f;
        float right = camera.position.x + camera.viewportWidth / 2f;
        float bottom = camera.position.y - camera.viewportHeight / 2f;
        float top = camera.position.y + camera.viewportHeight / 2f;
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeType.Line);
        shapes.setColor(0.3f, 0.3f, 0.4f, 1f);
        float firstX = (float) Math.floor(left / GRID_SIZE) * GRID_SIZE;
        for (float x = firstX; x <= right; x += GRID_SIZE) {
            shapes.line(x, bottom, x, top);
        }
        float firstY = (float) Math.floor(bottom / GRID_SIZE) * GRID_SIZE;
        for (float y = firstY; y <= top; y += GRID_SIZE) {
            shapes.line(left, y, right, y);
        }
        shapes.end();
    }

    public void render(Matrix4 projection, Entity... entities) {
        shapes.setProjectionMatrix(projection);
        shapes.begin(ShapeType.Line);
        for (Entity entity : entities) {
            Rectangle hitbox = entity.getHitbox();
            shapes.setColor(Color.RED);
            shapes.rect(hitbox.x, hitbox.y, hitbox.width, hitbox.height);
            Rectangle attackHitbox = entity.getAttackHitbox();
            if (attackHitbox != null) {
                shapes.setColor(Color.YELLOW);
                shapes.rect(attackHitbox.x, attackHitbox.y,
                        attackHitbox.width, attackHitbox.height);
            }
            Vector2 origin = entity.getPosition();
            shapes.setColor(Color.GREEN);
            shapes.line(origin.x - CROSS_SIZE, origin.y, origin.x + CROSS_SIZE, origin.y);
            shapes.line(origin.x, origin.y - CROSS_SIZE, origin.x, origin.y + CROSS_SIZE);
        }
        shapes.end();
    }

    public void dispose() {
        shapes.dispose();
    }
}
