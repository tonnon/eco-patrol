package greenmetropolis.entity;

import greenmetropolis.map.CityMap;
import greenmetropolis.map.Tile;
import java.awt.*;
import java.util.Random;

/**
 * Vehicle – An autonomous entity that roams the road grid.
 * Emits minor pollution; eliminated when player stands adjacent and presses Space.
 */
public class Vehicle extends Entity {

    private static final double MOVE_INTERVAL = 1.4; // seconds between moves

    private double moveTimer = 0;
    private int dx = 1, dy = 0;          // current heading
    private final Color bodyColor;
    private double wobble = 0;

    public Vehicle(int gridX, int gridY) {
        super(gridX, gridY);
        // Random car colour
        Color[] colors = {
            new Color(220, 50,  50),
            new Color(50,  100, 220),
            new Color(220, 180, 30),
            new Color(60,  180, 80),
            new Color(180, 60,  200)
        };
        bodyColor = colors[new Random().nextInt(colors.length)];
    }

    @Override
    public void update(double dt, CityMap map, Random rng) {
        wobble  += dt * 8;
        moveTimer += dt;
        if (moveTimer < MOVE_INTERVAL) return;
        moveTimer = 0;

        // Try to keep heading; occasionally turn
        if (rng.nextInt(4) == 0) {
            // Pick new random direction
            int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
            int[] chosen = dirs[rng.nextInt(dirs.length)];
            dx = chosen[0];
            dy = chosen[1];
        }

        int nx = gridX + dx;
        int ny = gridY + dy;
        Tile tile = map.getTile(nx, ny);
        if (tile != null && tile.isWalkable()) {
            gridX = nx;
            gridY = ny;
        } else {
            // Bounce – pick a random walkable direction
            int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
            for (int[] d : dirs) {
                Tile t = map.getTile(gridX + d[0], gridY + d[1]);
                if (t != null && t.isWalkable()) {
                    dx = d[0]; dy = d[1];
                    gridX += dx; gridY += dy;
                    break;
                }
            }
        }
    }

    @Override
    public void draw(Graphics2D g, int tileSize) {
        int px = gridX * tileSize;
        int py = gridY * tileSize;
        int w  = tileSize - 14;
        int h  = tileSize - 20;
        int bx = px + 7;
        int by = py + 10;

        // Shadow
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(bx + 2, py + tileSize - 12, w - 4, 6);

        // Body
        g.setColor(bodyColor);
        g.fillRoundRect(bx, by, w, h, 8, 8);

        // Windshield
        g.setColor(new Color(180, 230, 255, 200));
        g.fillRoundRect(bx + 4, by + 2, w - 8, h / 2, 4, 4);

        // Exhaust smoke (tiny puff)
        g.setColor(new Color(150, 150, 150, 130));
        int wob = (int)(Math.sin(wobble) * 1.5);
        g.fillOval(px + 2 + wob, py + tileSize / 2 - 3, 7, 5);
        g.fillOval(px + 1 + wob, py + tileSize / 2 - 7, 5, 4);

        // Wheels
        g.setColor(new Color(30, 30, 30));
        g.fillOval(bx,         by + h - 5, 8, 8);
        g.fillOval(bx + w - 8, by + h - 5, 8, 8);
    }

    @Override public String getType()           { return "VEHICLE"; }
    @Override public int    getPollutionImpact() { return 2; }
    @Override public int    getScoreValue()      { return 30; }
    @Override public String getSolveMessage()    { return "Veiculo parado! +30"; }
}
