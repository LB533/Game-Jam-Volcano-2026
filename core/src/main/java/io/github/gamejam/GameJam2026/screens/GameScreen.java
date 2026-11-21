package io.github.gamejam.GameJam2026.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.gamejam.GameJam2026.Main;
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
import io.github.gamejam.GameJam2026.aging.RunState;
import io.github.gamejam.GameJam2026.entity.hero.HeroAnimations;
import io.github.gamejam.GameJam2026.input.GameInput;
import io.github.gamejam.GameJam2026.ui.BossHealthBar;
import io.github.gamejam.GameJam2026.ui.DebugRenderer;
import io.github.gamejam.GameJam2026.ui.HealthBar;
import io.github.gamejam.GameJam2026.world.SeasonWave;

/**
 * The in-game screen: feeds the input to the hero, then updates and draws the hero,
 * the enemies and their projectiles. Leads to the game over screen when the hero dies
 * and to the next map once the boss is dead and the hero reaches the exit.
 */
public class GameScreen extends ScreenAdapter implements ProjectileSpawner, EnemySpawner {

    private static final float VIEW_WIDTH = 640f;
    private static final float VIEW_HEIGHT = 480f;
    /** Enemy spawn points closer than this to the hero's start are skipped (no ambush on arrival). */
    private static final float MIN_SPAWN_DISTANCE = 250f;
    /** Pause between the last regular enemy's death and the boss's arrival. */
    private static final float BOSS_ARRIVAL_DELAY = 1f;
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
    /** Fallbacks used if the map has no "spawns" layer. */
    private static final float DEFAULT_HERO_X = 304f;
    private static final float DEFAULT_HERO_Y = 224f;
    private static final float DEFAULT_BOSS_OFFSET_X = 260f;
    /** Height of the hero's collision box: only the feet, so it can walk behind trees and bushes. */
    private static final float FOOT_HEIGHT = 16f;
    /** Seconds the death animation plays before the game over screen appears. */
    private static final float DEATH_DELAY = 1.5f;

    private final float mapWidth;
    private final float mapHeight;
    /** 0 = spring ... 3 = winter, from the map file name. */
    private final int season;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new ExtendViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final GameInput input = new GameInput();
    private final Main game;
    private final TiledMap map;
    private final String mapFile;
    private final RunState runState;
    private final OrthogonalTiledMapRenderer mapRenderer;
    /** Solid rectangles read from the "collisions" object layer of the map. */
    private final Array<Rectangle> solids = new Array<>();
    /** Exit gates read from the "portes" object layer (type "exit"). */
    private final Array<RectangleMapObject> exits = new Array<>();
    private final Rectangle footBox = new Rectangle();
    private final HeroAnimations heroAnimations;
    private final Hero hero;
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
    private float deathTimer;
    /** The season boss only comes once the wave is cleared; the exit opens once it is dead. */
    private boolean isBossSpawned;
    private float bossArrivalTimer;

    public GameScreen(Main game, String mapFile, RunState runState) {
        this.game = game;
        this.mapFile = mapFile;
        this.runState = runState;
        map = new TmxMapLoader().load(mapFile);
        MapProperties props = map.getProperties();
        mapWidth = props.get("width", Integer.class) * props.get("tilewidth", Integer.class);
        mapHeight = props.get("height", Integer.class) * props.get("tileheight", Integer.class);
        mapRenderer = new OrthogonalTiledMapRenderer(map);
        heroAnimations = new HeroAnimations(HeroAnimations.atlasForMap(mapFile));
        hero = new Hero(heroAnimations, DEFAULT_HERO_X, DEFAULT_HERO_Y);
        hero.applyStats(runState.getStats());

        loadSolids();
        loadExits();

        // The hero starts at the map's player_spawn (libGDX already flips Tiled's y axis).
        Vector2 heroSpawn = readSpawn("player_spawn", DEFAULT_HERO_X, DEFAULT_HERO_Y);
        hero.setPosition(heroSpawn.x, heroSpawn.y);

        enemyAssets.load();
        for (EnemyAssets assets : bossAssets) {
            assets.load();
        }
        season = seasonForMap(mapFile);
        spawnWave();
    }

