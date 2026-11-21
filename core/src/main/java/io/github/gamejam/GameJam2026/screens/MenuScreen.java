package io.github.gamejam.GameJam2026.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.gamejam.GameJam2026.Main;

public class MenuScreen extends ScreenAdapter {


        private static final String TITLE = "GERIA-THON";
        private static final String SUBTITLE = "The day grows old";
        private static final String[] OPTIONS = {"Start Game", "Quit"};
        private static final int START = 0;
        private static final int QUIT = 1;

        private static final Color GOLD = new Color(0.95f, 0.78f, 0.30f, 1f);
        private static final Color TEXT = new Color(0.70f, 0.70f, 0.76f, 1f);
        private static final Color HIGHLIGHT = new Color(1f, 0.92f, 0.55f, 1f);
        private static final Color BG_TOP = new Color(0.10f, 0.08f, 0.14f, 1f);
        private static final Color BG_BOTTOM = new Color(0.02f, 0.02f, 0.03f, 1f);

        private final Main game;
        private final Stage stage;
        private final ShapeRenderer shapes;
        private final BitmapFont titleFont;
        private final BitmapFont subtitleFont;
        private final BitmapFont buttonFont;
        private final TextButton[] buttons = new TextButton[OPTIONS.length];
        private Music bgMusic;

        private int selected = START;
        private int pending = -1;   // option chosen by a click or key, handled in render

        public MenuScreen(Main game) {
            this.game = game;

            stage = new Stage(new ScreenViewport());
            shapes = new ShapeRenderer();

            bgMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/intro.mp3"));

            bgMusic.setLooping(true); // Loops continuously while the screen runs
            bgMusic.setVolume(0.5f);

            titleFont = new BitmapFont();
            titleFont.getData().setScale(3.5f);
            subtitleFont = new BitmapFont();
            subtitleFont.getData().setScale(1.4f);
            buttonFont = new BitmapFont();
            buttonFont.getData().setScale(2f);

            buildUi();
            refreshButtons();
        }

    private void buildUi() {
            Table root = new Table();
            root.setFillParent(true);

            Label title = new Label(TITLE, new Label.LabelStyle(titleFont, GOLD));
            Label subtitle = new Label(SUBTITLE, new Label.LabelStyle(subtitleFont, TEXT));
            root.add(title).padBottom(10).row();
            root.add(subtitle).padBottom(70).row();

            TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
            style.font = buttonFont;

            for (int i = 0; i < OPTIONS.length; i++) {
                final int index = i;
                TextButton button = new TextButton(OPTIONS[i], style);
                button.addListener(new ClickListener() {
                    @Override
                    public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                        if (pointer == -1) {            // mouse hover, not a finger touch
                            selected = index;
                            refreshButtons();
                        }
                    }

                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        selected = index;
                        pending = index;
                    }
                });
                buttons[i] = button;
                root.add(button).padTop(14).row();
            }

            Label hint = new Label("UP / DOWN to choose     ENTER to confirm",
                new Label.LabelStyle(subtitleFont, TEXT));
            hint.addAction(Actions.forever(Actions.sequence(
                Actions.alpha(0.35f, 1.2f), Actions.alpha(1f, 1.2f))));
            root.add(hint).padTop(90).row();

            root.getColor().a = 0f;                      // fade the whole menu in
            root.addAction(Actions.fadeIn(1.2f));
            stage.addActor(root);
        }

        private void refreshButtons() {
            for (int i = 0; i < buttons.length; i++) {
                boolean on = (i == selected);
                buttons[i].setText(on ? "> " + OPTIONS[i] + " <" : OPTIONS[i]);
                buttons[i].getLabel().setColor(on ? HIGHLIGHT : TEXT);
            }
        }



        @Override
        public void show() {
            Gdx.input.setInputProcessor(stage);
            bgMusic.play();
        }

        @Override
        public void hide() {
            {
                bgMusic.stop();
            }
        }

        @Override
        public void pause() {
            if (bgMusic.isPlaying()) {
                bgMusic.pause();
            }
        }

        @Override
        public void resume() {
            if (!bgMusic.isPlaying()) {
                bgMusic.play();
            }
        }

        @Override
        public void render(float delta) {
            handleKeys();

            if (pending >= 0) {
                int choice = pending;
                pending = -1;
                if (choice == START) {
                    game.setScreen(new IntroScreen(game));
                    dispose();                           // leaving for good: free resources
                } else if (choice == QUIT) {
                    Gdx.app.exit();
                }
                return;                                  // do not draw after disposing
            }

            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            drawBackground();
            stage.act(delta);
            stage.draw();
        }

        private void handleKeys() {
            int n = OPTIONS.length;
            if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
                selected = (selected - 1 + n) % n;
                refreshButtons();
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
                selected = (selected + 1) % n;
                refreshButtons();
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                pending = selected;
            }
        }

        private void drawBackground() {
            float w = stage.getViewport().getWorldWidth();
            float h = stage.getViewport().getWorldHeight();
            shapes.setProjectionMatrix(stage.getCamera().combined);
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.rect(0, 0, w, h, BG_BOTTOM, BG_BOTTOM, BG_TOP, BG_TOP);   // dark at the bottom
            shapes.end();
        }

        @Override
        public void resize(int width, int height) {
            stage.getViewport().update(width, height, true);
        }

        @Override
        public void dispose() {
            bgMusic.dispose();
            stage.dispose();
            shapes.dispose();
            titleFont.dispose();
            subtitleFont.dispose();
            buttonFont.dispose();
        }
    }


