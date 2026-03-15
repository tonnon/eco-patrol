package greenmetropolis;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * GamePanel – The main Swing panel.
 *
 * Responsibilities:
 *   - Declares the preferred window size
 *   - Registers the InputHandler as a KeyListener
 *   - Runs the fixed-timestep game loop in a background thread
 *   - Delegates all rendering to GameEngine.draw()
 */
public class GamePanel extends JPanel implements Runnable {

    private static final int TARGET_FPS = 60;

    private Thread      gameThread;
    private GameEngine  engine;
    private InputHandler input;

    public GamePanel() {
        setPreferredSize(new Dimension(Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT));
        setBackground(Color.BLACK);
        setDoubleBuffered(true); // reduces flicker
        setFocusable(true);

        input  = new InputHandler();
        engine = new GameEngine(input);
        addKeyListener(input);
    }

    /** Called from Main after the JFrame is shown. */
    public void startGame() {
        requestFocusInWindow();
        gameThread = new Thread(this, "GameLoop");
        gameThread.setDaemon(true);
        gameThread.start();
    }

    // ----------------------------------------------------------------
    //  Game loop  (fixed-step, sleep-based)
    // ----------------------------------------------------------------

    @Override
    public void run() {
        final double nsPerFrame = 1_000_000_000.0 / TARGET_FPS;
        long lastTime = System.nanoTime();

        while (gameThread != null) {
            long now  = System.nanoTime();
            double dt = (now - lastTime) / 1_000_000_000.0;
            lastTime  = now;

            // Cap delta to prevent "spiral of death" after pauses
            if (dt > 0.1) dt = 0.1;

            engine.update(dt);
            repaint();
            input.clearJustPressed();

            // Sleep to hit target FPS
            long elapsed   = System.nanoTime() - now;
            long sleepNano = (long) nsPerFrame - elapsed;
            if (sleepNano > 0) {
                try { Thread.sleep(sleepNano / 1_000_000); }
                catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
            }
        }
    }

    // ----------------------------------------------------------------
    //  Rendering
    // ----------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        // Enable smooth anti-aliased rendering
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING,         RenderingHints.VALUE_RENDER_QUALITY);

        engine.draw(g2d);
        g2d.dispose();
    }
}