    /** The season of a map, from its file name (map_printemps, map_ete, map_automne, map_hiver). */
    private static int seasonForMap(String mapFile) {
        if (mapFile.endsWith("map_ete.tmx")) {
            return SUMMER;
        }
        if (mapFile.endsWith("map_automne.tmx")) {
            return AUTUMN;
        }
        if (mapFile.endsWith("map_hiver.tmx")) {
            return WINTER;
        }
        if (!mapFile.endsWith("map_printemps.tmx")) {
            Gdx.app.error("GameScreen",
                    "Unknown season for map " + mapFile + ", using the spring boss");
        }
        return SPRING;
    }

    /** Reads the rectangles of the "collisions" object layer; marshes stay walkable. */
    private void loadSolids() {
        MapLayer collisionLayer = map.getLayers().get("collisions");
        if (collisionLayer == null) {
            return;
        }
        for (MapObject object : collisionLayer.getObjects()) {
            String type = object.getProperties().get("type", "", String.class);
            if (object instanceof RectangleMapObject && !"marsh".equals(type)) {
                solids.add(((RectangleMapObject) object).getRectangle());
            }
        }
    }

    /** Gates of the "portes" layer whose type is "exit". */
    private void loadExits() {
        MapLayer gates = map.getLayers().get("gates");
        if (gates == null) {
            return;
        }
        for (MapObject object : gates.getObjects()) {
            String type = object.getProperties().get("type", "", String.class);
            if (object instanceof RectangleMapObject && "exit".equals(type)) {
                exits.add((RectangleMapObject) object);
            }
        }
    }

    /** Position of a named point in the "spawns" layer, or the fallback if it is missing. */
    private Vector2 readSpawn(String name, float fallbackX, float fallbackY) {
        MapLayer spawns = map.getLayers().get("spawns");
        if (spawns != null) {
            MapObject object = spawns.getObjects().get(name);
            if (object != null) {
                Float x = object.getProperties().get("x", Float.class);
                Float y = object.getProperties().get("y", Float.class);
                if (x != null && y != null) {
                    return new Vector2(x, y);
                }
            }
        }
        return new Vector2(fallbackX, fallbackY);
    }

    /** A season boss appears at the map's boss_spawn; the health bar shows the latest one. */
    private void spawnBoss(int season) {
        Vector2 spawn = readSpawn("boss_spawn",
            hero.getPosition().x + DEFAULT_BOSS_OFFSET_X, hero.getPosition().y);
        boss = EntityFactory.createBoss(season, bossAssets[season], this, this, spawn.x, spawn.y);
        boss.setTarget(hero);
        enemies.add(boss);
    }

    /** Places the season's fixed group of enemies on the map's enemy_spawn points, shuffled. */
    private void spawnWave() {
        Array<Vector2> points = readEnemySpawnPoints();
        points.shuffle();
        EnemyType[] wave = SeasonWave.composition(season);
        if (points.size < wave.length) {
            Gdx.app.error("GameScreen", mapFile + " has " + points.size + " usable enemy_spawn points for "
                    + wave.length + " enemies; some enemies are left out");
        }
        for (int i = 0; i < wave.length && i < points.size; i++) {
            addEnemy(wave[i], points.get(i).x, points.get(i).y);
        }
    }

    /** All "enemy_spawn" points of the "spawns" layer, except those too close to the hero's start. */
    private Array<Vector2> readEnemySpawnPoints() {
        Array<Vector2> points = new Array<>();
        MapLayer spawns = map.getLayers().get("spawns");
        if (spawns == null) {
            return points;
        }
        Vector2 heroStart = hero.getPosition();
        for (MapObject object : spawns.getObjects()) {
            Float x = object.getProperties().get("x", Float.class);
            Float y = object.getProperties().get("y", Float.class);
            if ("enemy_spawn".equals(object.getName()) && x != null && y != null
                    && heroStart.dst(x, y) >= MIN_SPAWN_DISTANCE) {
                points.add(new Vector2(x, y));
            }
        }
        return points;
    }

