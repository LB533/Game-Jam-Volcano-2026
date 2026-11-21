package io.github.gamejam.GameJam2026.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.Vector2;

/**
 * Reads the keyboard and exposes the player's intent (move direction, attack).
 */
public class GameInput {

    private static final int DEBUG_SPAWN_SLOTS = 9;

    private final Vector2 direction = new Vector2();

    // Keys are GLFW physical positions: W/A are the Z/Q keys on an AZERTY keyboard.
    // TODO: add gamepad support.
    public Vector2 getMoveDirection() {
        direction.set(0f, 0f);
        if (Gdx.input.isKeyPressed(Keys.W)) {
            direction.y += 1f;
        }
        if (Gdx.input.isKeyPressed(Keys.S)) {
            direction.y -= 1f;
        }
        if (Gdx.input.isKeyPressed(Keys.A)) {
            direction.x -= 1f;
        }
        if (Gdx.input.isKeyPressed(Keys.D)) {
            direction.x += 1f;
        }
        return direction.nor();
    }

    public boolean isAttackPressed() {
        return Gdx.input.isKeyJustPressed(Keys.SPACE);
    }

    public boolean isMenuButtonPressed() { return Gdx.input.isKeyJustPressed(Keys.ESCAPE); }

    public boolean isDebugTogglePressed() {
        return Gdx.input.isKeyJustPressed(Keys.F1);
    }

    /** Dev shortcut to test the health bar and the hurt animation. */
    public boolean isDebugHurtPressed() {
        return Gdx.input.isKeyJustPressed(Keys.H);
    }

    /**
     * Dev shortcut to spawn a test enemy: returns 1 to 9 when that number key (top row or
     * numpad) was just pressed, 0 otherwise.
     */
    public int getDebugSpawnSlot() {
        for (int slot = 1; slot <= DEBUG_SPAWN_SLOTS; slot++) {
            if (Gdx.input.isKeyJustPressed(Keys.NUM_0 + slot)
                    || Gdx.input.isKeyJustPressed(Keys.NUMPAD_0 + slot)) {
                return slot;
            }
        }
        return 0;
    }

    /** Dev shortcut: 0 (top row or numpad) spawns the autumn boss. */
    public boolean isDebugAutumnBossPressed() {
        return Gdx.input.isKeyJustPressed(Keys.NUM_0) || Gdx.input.isKeyJustPressed(Keys.NUMPAD_0);
    }

    /** Dev shortcut: minus (top row or numpad) spawns the winter boss. */
    public boolean isDebugWinterBossPressed() {
        return Gdx.input.isKeyJustPressed(Keys.MINUS)
                || Gdx.input.isKeyJustPressed(Keys.NUMPAD_SUBTRACT);
    }
}
