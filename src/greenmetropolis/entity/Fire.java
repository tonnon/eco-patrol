package greenmetropolis.entity;

import greenmetropolis.map.CityMap;
import java.awt.*;
import java.util.Random;

/**
 * Fire – A high-pollution entity that flickers and can spread.
 * Player extinguishes it with Space; if ignored it spreads to adjacent tiles.
 */
public class Fire extends Entity {

    private double flickerTimer = 0;
    private int    flickerState = 0; // 0=normal, 1=bright

    public Fire(int gridX, int gridY) {
        super(gridX, gridY);
    }

    @Override
    public void update(double dt, CityMap map, Random rng) {
        flickerTimer += dt;
        // Toggle flicker every ~0.2 s
        if (flickerTimer >= 0.2) {
            flickerTimer = 0;
            flickerState = (flickerState + 1) % 3;
        }
    }

    @Override
    public void draw(Graphics2D g, int tileSize) {
        int px = gridX * tileSize;
        int py = gridY * tileSize;
        int cx = px + tileSize / 2;
        int cy = py + tileSize / 2;

        // Animated outer glow ring
        Color glowColor = (flickerState == 1)
                ? new Color(255, 120, 0, 60)
                : new Color(255, 60, 0, 40);
        g.setColor(glowColor);
        g.fillOval(px + 4, py + 6, tileSize - 8, tileSize - 8);

        // Base flame (orange)
        Color base = (flickerState == 2)
                ? new Color(255, 140, 0)
                : new Color(240, 80, 10);
        g.setColor(base);
        int[] xPts = {cx - 10, cx, cx + 10, cx + 6, cx, cx - 6};
        int[] yPts = {cy + 10, py + 8, cy + 10, cy - 2, py + 4, cy - 2};
        g.fillPolygon(xPts, yPts, 6);

        // Inner flame (yellow)
        g.setColor(new Color(255, 230, 50, 200));
        int[] xi = {cx - 5, cx, cx + 5, cx + 3, cx, cx - 3};
        int[] yi = {cy + 8, py + 14, cy + 8, cy + 2, py + 10, cy + 2};
        g.fillPolygon(xi, yi, 6);

        // Smoke puff above
        g.setColor(new Color(80, 80, 80, 120));
        g.fillOval(cx - 8, py - 2, 10, 8);
        g.fillOval(cx - 1, py - 5, 12, 9);
    }

    @Override public String getType()           { return "FIRE"; }
    @Override public int    getPollutionImpact() { return 4; }
    @Override public int    getScoreValue()      { return 50; }
    @Override public String getSolveMessage()    { return "Incendio apagado! +50"; }
}
