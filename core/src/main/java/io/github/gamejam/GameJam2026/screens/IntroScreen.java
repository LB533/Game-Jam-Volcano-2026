package io.github.gamejam.GameJam2026.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.gamejam.GameJam2026.Main;
import io.github.gamejam.GameJam2026.aging.RunState;

public class IntroScreen implements Screen {

        private static final float VIEW_W = 960f;
        private static final float VIEW_H = 540f;

        private static final float TEXT_X = 100f;
        private static final float TEXT_W = 760f;

        private final Main game;

        private final OrthographicCamera camera = new OrthographicCamera();
        private final FitViewport viewport =
            new FitViewport(VIEW_W, VIEW_H, camera);

        private final ShapeRenderer shapes = new ShapeRenderer();
        private final SpriteBatch batch = new SpriteBatch();
        private final BitmapFont font = new BitmapFont();
        private final GlyphLayout layout = new GlyphLayout();

        private boolean started = false;

        public IntroScreen(Main game) {
            this.game = game;
        }

        @Override
        public void render(float delta) {


            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {

                if (!started) {
                    started = true;
                    game.setScreen(new GameScreen(game, "maps/map_printemps.tmx", new RunState()));
                    return;
                }
            }


            Gdx.gl.glClearColor(0.03f, 0.03f, 0.06f, 1f);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);


            viewport.apply();

            shapes.setProjectionMatrix(camera.combined);
            batch.setProjectionMatrix(camera.combined);


            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(
                GL20.GL_SRC_ALPHA,
                GL20.GL_ONE_MINUS_SRC_ALPHA
            );


            drawPanel();


            batch.begin();

            float y = VIEW_H - 130f;


            font.getData().setScale(2.5f);
            font.setColor(Color.YELLOW);

            layout.setText(font, "GERIA-THON");

            font.draw(
                batch,
                layout,
                (VIEW_W - layout.width) / 2f,
                y
            );

            y -= 100f;

            // Lore
            font.getData().setScale(1.3f);
            font.setColor(Color.LIGHT_GRAY);

            String lore =
                " The wiser mind mourns less for what age takes away than what it leaves behind. " +
                    " - John Barrymore ";

            layout.setText(
                font,
                lore,
                Color.LIGHT_GRAY,
                TEXT_W,
                Align.center,
                true
            );

            font.draw(
                batch,
                layout,
                TEXT_X,
                y
            );


            font.getData().setScale(1.1f);
            font.setColor(Color.WHITE);

            font.draw(
                batch,
                "PRESS ENTER TO CONTINUE",
                0,
                110,
                VIEW_W,
                Align.center,
                false
            );

            batch.end();
        }

        private void drawPanel() {

            shapes.begin(ShapeRenderer.ShapeType.Filled);


            shapes.setColor(0.85f, 0.85f, 0.95f, 1f);
            shapes.rect(57, 57, 846, 426);


            shapes.setColor(0.08f, 0.10f, 0.28f, 0.95f);
            shapes.rect(60, 60, 840, 420);

            shapes.end();
        }

        @Override
        public void show() {
            Gdx.input.setInputProcessor(null);
        }

        @Override
        public void resize(int width, int height) {
            viewport.update(width, height, true);
        }

        @Override
        public void pause() {
        }

        @Override
        public void resume() {
        }

        @Override
        public void hide() {
        }

        @Override
        public void dispose() {
            shapes.dispose();
            batch.dispose();
            font.dispose();
        }
}
