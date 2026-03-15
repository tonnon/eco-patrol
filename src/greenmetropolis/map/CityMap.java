package greenmetropolis.map;

import java.awt.Graphics2D;

/**
 * CityMap – Manages the 2-D grid of Tile objects.
 * Generates a procedural city layout with roads, buildings,
 * parks, water, and industrial zones.
 */
public class CityMap {

    private final int cols;
    private final int rows;
    private final Tile[][] tiles; // tiles[row][col]

    public CityMap(int cols, int rows) {
        this.cols  = cols;
        this.rows  = rows;
        this.tiles = new Tile[rows][cols];
        generateMap();
    }

    // ----------------------------------------------------------------
    //  Map generation
    // ----------------------------------------------------------------

    private void generateMap() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                tiles[row][col] = new Tile(determineTileType(row, col));
            }
        }
    }

    /**
     * Decides which TileType goes at (row, col).
     * Roads form a regular grid; special zones are hand-crafted.
     */
    private Tile.TileType determineTileType(int row, int col) {
        // --- Border + road grid (every 5th row/col) ---
        if (row % 5 == 0 || col % 5 == 0 || row == rows - 1 || col == cols - 1) {
            return Tile.TileType.ROAD;
        }

        // --- Water lake (top-right area) ---
        if (row >= 1 && row <= 3 && col >= 16 && col <= 18) {
            return Tile.TileType.WATER;
        }

        // --- Parks (3 zones) ---
        if (row >= 1 && row <= 3  && col >= 1  && col <= 3)  return Tile.TileType.PARK;
        if (row >= 6 && row <= 8  && col >= 11 && col <= 13) return Tile.TileType.PARK;
        if (row >= 11 && row <= 13 && col >= 6 && col <= 8)  return Tile.TileType.PARK;

        // --- Industrial zones ---
        if (row >= 1 && row <= 3 && col >= 6  && col <= 8)  return Tile.TileType.INDUSTRIAL;
        if (row >= 6 && row <= 8 && col >= 16 && col <= 18) return Tile.TileType.INDUSTRIAL;

        // --- Default: building block ---
        return Tile.TileType.BUILDING;
    }

    // ----------------------------------------------------------------
    //  Rendering
    // ----------------------------------------------------------------

    public void draw(Graphics2D g, int tileSize) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int px = col * tileSize;
                int py = row * tileSize;
                tiles[row][col].draw(g, px, py, tileSize);
            }
        }
    }

    // ----------------------------------------------------------------
    //  Accessors  (col = X axis, row = Y axis)
    // ----------------------------------------------------------------

    /** Returns the tile at grid position (col, row), or null if out of bounds. */
    public Tile getTile(int col, int row) {
        if (col < 0 || col >= cols || row < 0 || row >= rows) return null;
        return tiles[row][col];
    }

    public int getCols() { return cols; }
    public int getRows() { return rows; }
}
