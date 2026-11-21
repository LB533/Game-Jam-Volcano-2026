package io.github.gamejam.GameJam2026.entity.enemies;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * Keeps enemies from stacking on top of each other: every overlapping pair is pushed apart
 * along the axis where they overlap the least, each enemy moving half of the distance
 * (or the mobile one moving all of it, when the other is a static turret).
 */
public final class EnemySeparation {

    private EnemySeparation() {
    }

    /** Call once per frame, after the enemies have moved. Checks every pair (fine for a few hundred). */
    public static void resolve(Array<Enemy> enemies) {
        for (int i = 0; i < enemies.size; i++) {
            Enemy first = enemies.get(i);
            for (int j = i + 1; j < enemies.size; j++) {
                separate(first, enemies.get(j));
            }
        }
    }

    private static void separate(Enemy first, Enemy second) {
        boolean firstStatic = first.getType().isStatic();
        boolean secondStatic = second.getType().isStatic();
        if (firstStatic && secondStatic) {
            return;
        }
        Rectangle a = first.getHitbox();
        Rectangle b = second.getHitbox();
        if (!a.overlaps(b)) {
            return;
        }
        float overlapX = Math.min(a.x + a.width, b.x + b.width) - Math.max(a.x, b.x);
        float overlapY = Math.min(a.y + a.height, b.y + b.height) - Math.max(a.y, b.y);
        // A static enemy (turret) doesn't move: the other one takes the whole push.
        float firstShare = firstStatic ? 0f : (secondStatic ? 1f : 0.5f);
        float secondShare = 1f - firstShare;
        Vector2 p1 = first.getPosition();
        Vector2 p2 = second.getPosition();
        if (overlapX < overlapY) {
            float dir = (a.x + a.width / 2f < b.x + b.width / 2f) ? -1f : 1f;
            first.setPosition(p1.x + dir * overlapX * firstShare, p1.y);
            second.setPosition(p2.x - dir * overlapX * secondShare, p2.y);
        } else {
            float dir = (a.y + a.height / 2f < b.y + b.height / 2f) ? -1f : 1f;
            first.setPosition(p1.x, p1.y + dir * overlapY * firstShare);
            second.setPosition(p2.x, p2.y - dir * overlapY * secondShare);
        }
    }
}
