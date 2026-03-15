package greenmetropolis.entity;

import greenmetropolis.map.CityMap;
import java.awt.Graphics2D;
import java.util.Random;

/**
 * Entity – Abstract base class for every interactive object in the city.
 * Follows the OOP principle of polymorphism: each subclass defines its own
 * visual appearance, pollution impact, score value, and solve message.
 */
public abstract class Entity {

    /** Grid column (X axis) */
    protected int gridX;
    /** Grid row (Y axis) */
    protected int gridY;
    /** Whether this entity is still active in the world */
    protected boolean active;

    public Entity(int gridX, int gridY) {
        this.gridX  = gridX;
        this.gridY  = gridY;
        this.active = true;
    }

    // ---- Abstract contract ----

    /** Draw the entity at its grid position (pixel coords = grid * tileSize). */
    public abstract void draw(Graphics2D g, int tileSize);

    /** Short identifier string, e.g. "TRASH", "FIRE". */
    public abstract String getType();

    /**
     * Pollution delta per game tick (positive = pollutes, negative = cleanses).
     * Returned value is scaled to 0–100 range by the engine.
     */
    public abstract int getPollutionImpact();

    /** Score awarded when the player resolves this entity. */
    public abstract int getScoreValue();

    /** Human-readable message shown when the player solves this entity. */
    public abstract String getSolveMessage();

    // ---- Optional override for autonomous behaviour ----

    /**
     * Called every game frame. Override in subclasses that move or animate
     * independently (e.g., Vehicle, Fire flickering).
     */
    public void update(double dt, CityMap map, Random rng) { /* no default behaviour */ }

    // ---- Getters / setters ----

    public boolean isActive()              { return active; }
    public void    setActive(boolean v)    { this.active = v; }
    public int     getGridX()              { return gridX; }
    public int     getGridY()              { return gridY; }
    public void    setGridX(int x)         { this.gridX = x; }
    public void    setGridY(int y)         { this.gridY = y; }
}
