package greenmetropolis.entity;

import greenmetropolis.map.CityMap;
import java.awt.*;
import java.util.Random;

/**
 * Trash – Represents litter on the streets.
 * Low pollution emitter; player collects it by pressing Space nearby.
 */
public class Trash extends Entity {

    private float swayAngle = 0;

    public Trash(int gridX, int gridY) {
        super(gridX, gridY);
    }

    @Override
    public void update(double dt, CityMap map, Random rng) {
        swayAngle += dt * 2.0f; // gentle sway animation
    }

    @Override
    public void draw(Graphics2D g, int tileSize) {
        int px = gridX * tileSize;
        int py = gridY * tileSize;
        int cx = px + tileSize / 2;
        int cy = py + tileSize / 2;

        // Trash bag body (brown)
        g.setColor(new Color(160, 100, 40));
        int bw = tileSize - 22, bh = tileSize - 18;
        g.fillRoundRect(cx - bw / 2, cy - bh / 2 + 3, bw, bh, 8, 8);

        // Bag tie / knot
        g.setColor(new Color(120, 70, 20));
        g.fillOval(cx - 5, cy - bh / 2 - 2, 10, 8);

        // Smell lines
        g.setColor(new Color(180, 160, 60, 180));
        g.setStroke(new BasicStroke(1.5f));
        int sway = (int)(Math.sin(swayAngle) * 3);
        g.drawArc(cx - 8 + sway, py + 4, 6, 8, 0, 180);
        g.drawArc(cx + 2 - sway, py + 3, 6, 8, 0, 180);
        g.setStroke(new BasicStroke(1f));
    }

    @Override public String getType()           { return "TRASH"; }
    @Override public int    getPollutionImpact() { return 1; }
    @Override public int    getScoreValue()      { return 20; }
    @Override public String getSolveMessage()    { return "Lixo coletado! +20"; }
}
