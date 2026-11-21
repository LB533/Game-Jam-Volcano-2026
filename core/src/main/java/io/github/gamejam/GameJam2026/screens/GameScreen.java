package io.github.gamejam.GameJam2026.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.gamejam.GameJam2026.Main;
import io.github.gamejam.Gamejam2026.entities.Player;
import io.github.game2d.dungeoncrawler.events.All_Battles;
import io.github.game2d.dungeoncrawler.events.All_Events;
import io.github.game2d.dungeoncrawler.events.BattleDefinition;
import io.github.game2d.dungeoncrawler.items.Item;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.badlogic.gdx.audio.Music;


public class GameScreen implements Screen {

    private String backgroundMusic;
    private Music bgMusic;
    private final String mapFile;
    private static final float VIEW_W = 640f;
    private static final float VIEW_H = 360f;
    private static final float SPEED = 120f;

    private final Main game;
    private final Player player;

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final TiledMapTileLayer walls;
    private final MapLayer events;
    private final MapObject spawnObject;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final ShapeRenderer shapeRenderer;
    private final String spawnName;
    private Texture TankTexture = new Texture(Gdx.files.internal("sprites/tank_still.png"));
    private Texture MageTexture = new Texture(Gdx.files.internal("sprites/mage_still.png"));
    private Texture AssassinTexture = new Texture(Gdx.files.internal("sprites/assassin_still.png"));
    private Texture ThiefTexture = new Texture(Gdx.files.internal("sprites/thief_still.png"));
    private Texture PriestTexture = new Texture(Gdx.files.internal("sprites/priest_still.png"));
    private final SpriteBatch batch;
    private final List<Texture> walkFrames = new ArrayList<Texture>();
    private float walkTime = 0f;

    private final float mapWidth;
    private final float mapHeight;
    private final float size;

    private float posX;
    private float posY;
    private RectangleMapObject lastEvent;
    private final Set<RectangleMapObject> triggeredEvents = new HashSet<>();

    public GameScreen(Main game, Player player, String mapFile, String spawnName, String backgroundMusic) {
        this.game = game;
        this.player = player;
        this.mapFile = mapFile;
        this.spawnName = spawnName;
        this.backgroundMusic = backgroundMusic;

        bgMusic = Gdx.audio.newMusic(Gdx.files.internal(backgroundMusic));

        bgMusic.setLooping(true); // Loops continuously while the screen runs
        bgMusic.setVolume(0.5f);


        map = new TmxMapLoader().load(mapFile);
        mapRenderer = new OrthogonalTiledMapRenderer(map);   // 1 world unit = 1 pixel

        walls = (TiledMapTileLayer) map.getLayers().get("walls");
        events = map.getLayers().get("events");
        spawnObject = events.getObjects().get(spawnName);

        int tilesX = map.getProperties().get("width", Integer.class);
        int tilesY = map.getProperties().get("height", Integer.class);
        int tileW = map.getProperties().get("tilewidth", Integer.class);
        int tileH = map.getProperties().get("tileheight", Integer.class);
        mapWidth = tilesX * tileW;
        mapHeight = tilesY * tileH;
        size = tileW * 0.7f;

        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_W, VIEW_H, camera);
        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();

        String cls = player.getPlayerClass().toLowerCase();
        for (int i = 0; Gdx.files.internal("sprites/" + cls + "_walks/walk_" + i + ".png").exists(); i++) {
            walkFrames.add(new Texture(Gdx.files.internal("sprites/" + cls + "_walks/walk_" + i + ".png")));
        }



