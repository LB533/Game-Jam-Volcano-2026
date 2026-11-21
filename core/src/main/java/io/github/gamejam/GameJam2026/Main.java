package io.github.gamejam.GameJam2026;

import com.badlogic.gdx.Game;
import io.github.gamejam.GameJam2026.screens.GameScreen;
import io.github.gamejam.GameJam2026.screens.MenuScreen;

/** Entry point shared by all platforms: only wires the screens together. */
public class Main extends Game {

    @Override
    public void create() {
        setScreen(new MenuScreen(this));
    }

    @Override
    public void dispose() {
        getScreen().dispose();
        super.dispose();
    }
}
