package greenmetropolis.map;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Tile – Represents a single cell on the city grid.
 * Stores its type, walkability, and handles its own rendering.
 */
public class Tile {

    /** Types of terrain a tile can be */
    public enum TileType { ROAD, BUILDING, PARK, WATER, INDUSTRIAL }

    private final TileType type;
    private final boolean walkable;
    private final Color baseColor;
    private final Color accentColor;

    public Tile(TileType type) {
        this.type = type;
        switch (type) {
            case ROAD:
                walkable   = true;
                baseColor  = new Color(65, 65, 72);
                accentColor= new Color(95, 95, 100);
                break;
            case BUILDING:
                walkable   = false;
                baseColor  = new Color(75, 85, 105);
                accentColor= new Color(105, 118, 140);
                break;
            case PARK:
                walkable   = true;
                baseColor  = new Color(45, 125, 50);
                accentColor= new Color(65, 155, 65);
                break;
            case WATER:
                walkable   = false;
                baseColor  = new Color(25, 80, 175);
                accentColor= new Color(50, 110, 210);
                break;
            case INDUSTRIAL:
                walkable   = true;
                baseColor  = new Color(85, 75, 65);
                accentColor= new Color(110, 98, 85);
                break;
            default:
                walkable   = true;
                baseColor  = Color.GRAY;
                accentColor= Color.LIGHT_GRAY;
        }
    }

    /** Draws the tile at pixel position (px, py) with the given size. */
    public void draw(Graphics2D g, int px, int py, int size) {
        g.setColor(baseColor);
        g.fillRect(px, py, size, size);

        switch (type) {
            case ROAD:       drawRoad(g, px, py, size);       break;
            case BUILDING:   drawBuilding(g, px, py, size);   break;
            case PARK:       drawPark(g, px, py, size);       break;
            case WATER:      drawWater(g, px, py, size);      break;
            case INDUSTRIAL: drawIndustrial(g, px, py, size); break;
        }

        // Subtle grid line
        g.setColor(new Color(0, 0, 0, 45));
        g.setStroke(new BasicStroke(0.5f));
        g.drawRect(px, py, size - 1, size - 1);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawRoad(Graphics2D g, int px, int py, int size) {
        // Dashed centre lines
        g.setColor(new Color(110, 110, 115, 100));
        float[] dash = {4f, 6f};
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, dash, 0));
        g.drawLine(px + size / 2, py + 3, px + size / 2, py + size - 3);
        g.drawLine(px + 3, py + size / 2, px + size - 3, py + size / 2);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawBuilding(Graphics2D g, int px, int py, int size) {
        // Facade
        g.setColor(accentColor);
        g.fillRect(px + 4, py + 4, size - 8, size - 8);
        // Windows
        g.setColor(new Color(210, 235, 255, 160));
        int w = size / 7;
        for (int wy = 1; wy <= 2; wy++) {
            for (int wx = 1; wx <= 2; wx++) {
                g.fillRect(px + wx * (size / 3) - w / 2,
                           py + wy * (size / 3) - w / 2, w, w);
            }
        }
    }

    private void drawPark(Graphics2D g, int px, int py, int size) {
        g.setColor(accentColor);
        g.fillOval(px + 5, py + 5, size - 10, size - 10);
        // Small flowers
        g.setColor(new Color(255, 220, 80, 160));
        g.fillOval(px + 10, py + 12, 5, 5);
        g.fillOval(px + size - 16, py + size - 16, 5, 5);
    }

    private void drawWater(Graphics2D g, int px, int py, int size) {
        g.setColor(new Color(55, 115, 210));
        g.setStroke(new BasicStroke(1.5f));
        for (int i = 0; i < 3; i++) {
            int ry = py + 8 + i * 12;
            g.drawArc(px + 5, ry, size - 10, 7, 0, 180);
        }
        g.setStroke(new BasicStroke(1f));
    }

    private void drawIndustrial(Graphics2D g, int px, int py, int size) {
        g.setColor(accentColor);
        for (int i = 0; i < 3; i++) {
            g.fillRect(px + 5 + i * 13, py + 6, 9, size - 12);
        }
    }

    // ---- Getters ----
    public TileType getType()    { return type; }
    public boolean  isWalkable() { return walkable; }
    public Color    getBaseColor(){ return baseColor; }
}
