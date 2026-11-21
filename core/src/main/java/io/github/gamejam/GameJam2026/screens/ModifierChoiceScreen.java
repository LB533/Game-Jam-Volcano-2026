package io.github.gamejam.GameJam2026.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.gamejam.GameJam2026.Main;
import io.github.gamejam.GameJam2026.aging.Modifier;
import io.github.gamejam.GameJam2026.aging.ModifierDeck;
import io.github.gamejam.GameJam2026.aging.RunState;
import java.util.List;
import java.util.Random;

/**
 * Shown between two maps: the player picks one of three bonus + malus cards, then the next
 * map starts.
 */
public class ModifierChoiceScreen extends ScreenAdapter {

    private static final float VIEW_W = 960f;
    private static final float VIEW_H = 540f;
    private static final int CARD_COUNT = 3;
    private static final float CARD_W = 250f;
    private static final float CARD_H = 280f;
    private static final float CARD_GAP = 40f;
    private static final float CARD_BOTTOM = 130f;
    // Ignores keys for a moment: the player may still be pressing the attack key (Space).
    private static final float INPUT_DELAY = 0.6f;

    private final Main game;
    private final RunState runState;
    private final String nextMap;
    private final List<Modifier> cards;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(VIEW_W, VIEW_H, camera);
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private int selected = 1;
    private float elapsed;

    public ModifierChoiceScreen(Main game, RunState runState, String nextMap) {
        this.game = game;
        this.runState = runState;
        this.nextMap = nextMap;
        this.cards = ModifierDeck.draw(CARD_COUNT, runState.getChosen(), new Random());
        selected = cards.size() / 2;
    }

    @Override
    public void render(float delta) {
        elapsed += delta;
        if (elapsed >= INPUT_DELAY && handleInput()) {
            return;
        }

        Gdx.gl.glClearColor(0.03f, 0.03f, 0.06f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        shapes.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);
        drawCardBackgrounds();
        drawTexts();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
    }

    /** Moves the selection or confirms; returns true if the screen changed. */
    private boolean handleInput() {
        // Q is the physical A key on AZERTY (GLFW reads QWERTY positions).
        if (Gdx.input.isKeyJustPressed(Keys.LEFT) || Gdx.input.isKeyJustPressed(Keys.A)) {
            selected = Math.max(0, selected - 1);
        }
        if (Gdx.input.isKeyJustPressed(Keys.RIGHT) || Gdx.input.isKeyJustPressed(Keys.D)) {
            selected = Math.min(cards.size() - 1, selected + 1);
        }
        for (int i = 0; i < cards.size(); i++) {
            if (Gdx.input.isKeyJustPressed(Keys.NUM_1 + i)) {
                selected = i;
                return confirm();
            }
        }
        if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE)) {
            return confirm();
        }
        return false;
    }

    private boolean confirm() {
        if (cards.isEmpty()) {
            Gdx.app.error("ModifierChoice", "No card left to offer, starting the next map.");
        } else {
            runState.choose(cards.get(selected));
        }
        game.setScreen(new GameScreen(game, nextMap, runState));
        dispose();
        return true;
    }

    private float cardX(int index) {
        float totalWidth = cards.size() * CARD_W + (cards.size() - 1) * CARD_GAP;
        return (VIEW_W - totalWidth) / 2f + index * (CARD_W + CARD_GAP);
    }

    private void drawCardBackgrounds() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < cards.size(); i++) {
            boolean isSelected = i == selected;
            shapes.setColor(isSelected ? Color.GOLD : Color.GRAY);
            shapes.rect(cardX(i) - 4f, CARD_BOTTOM - 4f, CARD_W + 8f, CARD_H + 8f);
            shapes.setColor(0.1f, 0.1f, 0.16f, 1f);
            shapes.rect(cardX(i), CARD_BOTTOM, CARD_W, CARD_H);
        }
        shapes.end();
    }

    private void drawTexts() {
        batch.begin();
        font.getData().setScale(2f);
        font.setColor(Color.YELLOW);
        font.draw(batch, "A NEW GENERATION", 0, VIEW_H - 50f, VIEW_W, Align.center, false);
        for (int i = 0; i < cards.size(); i++) {
            drawCardText(cards.get(i), i);
        }
        font.getData().setScale(1.1f);
        font.setColor(Color.WHITE);
        font.draw(batch, "LEFT / RIGHT or 1-3 to choose, ENTER to confirm",
                0, 90f, VIEW_W, Align.center, false);
        batch.end();
    }

    private void drawCardText(Modifier card, int index) {
        float x = cardX(index) + 12f;
        float width = CARD_W - 24f;
        float top = CARD_BOTTOM + CARD_H - 24f;
        font.getData().setScale(1.4f);
        font.setColor(Color.WHITE);
        font.draw(batch, card.getName(), x, top, width, Align.center, true);
        font.getData().setScale(1.2f);
        font.setColor(Color.LIME);
        font.draw(batch, "+ " + card.getBonus().getLabel(),
                x, top - 90f, width, Align.center, true);
        font.setColor(Color.SCARLET);
        font.draw(batch, "- " + card.getMalus().getLabel(),
                x, top - 160f, width, Align.center, true);
    }
}
