package greenmetropolis.entity;

import greenmetropolis.map.CityMap;
import java.awt.*;
import java.util.Random;

/**
 * Factory – A stationary pollution source on the map.
 * Continuous medium pollution emitter; player inspects it to cut emissions.
 */
public class Factory extends Entity {

    private double smokeTimer = 0;
    private int smokeOffset   = 0;

    public Factory(int gridX, int gridY) {
        super(gridX, gridY);
    }

    @Override
    public void update(double dt, CityMap map, Random rng) {
        smokeTimer += dt;
        if (smokeTimer > 0.15) {
            smokeTimer = 0;
            smokeOffset = (smokeOffset + 2) % 14; // scroll smoke upward
        }
    }

    @Override
    public void draw(Graphics2D g, int tileSize) {
        int px = gridX * tileSize;
        int py = gridY * tileSize;
        int cx = px + tileSize / 2;

        // Factory body
        g.setColor(new Color(90, 85, 80));
        g.fillRect(px + 6, py + tileSize / 2, tileSize - 12, tileSize / 2 - 4);

        // Factory roof / windows
        g.setColor(new Color(70, 65, 60));
        g.fillRect(px + 6, py + tileSize / 2, tileSize - 12, 6);
        g.setColor(new Color(220, 180, 80, 160));
        g.fillRect(px + 10, py + tileSize / 2 + 8, 8, 6);  // glowing window
        g.fillRect(px + tileSize - 18, py + tileSize / 2 + 8, 8, 6);

        // Two chimneys
        g.setColor(new Color(70, 65, 60));
        g.fillRect(cx - 14, py + 12, 8, tileSize / 2 - 8);
        g.fillRect(cx + 6,  py + 16, 8, tileSize / 2 - 12);

        // Animated smoke
        g.setColor(new Color(120, 120, 120, 160));
        for (int i = 0; i < 4; i++) {
            int sy = py + 10 - smokeOffset - i * 7;
            g.fillOval(cx - 13 + i, sy, 10 - i, 8 - i);
        }
        g.setColor(new Color(100, 100, 100, 120));
        for (int i = 0; i < 3; i++) {
            int sy = py + 14 - smokeOffset - i * 7;
            g.fillOval(cx + 7 + i, sy, 9 - i, 7 - i);
        }
    }

    @Override public String getType()           { return "FACTORY"; }
    @Override public int    getPollutionImpact() { return 3; }
    @Override public int    getScoreValue()      { return 40; }
    @Override public String getSolveMessage()    { return "Fabrica inspecionada! +40"; }
}
