package io.github.gamejam.GameJam2026;

import com.badlogic.gdx.Game;
import io.github.gamejam.GameJam2026.screens.GameScreen;

/** Entry point shared by all platforms: only wires the screens together. */
public class Main extends Game {

    @Override
    public void create() {
        setScreen(new GameScreen());
    }

    @Override
    public void dispose() {
        getScreen().dispose();
        super.dispose();
    }
}
