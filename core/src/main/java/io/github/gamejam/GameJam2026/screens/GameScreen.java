package io.github.gamejam.GameJam2026.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.gamejam.GameJam2026.combat.EnemySpawner;
import io.github.gamejam.GameJam2026.combat.Projectile;
import io.github.gamejam.GameJam2026.combat.ProjectileSpawner;
import io.github.gamejam.GameJam2026.entity.EntityFactory;
import io.github.gamejam.GameJam2026.entity.enemies.Enemy;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyAssets;
import io.github.gamejam.GameJam2026.entity.enemies.EnemySeparation;
import io.github.gamejam.GameJam2026.entity.enemies.EnemyType;
import io.github.gamejam.GameJam2026.entity.enemies.bosses.Boss;
import io.github.gamejam.GameJam2026.entity.hero.Hero;
import io.github.gamejam.GameJam2026.entity.hero.HeroAnimations;
import io.github.gamejam.GameJam2026.input.GameInput;
import io.github.gamejam.GameJam2026.ui.BossHealthBar;
import io.github.gamejam.GameJam2026.ui.DebugRenderer;
import io.github.gamejam.GameJam2026.ui.HealthBar;

/**
 * The in-game screen: feeds the input to the hero, then updates and draws the hero,
 * the enemies and their projectiles.
 */
public class GameScreen extends ScreenAdapter implements ProjectileSpawner, EnemySpawner {

    private static final float VIEW_WIDTH = 640f;
    private static final float VIEW_HEIGHT = 480f;
    private static final int TEST_LARVA_COUNT = 8;
    private static final float TEST_SPAWN_RADIUS = 250f;
    /** Temporary spore flower spots (bottom-left corners), around the hero's start. */
    private static final float[][] TEST_FLOWER_SPOTS = {{90f, 330f}, {500f, 330f}, {300f, 40f}};
    private static final float TEST_BOSS_OFFSET_X = 260f;
    /** What the debug keys 1 to 9 spawn (debug mode only); the hornet queen is a boss (key 5). */
    private static final EnemyType[] DEBUG_SPAWN_TYPES = {
        EnemyType.SPRING_LARVA, EnemyType.SPRING_SPORE_FLOWER,
        EnemyType.SUMMER_FLY, EnemyType.SUMMER_SUNFLOWER,
        EnemyType.SUMMER_HORNET_QUEEN,
        EnemyType.AUTUMN_MOLDY_FLY, EnemyType.AUTUMN_MUSHROOM,
        EnemyType.WINTER_FROZEN_CARCASS, EnemyType.WINTER_FROZEN_FLOWER
    };
    private static final float DEBUG_SPAWN_DISTANCE = 200f;
    private static final int SPRING = 0;
    private static final int SUMMER = 1;
    private static final int AUTUMN = 2;
    private static final int WINTER = 3;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new ExtendViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final GameInput input = new GameInput();
    private final HeroAnimations heroAnimations = new HeroAnimations();
    private final Hero hero = new Hero(heroAnimations, 304f, 224f);
    private final EnemyAssets enemyAssets = new EnemyAssets();
    /** One boss atlas per season: index 0 = spring ... 3 = winter. */
    private final EnemyAssets[] bossAssets = {
        new EnemyAssets(EnemyAssets.BOSS_SPRING_ATLAS_PATH),
        new EnemyAssets(EnemyAssets.BOSS_SUMMER_ATLAS_PATH),
        new EnemyAssets(EnemyAssets.BOSS_AUTUMN_ATLAS_PATH),
        new EnemyAssets(EnemyAssets.BOSS_WINTER_ATLAS_PATH)
    };
    private final Array<Enemy> enemies = new Array<>();
    private Enemy boss;
    private final Array<Projectile> projectiles = new Array<>();
    private final DebugRenderer debugRenderer = new DebugRenderer();
    private final HealthBar healthBar = new HealthBar();
    private final BossHealthBar bossHealthBar = new BossHealthBar();
    private final Matrix4 hudProjection = new Matrix4();
    private final Vector2 heroCenter = new Vector2();
    private boolean isDebugVisible;

    public GameScreen() {
        enemyAssets.load();
        for (EnemyAssets assets : bossAssets) {
            assets.load();
        }
        // Regular enemies are off while the boss is being tuned; call spawnTestEnemies() to bring them back.
        spawnBoss(SPRING);
    }

    /** Temporary: a season boss appears to the right of the hero; the health bar shows the latest one. */
    private void spawnBoss(int season) {
        boss = EntityFactory.createBoss(season, bossAssets[season], this, this,
                hero.getPosition().x + TEST_BOSS_OFFSET_X, hero.getPosition().y);
        boss.setTarget(hero);
        enemies.add(boss);
    }

