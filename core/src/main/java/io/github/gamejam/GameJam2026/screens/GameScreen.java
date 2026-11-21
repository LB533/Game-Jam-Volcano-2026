package io.github.gamejam.GameJam2026.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.gamejam.GameJam2026.entity.EntityFactory;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyAssets;
import io.github.gamejam.GameJam2026.entity.enemies.EnemySeparation;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;
import io.github.gamejam.GameJam2026.entity.hero.Hero;
import io.github.gamejam.GameJam2026.entity.hero.HeroAnimations;
import io.github.gamejam.GameJam2026.input.GameInput;
import io.github.gamejam.GameJam2026.ui.DebugRenderer;
import io.github.gamejam.GameJam2026.ui.HealthBar;

/**
 * The in-game screen: feeds the input to the hero, then updates and draws the hero and the enemies.
 */
public class GameScreen extends ScreenAdapter {

    private static final float VIEW_WIDTH = 640f;
    private static final float VIEW_HEIGHT = 480f;
    private static final int TEST_LARVA_COUNT = 8;
    private static final float TEST_SPAWN_RADIUS = 250f;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new ExtendViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final GameInput input = new GameInput();
    private final HeroAnimations heroAnimations = new HeroAnimations();
    private final Hero hero = new Hero(heroAnimations, 304f, 224f);
    private final EnemyAssets enemyAssets = new EnemyAssets();
    private final Array<Enemy> enemies = new Array<>();
    private final DebugRenderer debugRenderer = new DebugRenderer();
    private final HealthBar healthBar = new HealthBar();
    private boolean isDebugVisible;

    public GameScreen() {
        enemyAssets.load();
        spawnTestLarvae();
    }

    /** Temporary: a ring of larvae around the hero, until the wave system exists. */
    private void spawnTestLarvae() {
        float centerX = hero.getPosition().x;
        float centerY = hero.getPosition().y;
        for (int i = 0; i < TEST_LARVA_COUNT; i++) {
            float angle = i * MathUtils.PI2 / TEST_LARVA_COUNT;
            float x = centerX + MathUtils.cos(angle) * TEST_SPAWN_RADIUS;
            float y = centerY + MathUtils.sin(angle) * TEST_SPAWN_RADIUS;
            Enemy larva = EntityFactory.createEnemy(EnemyType.SPRING_LARVA, enemyAssets, x, y);
            larva.setTarget(hero);
            enemies.add(larva);
        }
    }

    /** Damages every enemy touched by the hero's active strike; enemy invincibility stops multi-hits. */
    private void applyHeroStrike() {
        Rectangle strike = hero.getAttackHitbox();
        if (strike == null) {
            return;
        }
        for (Enemy enemy : enemies) {
            if (strike.overlaps(enemy.getHitbox())) {
                enemy.takeDamage(hero.getAttackDamage());
            }
        }
    }

    @Override
    public void render(float delta) {
        hero.handleInput(input.getMoveDirection(), input.isAttackPressed());
        hero.update(delta);
        applyHeroStrike();
        for (int i = enemies.size - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            enemy.update(delta);
            if (enemy.isDead()) {
                enemies.removeIndex(i);
            }
        }
        EnemySeparation.resolve(enemies);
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
        for (Enemy enemy : enemies) {
            enemy.render(batch);
        }
        hero.render(batch);
        batch.end();
        healthBar.render(camera.combined, viewport.getWorldHeight(),
                hero.getHealth(), hero.getMaxHealth());
        if (isDebugVisible) {
            debugRenderer.render(camera.combined, hero);
            for (Enemy enemy : enemies) {
                debugRenderer.render(camera.combined, enemy);
            }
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
        enemyAssets.dispose();
    }
}