    /** Once every regular enemy is dead, the season boss arrives after a short pause. */
    private void updateBossArrival(float delta) {
        if (isBossSpawned || enemies.size > 0) {
            return;
        }
        bossArrivalTimer += delta;
        if (bossArrivalTimer >= BOSS_ARRIVAL_DELAY) {
            spawnBoss(season);
            isBossSpawned = true;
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

    /** Collision box of the hero: the bottom of its body only. */
    private Rectangle heroFeet() {
        Rectangle body = hero.getHitbox();
        return footBox.set(body.x, body.y, body.width, FOOT_HEIGHT);
    }

    /** True if the box overlaps any solid rectangle of the map. */
    private boolean isBlocked(Rectangle box) {
        for (Rectangle solid : solids) {
            if (solid.overlaps(box)) {
                return true;
            }
        }
        return false;
    }

    /** Moves the hero, then undoes any axis of the move that ends inside a solid (so it slides along walls). */
    private void updateHero(float delta) {
        float oldX = hero.getPosition().x;
        float oldY = hero.getPosition().y;

        hero.handleInput(input.getMoveDirection(), input.isAttackPressed());
        hero.update(delta);

        float newX = hero.getPosition().x;
        float newY = hero.getPosition().y;

        hero.setPosition(newX, oldY);                // try the X move alone
        if (isBlocked(heroFeet())) {
            newX = oldX;
        }
        hero.setPosition(newX, newY);                // then the Y move
        if (isBlocked(heroFeet())) {
            newY = oldY;
        }
        hero.setPosition(newX, newY);
    }

    /** Goes to the next map when the hero touches an exit and the boss is dead. Returns true if it left. */
    private boolean checkExit() {
        if (!isBossSpawned || (boss != null && !boss.isDead())) {
            return false;                            // locked until the season boss has come and died
        }
        for (RectangleMapObject gate : exits) {
            if (gate.getRectangle().overlaps(hero.getHitbox())) {
                String nextMap = gate.getProperties().get("map", "", String.class);
                if (nextMap.isEmpty()) {
                    Gdx.app.error("exit", "Exit has no 'map' property");
                    return false;
                }
                game.setScreen(new ModifierChoiceScreen(game, runState, nextMap));
                dispose();
                return true;
            }
        }
        return false;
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
        updateHero(delta);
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
        updateBossArrival(delta);

        // Game over: let the death animation play, then switch screens.
        if (hero.isDead()) {
            deathTimer += delta;
            if (deathTimer >= DEATH_DELAY) {
                game.setScreen(new GameOverScreen(game));
                dispose();
                return;
            }
        }
        // Next map: only once the boss is dead and the hero touches the exit.
        if (checkExit()) {
            return;
        }

        if (input.isMenuButtonPressed()) {
            game.setScreen(new GameMenuScreen(game, this, hero));
            return;
        }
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

        // Never show more than the map: zoom in if the view is bigger than the map.
        camera.zoom = Math.min(1f, Math.min(mapWidth / camera.viewportWidth,
            mapHeight / camera.viewportHeight));
        float halfW = camera.viewportWidth * camera.zoom / 2f;
        float halfH = camera.viewportHeight * camera.zoom / 2f;

        // Follow the hero, but stop at the map's edges.
        camera.position.set(
            MathUtils.clamp(heroCenter.x, halfW, mapWidth - halfW),
            MathUtils.clamp(heroCenter.y, halfH, mapHeight - halfH),
            0f);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        viewport.apply();

        mapRenderer.setView(camera);   // uses the camera that follows the hero
        mapRenderer.render();          // draws all visible tile layers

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
        mapRenderer.dispose();
        map.dispose();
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