    /** Temporary: a ring of larvae and a few spore flowers, until the wave system exists. */
    private void spawnTestEnemies() {
        float centerX = hero.getPosition().x;
        float centerY = hero.getPosition().y;
        for (int i = 0; i < TEST_LARVA_COUNT; i++) {
            float angle = i * MathUtils.PI2 / TEST_LARVA_COUNT;
            float x = centerX + MathUtils.cos(angle) * TEST_SPAWN_RADIUS;
            float y = centerY + MathUtils.sin(angle) * TEST_SPAWN_RADIUS;
            addEnemy(EnemyType.SPRING_LARVA, x, y);
        }
        for (float[] spot : TEST_FLOWER_SPOTS) {
            addEnemy(EnemyType.SPRING_SPORE_FLOWER, spot[0], spot[1]);
        }
    }

    /** Debug (F1 then 1-9): drops one enemy at a random spot around the hero. */
    private void spawnDebugEnemy(EnemyType type) {
        float angle = MathUtils.random(MathUtils.PI2);
        addEnemy(type, hero.getPosition().x + MathUtils.cos(angle) * DEBUG_SPAWN_DISTANCE,
                hero.getPosition().y + MathUtils.sin(angle) * DEBUG_SPAWN_DISTANCE);
    }

    private void addEnemy(EnemyType type, float x, float y) {
        Enemy enemy = EntityFactory.createEnemy(type, enemyAssets, this, this, x, y);
        enemy.setTarget(hero);
        enemies.add(enemy);
    }

    /** Called by bosses that give birth to enemies (see HornetBoss). */
    @Override
    public void spawnEnemy(EnemyType type, float x, float y) {
        addEnemy(type, x, y);
    }

    /** Called by shooting enemies (see ShootBehavior). */
    @Override
    public void spawn(Projectile projectile) {
        projectiles.add(projectile);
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

    /** Moves the shots, hurts the hero on contact, and drops shots that hit or expired. */
    private void updateProjectiles(float delta) {
        for (int i = projectiles.size - 1; i >= 0; i--) {
            Projectile projectile = projectiles.get(i);
            projectile.update(delta);
            if (projectile.isAlive() && !hero.isDead() && projectile.getHitbox().overlaps(hero.getHitbox())) {
                hero.takeDamage(projectile.getDamage());
                projectile.hit();
            }
            if (!projectile.isAlive()) {
                projectiles.removeIndex(i);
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
                enemy.onDeath();   // may add enemies at the end of the list: safe, we go backwards
                enemies.removeIndex(i);
            }
        }
        EnemySeparation.resolve(enemies);
        updateProjectiles(delta);
        if (input.isDebugTogglePressed()) {
            isDebugVisible = !isDebugVisible;
        }
        if (isDebugVisible && input.isDebugHurtPressed()) {
            hero.takeDamage(10);
        }
        if (isDebugVisible && input.isDebugAutumnBossPressed()) {
            spawnBoss(AUTUMN);
        }
        if (isDebugVisible && input.isDebugWinterBossPressed()) {
            spawnBoss(WINTER);
        }
        int spawnSlot = input.getDebugSpawnSlot();
        if (isDebugVisible && spawnSlot > 0) {
            EnemyType type = DEBUG_SPAWN_TYPES[spawnSlot - 1];
            if (type == EnemyType.SUMMER_HORNET_QUEEN) {
                spawnBoss(SUMMER);
            } else {
                spawnDebugEnemy(type);
            }
        }

        // The camera follows the hero's body; set before apply() so the matrix is rebuilt.
        hero.getHitbox().getCenter(heroCenter);
        camera.position.set(heroCenter.x, heroCenter.y, 0f);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        viewport.apply();
        if (isDebugVisible) {
            debugRenderer.renderGrid(camera);
        }
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Enemy enemy : enemies) {
            enemy.render(batch);
        }
        hero.render(batch);
        for (Projectile projectile : projectiles) {
            projectile.render(batch);
        }
        batch.end();
        // The HUD uses its own fixed projection so it does not move with the camera.
        hudProjection.setToOrtho2D(0f, 0f, viewport.getWorldWidth(), viewport.getWorldHeight());
        healthBar.render(hudProjection, viewport.getWorldHeight(),
                hero.getHealth(), hero.getMaxHealth());
        if (boss != null && !boss.isDead()) {
            bossHealthBar.render(hudProjection, batch, viewport.getWorldWidth(),
                    ((Boss) boss).getDisplayName(), boss.getHealth(), boss.getMaxHealth());
        }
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
        for (EnemyAssets assets : bossAssets) {
            assets.dispose();
        }
        bossHealthBar.dispose();
    }
}
