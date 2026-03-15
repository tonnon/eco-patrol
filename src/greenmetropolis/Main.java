package greenmetropolis;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Main – Entry point for Green Metropolis.
 * Sets up the JFrame window and launches the game.
 */
public class Main {

    // --------------- Global Constants ---------------
    /** Size of each grid tile in pixels */
    public static final int TILE_SIZE = 48;
    /** Number of grid columns */
    public static final int COLS = 20;
    /** Number of grid rows */
    public static final int ROWS = 15;
    /** Height of the HUD strip at the bottom */
    public static final int HUD_HEIGHT = 100;
    /** Total window width  = COLS * TILE_SIZE */
    public static final int WINDOW_WIDTH  = COLS * TILE_SIZE;   // 960 px
    /** Total window height = ROWS * TILE_SIZE + HUD */
    public static final int WINDOW_HEIGHT = ROWS * TILE_SIZE + HUD_HEIGHT; // 820 px

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Green Metropolis – Guarda Ambiental");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            GamePanel panel = new GamePanel();
            frame.add(panel);
            frame.pack();                       // sizes window to panel's preferredSize
            frame.setLocationRelativeTo(null);  // centre on screen
            frame.setVisible(true);

            panel.startGame();                  // kicks off the game thread
        });
    }
}
