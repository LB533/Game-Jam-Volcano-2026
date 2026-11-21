package io.github.gamejam.GameJam2026;

import com.badlogic.gdx.Game;
import io.github.gamejam.GameJam2026.screens.MenuScreen;

public class Main extends Game {

    @Override
    public void create() {
        setScreen(new MenuScreen(this));
    }
}
