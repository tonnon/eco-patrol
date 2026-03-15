package greenmetropolis.entity;

import greenmetropolis.map.CityMap;
import greenmetropolis.map.Tile;
import java.awt.*;
import java.util.Random;

/**
 * Player – The entity controlled by the user.
 * Moves on the city grid and interacts with environmental problems.
 */
public class Player extends Entity {

    private double bobTimer = 0; // animation timer for idle bob

    public Player(int gridX, int gridY) {
        super(gridX, gridY);
    }

    /**
     * Attempts to move the player by (dx, dy).
     * Movement is blocked by non-walkable tiles and grid edges.
     */
    public void move(int dx, int dy, CityMap map) {
        int nx = gridX + dx;
        int ny = gridY + dy;
        Tile tile = map.getTile(nx, ny);
        if (tile != null && tile.isWalkable()) {
            gridX = nx;
            gridY = ny;
        }
    }

    @Override
    public void update(double dt, CityMap map, Random rng) {
        bobTimer += dt * 3.0; // controls float animation speed
    }

    @Override
    public void draw(Graphics2D g, int tileSize) {
        int px = gridX * tileSize;
        int py = gridY * tileSize;

        // Idle bob: slight vertical oscillation
        int bob = (int) (Math.sin(bobTimer) * 2);

        // Glow / shadow underneath
        g.setColor(new Color(30, 200, 80, 60));
        g.fillOval(px + 8, py + tileSize - 10, tileSize - 16, 8);

        // Body – bright green circle
        g.setColor(new Color(40, 200, 90));
        g.fillOval(px + 7, py + 7 + bob, tileSize - 14, tileSize - 14);

        // White border
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2.5f));
        g.drawOval(px + 7, py + 7 + bob, tileSize - 14, tileSize - 14);
        g.setStroke(new BasicStroke(1f));

        // Leaf icon in center
        int cx = px + tileSize / 2;
        int cy = py + tileSize / 2 + bob;
        g.setColor(new Color(255, 255, 255, 220));
        g.fillOval(cx - 5, cy - 6, 10, 12); // leaf body
        g.setColor(new Color(40, 200, 90));
        g.drawLine(cx, cy - 5, cx, cy + 5); // leaf vein
    }

    // Entity contract – player never pollutes or gives score
    @Override
    public String getType() {
        return "PLAYER";
    }

    @Override
    public int getPollutionImpact() {
        return 0;
    }

    @Override
    public int getScoreValue() {
        return 0;
    }

    @Override
    public String getSolveMessage() {
        return "";
    }
}
