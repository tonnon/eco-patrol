package greenmetropolis.entity;

import greenmetropolis.map.CityMap;
import java.awt.*;
import java.util.Random;

/**
 * Tree – A passive entity that reduces city pollution over time.
 * The player plants trees by pressing Space on an empty walkable tile.
 */
public class Tree extends Entity {

    private double swayTimer = 0;

    public Tree(int gridX, int gridY) {
        super(gridX, gridY);
    }

    @Override
    public void update(double dt, CityMap map, Random rng) {
        swayTimer += dt * 1.5;
    }

    @Override
    public void draw(Graphics2D g, int tileSize) {
        int px = gridX * tileSize;
        int py = gridY * tileSize;
        int cx = px + tileSize / 2;

        // Trunk
        g.setColor(new Color(100, 60, 20));
        g.fillRect(cx - 4, py + tileSize / 2, 8, tileSize / 2 - 6);

        // Shadow on ground
        g.setColor(new Color(0, 0, 0, 40));
        g.fillOval(cx - 10, py + tileSize - 10, 20, 6);

        // Canopy layers with gentle sway
        int sway = (int)(Math.sin(swayTimer) * 2);
        g.setColor(new Color(30, 140, 40, 200));
        g.fillOval(cx - 14 + sway, py + 6, 28, 22);
        g.setColor(new Color(50, 175, 60));
        g.fillOval(cx - 12 + sway, py + 4, 24, 20);
        // Highlight
        g.setColor(new Color(100, 220, 100, 160));
        g.fillOval(cx - 7 + sway, py + 6, 10, 8);
    }

    @Override public String getType()           { return "TREE"; }
    /** Trees actively reduce pollution; negative value is applied by the engine. */
    @Override public int    getPollutionImpact() { return -2; }
    @Override public int    getScoreValue()      { return 0; /* score given at planting */ }
    @Override public String getSolveMessage()    { return "Arvore plantada! +10"; }
}
