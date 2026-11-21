package io.github.gamejam.GameJam2026.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.gamejam.GameJam2026.entity.Entity;

/**
 * Development overlay: draws each entity's hitbox (red), active attack zone (yellow) and origin (green cross).
 */
public class DebugRenderer {

    private static final float CROSS_SIZE = 4f;

    private final ShapeRenderer shapes = new ShapeRenderer();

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
