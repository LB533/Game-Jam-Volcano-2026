package io.github.gamejam.GameJam2026.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.gamejam.GameJam2026.entity.hero.Hero;
import io.github.gamejam.GameJam2026.entity.hero.HeroAnimations;
import io.github.gamejam.GameJam2026.input.GameInput;
import io.github.gamejam.GameJam2026.ui.DebugRenderer;
import io.github.gamejam.GameJam2026.ui.HealthBar;

/**
 * The in-game screen: feeds the input to the hero, then updates and draws it.
 */
public class GameScreen extends ScreenAdapter {

    private static final float VIEW_WIDTH = 640f;
    private static final float VIEW_HEIGHT = 480f;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new ExtendViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final GameInput input = new GameInput();
    private final HeroAnimations heroAnimations = new HeroAnimations();
    private final Hero hero = new Hero(heroAnimations, 304f, 224f);
    private final DebugRenderer debugRenderer = new DebugRenderer();
    private final HealthBar healthBar = new HealthBar();
    private boolean isDebugVisible;

    @Override
    public void render(float delta) {
        hero.handleInput(input.getMoveDirection(), input.isAttackPressed());
        hero.update(delta);
        if (input.isDebugTogglePressed()) {
            isDebugVisible = !isDebugVisible;
        }
        if (isDebugVisible && input.isDebugHurtPressed()) {
            hero.takeDamage(10);
        }

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        hero.render(batch);
        batch.end();
        healthBar.render(camera.combined, viewport.getWorldHeight(),
                hero.getHealth(), hero.getMaxHealth());
        if (isDebugVisible) {
            debugRenderer.render(camera.combined, hero);
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
        debugRenderer.dispose();
        healthBar.dispose();
        heroAnimations.dispose();
    }
}
