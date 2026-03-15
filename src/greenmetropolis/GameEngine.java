package greenmetropolis;

import greenmetropolis.entity.*;
import greenmetropolis.map.CityMap;
import greenmetropolis.map.Tile;
import greenmetropolis.ui.GameHUD;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * GameEngine – Core game logic hub.
 *
 * Responsibilities:
 *   - Player movement & action handling
 *   - Entity lifecycle (spawning, updating, removing)
 *   - Pollution computation
 *   - Game state transitions (PLAYING → GAME_OVER / WIN)
 *   - Rendering delegation (map → entities → player → HUD → overlays)
 */
public class GameEngine {

    // ---- Tuning constants ----
    private static final double MOVE_COOLDOWN    = 0.18;  // seconds between tile steps
    private static final double SPAWN_INTERVAL   = 5.0;   // seconds between new events
    private static final double POLLUTION_TICK   = 0.6;   // seconds between pollution updates
    private static final double FIRE_SPREAD_TIME = 9.0;   // seconds between fire spreading
    private static final int    MAX_ENTITIES     = 14;    // cap on simultaneous problems
    private static final int    WIN_SCORE        = 500;   // score required to win

    // ---- State ----
    private GameState state = GameState.PLAYING;
    private double pollutionLevel = 0.0;   // 0–100
    private int    greenAreas     = 0;
    private int    cityHealth     = 100;
    private int    score          = 0;

    // ---- Timers ----
    private double moveCooldownTimer = 0;
    private double spawnTimer        = 0;
    private double pollutionTimer    = 0;
    private double fireSpreadTimer   = 0;

    // ---- Components ----
    private final InputHandler input;
    private final CityMap      cityMap;
    private final Player       player;
    private final List<Entity> entities = new ArrayList<>();
    private final GameHUD      hud      = new GameHUD();
    private final Random       rng      = new Random();

    // ---- Feedback ----
    private String feedbackMsg   = "";
    private double feedbackTimer = 0;
    private float  screenShake   = 0;

    public GameEngine(InputHandler input) {
        this.input   = input;
        this.cityMap = new CityMap(Main.COLS, Main.ROWS);
        this.player  = new Player(5, 0); // start on a road tile (col 5, row 0)
        spawnEntity(); spawnEntity(); spawnEntity(); // pre-spawn a few events
    }

    // ================================================================
    //  UPDATE LOOP
    // ================================================================

    public void update(double dt) {
        if (state != GameState.PLAYING) {
            if (input.wasJustPressed(java.awt.event.KeyEvent.VK_R)) restart();
            return;
        }

        // Tick all timers
        moveCooldownTimer -= dt;
        spawnTimer        += dt;
        pollutionTimer    += dt;
        fireSpreadTimer   += dt;
        if (feedbackTimer > 0) feedbackTimer -= dt;
        if (screenShake  > 0) screenShake   -= (float)(dt * 4);

        handleMovement();
        handleAction();
        updateEntities(dt);

        // Spawn new problems periodically
        if (spawnTimer >= SPAWN_INTERVAL) {
            spawnTimer = 0;
            if (entities.size() < MAX_ENTITIES) spawnEntity();
        }

        // Fire spreading
        if (fireSpreadTimer >= FIRE_SPREAD_TIME) {
            fireSpreadTimer = 0;
            trySpreadFire();
        }

        // Pollution recalculation
        if (pollutionTimer >= POLLUTION_TICK) {
            pollutionTimer = 0;
            recalculatePollution();
        }

        // Derived stats
        cityHealth = (int) Math.max(0, 100 - pollutionLevel);
        greenAreas = countActiveTrees();

        // State transitions
        if (pollutionLevel >= 100.0) { state = GameState.GAME_OVER; screenShake = 3; }
        if (score >= WIN_SCORE)       { state = GameState.WIN; }
    }

    // ---- Movement ----

    private void handleMovement() {
        if (moveCooldownTimer > 0) return;
        int dx = 0, dy = 0;
        if (input.isHeld(java.awt.event.KeyEvent.VK_W) || input.isHeld(java.awt.event.KeyEvent.VK_UP))    dy = -1;
        else if (input.isHeld(java.awt.event.KeyEvent.VK_S) || input.isHeld(java.awt.event.KeyEvent.VK_DOWN))  dy =  1;
        else if (input.isHeld(java.awt.event.KeyEvent.VK_A) || input.isHeld(java.awt.event.KeyEvent.VK_LEFT))  dx = -1;
        else if (input.isHeld(java.awt.event.KeyEvent.VK_D) || input.isHeld(java.awt.event.KeyEvent.VK_RIGHT)) dx =  1;

        if (dx != 0 || dy != 0) {
            player.move(dx, dy, cityMap);
            moveCooldownTimer = MOVE_COOLDOWN;
        }
    }

