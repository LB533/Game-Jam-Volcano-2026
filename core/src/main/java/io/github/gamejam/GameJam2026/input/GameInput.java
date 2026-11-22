package io.github.gamejam.GameJam2026.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerMapping;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * Reads the keyboard and any gamepad, and exposes the player's intent (move, attack, menu).
 * Gamepads go through libGDX's standard mapping, so PlayStation, Xbox, Switch and most generic
 * pads behave the same: left stick to move, left face button (square on PS4) to attack.
 */
public class GameInput {

    private static final int DEBUG_SPAWN_SLOTS = 9;

    private static final float DEAD_ZONE = 0.25f;

    private static final float STICK_MENU_THRESHOLD = 0.6f;

    private final Vector2 direction = new Vector2();
    private int lastPadStep;
    private boolean wasPadConfirmDown;
    private boolean isPadAvailable = true;
    private boolean wasPadAttackDown;
    private boolean wasPadStartDown;

    // Keys are GLFW physical positions: W/A are the Z/Q keys on an AZERTY keyboard.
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
        if (direction.isZero()) {
            readStick();
        }
        return direction.nor();
    }

    public boolean isAttackPressed() {
        boolean isPadPressed = isPadAttackJustPressed();
        return Gdx.input.isKeyJustPressed(Keys.SPACE) || isPadPressed;
    }

    public boolean isMenuButtonPressed() {
        boolean isPadPressed = isPadStartJustPressed();
        return Gdx.input.isKeyJustPressed(Keys.ESCAPE) || isPadPressed;
    }

    /** Menu navigation this frame: -1 left, +1 right, 0 none (keys, d-pad or stick, edge only). */
    public int getMenuStep() {
        int padStep = readPadStep();
        boolean isNewPadStep = padStep != 0 && padStep != lastPadStep;
        lastPadStep = padStep;
        if (Gdx.input.isKeyJustPressed(Keys.LEFT) || Gdx.input.isKeyJustPressed(Keys.A)) {
            return -1;
        }
        if (Gdx.input.isKeyJustPressed(Keys.RIGHT) || Gdx.input.isKeyJustPressed(Keys.D)) {
            return 1;
        }
        return isNewPadStep ? padStep : 0;
    }

    /** Menu validation: Enter, Space or the pad's A / cross button. */
    public boolean isConfirmPressed() {
        Controller pad = getController();
        boolean isDown = pad != null && isButtonDown(pad, pad.getMapping().buttonA);
        boolean isPadPressed = isDown && !wasPadConfirmDown;
        wasPadConfirmDown = isDown;
        return Gdx.input.isKeyJustPressed(Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Keys.SPACE)
                || isPadPressed;
    }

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

    /** Puts the left stick into {@code direction}; Y is inverted (stick up is negative). */
    private void readStick() {
        Controller pad = getController();
        if (pad == null) {
            return;
        }
        ControllerMapping mapping = pad.getMapping();
        if (mapping.axisLeftX == ControllerMapping.UNDEFINED
                || mapping.axisLeftY == ControllerMapping.UNDEFINED) {
            return;
        }
        direction.set(pad.getAxis(mapping.axisLeftX), -pad.getAxis(mapping.axisLeftY));
        if (direction.len() < DEAD_ZONE) {
            direction.set(0f, 0f);
        }
    }

    /** Held horizontal direction on the d-pad or left stick: -1, 0 or +1. */
    private int readPadStep() {
        Controller pad = getController();
        if (pad == null) {
            return 0;
        }
        ControllerMapping mapping = pad.getMapping();
        if (isButtonDown(pad, mapping.buttonDpadLeft)) {
            return -1;
        }
        if (isButtonDown(pad, mapping.buttonDpadRight)) {
            return 1;
        }
        if (mapping.axisLeftX == ControllerMapping.UNDEFINED) {
            return 0;
        }
        float x = pad.getAxis(mapping.axisLeftX);
        return Math.abs(x) < STICK_MENU_THRESHOLD ? 0 : (x < 0 ? -1 : 1);
    }

    private boolean isPadAttackJustPressed() {
        Controller pad = getController();
        boolean isDown = pad != null && isButtonDown(pad, pad.getMapping().buttonX);
        boolean isJustPressed = isDown && !wasPadAttackDown;
        wasPadAttackDown = isDown;
        return isJustPressed;
    }

    private boolean isPadStartJustPressed() {
        Controller pad = getController();
        boolean isDown = pad != null && isButtonDown(pad, pad.getMapping().buttonStart);
        boolean isJustPressed = isDown && !wasPadStartDown;
        wasPadStartDown = isDown;
        return isJustPressed;
    }

    private boolean isButtonDown(Controller pad, int button) {
        return button != ControllerMapping.UNDEFINED && pad.getButton(button);
    }

    /** The pad used last, or the first one plugged in; null if there is none. */
    private Controller getController() {
        if (!isPadAvailable) {
            return null;
        }
        try {
            Controller current = Controllers.getCurrent();
            if (current != null) {
                return current;
            }
            Array<Controller> plugged = Controllers.getControllers();
            return plugged.size > 0 ? plugged.first() : null;
        } catch (Throwable error) {
            // Native library missing on this platform: stay playable on the keyboard.
            Gdx.app.error("GameInput", "Gamepad support disabled: " + error);
            isPadAvailable = false;
            return null;
        }
    }
}