        posX = spawnObject.getProperties().get("x", Float.class);
        posY = spawnObject.getProperties().get("y", Float.class);
    }


    private void update(float delta) {
        float dx = 0;
        float dy = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) dx += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) dx -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) dy += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) dy -= 1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            ;
            game.setScreen(new GameMenuScreen(game, this, player));
        }

        float oldX = posX;
        float oldY = posY;



        float newX = MathUtils.clamp(posX + dx * SPEED * delta, 0, mapWidth - size);
        if (!isBlocked(newX, posY)) posX = newX;

        float newY = MathUtils.clamp(posY + dy * SPEED * delta, 0, mapHeight - size);
        if (!isBlocked(posX, newY)) posY = newY;

        walkTime = (posX != oldX || posY != oldY) ? walkTime + delta : 0f;


        float camX = MathUtils.clamp(posX + size / 2, VIEW_W / 2, Math.max(VIEW_W / 2, mapWidth - VIEW_W / 2));
        float camY = MathUtils.clamp(posY + size / 2, VIEW_H / 2, Math.max(VIEW_H / 2, mapHeight - VIEW_H / 2));
        camera.position.set(camX, camY, 0);
        camera.update();
    }


    private boolean isBlocked(float x, float y) {
        if (walls == null) return false;
        return isWall(x, y)
            || isWall(x + size, y)
            || isWall(x, y + size)
            || isWall(x + size, y + size);
    }

    private boolean isWall(float worldX, float worldY) {
        int tx = (int) (worldX / walls.getTileWidth());
        int ty = (int) (worldY / walls.getTileHeight());
        return walls.getCell(tx, ty) != null;
    }


    private void checkEvents() {
        if (events == null) return;
        Rectangle hero = new Rectangle(posX, posY, size, size);
        RectangleMapObject touching = null;

        for (MapObject object : events.getObjects()) {
            if (object instanceof RectangleMapObject
                && ((RectangleMapObject) object).getRectangle().overlaps(hero)) {
                touching = (RectangleMapObject) object;
                break;
            }
        }

        final RectangleMapObject battleEvent = touching;
        final RectangleMapObject randomEvent = touching;
        final RectangleMapObject exitEvent = touching;

        if (touching != null && !triggeredEvents.contains(touching) && touching != lastEvent) {
            String type = touching.getProperties().get("type", "", String.class);
            Gdx.app.log("event", "entered event of type: " + type);
            if ("battle".equals(type)) {
                String battleId = touching.getProperties().get("battle", "", String.class);
                final BattleDefinition def = All_Battles.get(battleId);
                final Item reward = def.createItemReward();
                game.setScreen(new FightScreen(game, this, player, def.createEnemies(),
                    player.getSkills(), def.getGoldReward(), reward,
                    new Runnable() {
                        @Override
                        public void run() {
                            player.addGold(def.getGoldReward());
                            if (reward != null) player.getInventory().addItem(reward);
                            triggeredEvents.add(battleEvent);
                        }
                    }));
            }
            if ("random".equals(type)) {
                String eventId = touching.getProperties().get("random", "", String.class);
                triggeredEvents.add(touching);
                game.setScreen(new EventScreen(game, this, player, All_Events.get(eventId), new Runnable() {
                    @Override
                    public void run() {
                        triggeredEvents.add(randomEvent);
                    }
                }));
            }
            if ("exit".equals(type)) {
                String nextMap = touching.getProperties().get("map", "", String.class);

                String nextSpawn = touching.getProperties().get("spawn", "start", String.class);

                String nextMusic = touching.getProperties().get("music", "", String.class);

                if (nextMap.isEmpty()) {
                    Gdx.app.error("event", "Exit has no 'map' property");
                    return;
                }

                if (!nextMusic.isEmpty() && !nextMusic.equals(this.backgroundMusic)) {

                    // 3. On coupe et on libère proprement l'ancienne musique
                    if (this.bgMusic != null) {
                        this.bgMusic.stop();
                        this.bgMusic.dispose();
                    }

                    // 4. On met à jour le chemin et on charge la nouvelle piste
                    this.backgroundMusic = nextMusic;
                    this.bgMusic = Gdx.audio.newMusic(Gdx.files.internal(nextMusic));

                    // 5. On configure et on lance la lecture
                    this.bgMusic.setLooping(true);
                    this.bgMusic.play();
                }

                game.setScreen(
                    new GameScreen(game, player, nextMap, nextSpawn, backgroundMusic)
                );

                player.gainMagick(100);

                dispose();
                return;
            }

            if ("victory".equals(type)) {
                game.setScreen(new VictoryScreen(game, player));
            }

        }

        lastEvent = touching;
    }


    @Override
    public void render(float delta) {
        update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        mapRenderer.setView(camera);
        mapRenderer.render();

        String playerClass = player.getPlayerClass();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();


        if (walkTime > 0 && !walkFrames.isEmpty()) {
            batch.draw(walkFrames.get((int) (walkTime / 0.12f) % walkFrames.size()), posX, posY, 32, 40);
        } else if ("Tank".equals(playerClass)) {
            batch.draw(TankTexture, posX, posY, 32, 40);
        } else if ("Assassin".equals(playerClass)) {
            batch.draw(AssassinTexture, posX, posY, 32, 40);
        } else if ("Mage".equals(playerClass)) {
            batch.draw(MageTexture, posX, posY, 32, 40);
        } else if ("Thief".equals(playerClass)) {
            batch.draw(ThiefTexture, posX, posY, 32, 40);
        } else if ("Priest".equals(playerClass)) {
            batch.draw(PriestTexture, posX, posY, 32, 40);
        } else {
            batch.end();

            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(1, 1, 1, 1);
            shapeRenderer.rect(posX, posY, size, size);
            shapeRenderer.end();

            return;
        }
        batch.end();
        checkEvents();
    }



    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void show() {
        //batch = new SpriteBatch();
        Gdx.input.setInputProcessor(null);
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
    public void dispose() {
        bgMusic.dispose();
        TankTexture.dispose();
        MageTexture.dispose();
        AssassinTexture.dispose();
        ThiefTexture.dispose();
        PriestTexture.dispose();
        shapeRenderer.dispose();
        mapRenderer.dispose();
        batch.dispose();
        map.dispose();
    }
}