    // ---- Action (Space / E) ----

    private void handleAction() {
        if (!input.wasJustPressed(java.awt.event.KeyEvent.VK_SPACE)
         && !input.wasJustPressed(java.awt.event.KeyEvent.VK_E)) return;

        // Try to solve the nearest adjacent entity (Manhattan distance ≤ 1)
        Entity closest = null;
        int minDist = Integer.MAX_VALUE;
        for (Entity e : entities) {
            if (!e.isActive()) continue;
            int dist = Math.abs(e.getGridX() - player.getGridX())
                     + Math.abs(e.getGridY() - player.getGridY());
            if (dist <= 1 && dist < minDist) {
                minDist = dist;
                closest = e;
            }
        }

        if (closest != null) {
            // Resolve the entity
            if (closest instanceof Fire) screenShake = 1;
            score += closest.getScoreValue();
            showFeedback(closest.getSolveMessage());
            closest.setActive(false);
        } else {
            // Plant a tree on current tile if walkable & empty
            Tile tile = cityMap.getTile(player.getGridX(), player.getGridY());
            if (tile != null && (tile.getType() == Tile.TileType.ROAD
                              || tile.getType() == Tile.TileType.PARK
                              || tile.getType() == Tile.TileType.INDUSTRIAL)) {
                if (getEntityAt(player.getGridX(), player.getGridY()) == null) {
                    entities.add(new Tree(player.getGridX(), player.getGridY()));
                    score += 10;
                    showFeedback("Arvore plantada! +10");
                }
            }
        }
    }

    // ---- Entity update & spawn ----

    private void updateEntities(double dt) {
        entities.removeIf(e -> !e.isActive());
        for (Entity e : entities) {
            e.update(dt, cityMap, rng);
        }
        // Update player animation
        player.update(dt, cityMap, rng);
    }

    private void spawnEntity() {
        for (int attempt = 0; attempt < 60; attempt++) {
            int x = 1 + rng.nextInt(Main.COLS - 2);
            int y = 1 + rng.nextInt(Main.ROWS - 2);
            Tile tile = cityMap.getTile(x, y);
            if (tile == null || !tile.isWalkable()) continue;
            // Keep some distance from player at spawn
            if (Math.abs(x - player.getGridX()) < 4 && Math.abs(y - player.getGridY()) < 4) continue;
            if (getEntityAt(x, y) != null) continue;

            // Pick entity type (no trees – player plants those)
            int t = rng.nextInt(4);
            Entity e;
            switch (t) {
                case 0:  e = new Fire(x, y);    break;
                case 1:  e = new Factory(x, y); break;
                case 2:  e = new Vehicle(x, y); break;
                default: e = new Trash(x, y);
            }
            entities.add(e);
            return;
        }
    }

    private void trySpreadFire() {
        List<Fire> fires = new ArrayList<>();
        for (Entity e : entities) {
            if (e.isActive() && e instanceof Fire) fires.add((Fire) e);
        }
        if (fires.isEmpty() || entities.size() >= MAX_ENTITIES) return;

        Fire src = fires.get(rng.nextInt(fires.size()));
        int[][] offsets = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int[] off : offsets) {
            int nx = src.getGridX() + off[0];
            int ny = src.getGridY() + off[1];
            Tile t = cityMap.getTile(nx, ny);
            if (t != null && t.isWalkable() && getEntityAt(nx, ny) == null) {
                entities.add(new Fire(nx, ny));
                pollutionLevel = Math.min(100, pollutionLevel + 5);
                screenShake = 0.6f;
                return;
            }
        }
    }

    // ---- Pollution calculation ----

    private void recalculatePollution() {
        double delta = 0;
        for (Entity e : entities) {
            if (e.isActive()) delta += e.getPollutionImpact() * 0.12;
        }
        pollutionLevel = Math.max(0, Math.min(100, pollutionLevel + delta));
    }

    private int countActiveTrees() {
        int n = 0;
        for (Entity e : entities) {
            if (e.isActive() && e instanceof Tree) n++;
        }
        return n;
    }

    private Entity getEntityAt(int x, int y) {
        for (Entity e : entities) {
            if (e.isActive() && e.getGridX() == x && e.getGridY() == y) return e;
        }
        return null;
    }

    // ---- Feedback ----

    private void showFeedback(String msg) {
        feedbackMsg   = msg;
        feedbackTimer = 2.0;
    }

    // ---- Restart ----

    private void restart() {
        entities.clear();
        pollutionLevel = 0; score = 0; greenAreas = 0; cityHealth = 100;
        spawnTimer = 0; pollutionTimer = 0; fireSpreadTimer = 0;
        state = GameState.PLAYING;
        player.setGridX(5); player.setGridY(0);
        spawnEntity(); spawnEntity(); spawnEntity();
    }

    // ================================================================
    //  RENDER
    // ================================================================

    public void draw(Graphics2D g) {
        // --- Screen shake ---
        AffineTransform savedTransform = g.getTransform();
        if (screenShake > 0) {
            long t = System.nanoTime();
            int sx = (int)(Math.sin(t / 40_000.0) * screenShake * 4);
            int sy = (int)(Math.cos(t / 40_000.0) * screenShake * 4);
            g.translate(sx, sy);
        }

        // --- World ---
        cityMap.draw(g, Main.TILE_SIZE);

        // --- Entities (sorted: trees behind everything else) ---
        for (Entity e : entities) { if (e.isActive() && e instanceof Tree)    e.draw(g, Main.TILE_SIZE); }
        for (Entity e : entities) { if (e.isActive() && !(e instanceof Tree)) e.draw(g, Main.TILE_SIZE); }

        // --- Player ---
        player.draw(g, Main.TILE_SIZE);

        // --- Action range highlight ---
        drawActionRadius(g);

        // --- Floating feedback ---
        if (feedbackTimer > 0) drawFeedback(g);

        // Restore transform before HUD (HUD shouldn't shake)
        g.setTransform(savedTransform);

        // --- HUD ---
        hud.draw(g, pollutionLevel, greenAreas, cityHealth, score, Main.ROWS * Main.TILE_SIZE);

        // --- Overlay screens ---
        if (state == GameState.GAME_OVER) drawOverlay(g, false);
        else if (state == GameState.WIN)  drawOverlay(g, true);
    }

    /** Draws a subtle highlight ring around tiles the player can interact with. */
    private void drawActionRadius(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 25));
        int ts = Main.TILE_SIZE;
        for (Entity e : entities) {
            if (!e.isActive()) continue;
            int dist = Math.abs(e.getGridX() - player.getGridX())
                     + Math.abs(e.getGridY() - player.getGridY());
            if (dist <= 1) {
                g.setColor(new Color(255, 255, 100, 60));
                g.fillRect(e.getGridX() * ts, e.getGridY() * ts, ts, ts);
                g.setColor(new Color(255, 220, 50, 180));
                g.setStroke(new BasicStroke(2f));
                g.drawRect(e.getGridX() * ts, e.getGridY() * ts, ts, ts);
                g.setStroke(new BasicStroke(1f));
            }
        }
    }

    private void drawFeedback(Graphics2D g) {
        int px = player.getGridX() * Main.TILE_SIZE;
        int py = player.getGridY() * Main.TILE_SIZE - 12;
        float alpha = (float) Math.min(1.0, feedbackTimer);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.setColor(new Color(255, 240, 80, (int)(alpha * 230)));
        g.drawString(feedbackMsg, Math.max(4, px - 10), Math.max(16, py));
    }

    private void drawOverlay(Graphics2D g, boolean win) {
        // Dim background
        g.setColor(new Color(0, 0, 0, 185));
        g.fillRect(0, 0, Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT);

        int pw = 520, ph = 290;
        int px = (Main.WINDOW_WIDTH  - pw) / 2;
        int py = (Main.WINDOW_HEIGHT - ph) / 2;

        // Panel
        Color bg     = win ? new Color(10, 35, 12, 235)  : new Color(35, 10, 10, 235);
        Color border = win ? new Color(50, 220, 70)       : new Color(220, 50, 50);
        g.setColor(bg);
        g.fillRoundRect(px, py, pw, ph, 30, 30);
        g.setColor(border);
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(px, py, pw, ph, 30, 30);
        g.setStroke(new BasicStroke(1f));

        // Title
        g.setFont(new Font("Arial", Font.BOLD, 44));
        g.setColor(win ? new Color(80, 255, 110) : new Color(255, 80, 80));
        drawCentered(g, win ? "VITORIA!" : "GAME OVER", py + 75);

        // Subtitle
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.setColor(new Color(210, 210, 210));
        drawCentered(g, win ? "Voce salvou a Green Metropolis!"
                            : "A cidade foi destruida pela poluicao!", py + 120);

        // Score
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.setColor(new Color(255, 220, 80));
        drawCentered(g, "Pontuacao Final: " + score, py + 168);

        // Restart hint
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.setColor(new Color(140, 190, 255));
        drawCentered(g, "Pressione R para jogar novamente", py + 240);
    }

    private void drawCentered(Graphics2D g, String text, int y) {
        FontMetrics fm = g.getFontMetrics();
        int x = (Main.WINDOW_WIDTH - fm.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }
}
