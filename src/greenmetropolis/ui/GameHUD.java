package greenmetropolis.ui;

import java.awt.*;

/**
 * GameHUD – Draws the statistics panel at the bottom of the screen.
 * Displays: Pollution level, Green Areas (tree count), City Health, Score,
 * and control hints.
 */
public class GameHUD {

    private static final Font LABEL_FONT  = new Font("Arial", Font.BOLD, 12);
    private static final Font VALUE_FONT  = new Font("Arial", Font.BOLD, 16);
    private static final Font HINT_FONT   = new Font("Arial", Font.PLAIN, 11);

    /**
     * Renders the HUD starting at y = hudY (pixels).
     *
     * @param g          Graphics2D context
     * @param pollution  0.0 – 100.0
     * @param greenAreas number of active trees
     * @param cityHealth 0 – 100
     * @param score      current player score
     * @param hudY       top pixel of HUD strip
     */
    public void draw(Graphics2D g, double pollution, int greenAreas,
                     int cityHealth, int score, int hudY) {

        int w = 960; // WINDOW_WIDTH (hardcoded to avoid circular dependency)

        // ---- Background ----
        g.setColor(new Color(12, 15, 20));
        g.fillRect(0, hudY, w, 100);

        // Separator line
        g.setColor(new Color(50, 200, 80, 120));
        g.setStroke(new BasicStroke(2f));
        g.drawLine(0, hudY + 1, w, hudY + 1);
        g.setStroke(new BasicStroke(1f));

        int barY  = hudY + 18;
        int barH  = 14;
        int barW  = 160;

        // ---- Pollution bar ----
        drawBar(g, 20, barY, barW, barH,
                (float)(pollution / 100.0),
                pollutionColor(pollution),
                "POLUICAO", String.format("%.0f%%", pollution));

        // ---- City Health bar ----
        drawBar(g, 230, barY, barW, barH,
                cityHealth / 100.0f,
                healthColor(cityHealth),
                "SAUDE DA CIDADE", cityHealth + "%");

        // ---- Green Areas count ----
        drawStatBox(g, 440, barY, "AREAS VERDES", greenAreas + " arvores",
                    new Color(50, 200, 80));

        // ---- Score ----
        drawStatBox(g, 620, barY, "PONTUACAO", String.valueOf(score),
                    new Color(255, 220, 80));

        // ---- Win target ----
        drawStatBox(g, 790, barY, "META", "500 pts",
                    new Color(150, 180, 255));

        // ---- Controls hint ----
        g.setFont(HINT_FONT);
        g.setColor(new Color(160, 160, 160));
        g.drawString("WASD / Setas: Mover   |   Space / E: Agir (coletar/plantar)   |   R: Reiniciar", 18, hudY + 82);
    }

    // ---- Helpers ----

    private void drawBar(Graphics2D g, int x, int y, int bw, int bh,
                         float pct, Color fillColor, String label, String valueText) {
        // Label
        g.setFont(LABEL_FONT);
        g.setColor(new Color(180, 180, 180));
        g.drawString(label, x, y - 4);

        // Background track
        g.setColor(new Color(40, 45, 55));
        g.fillRoundRect(x, y, bw, bh, 6, 6);

        // Fill
        int filled = (int)(bw * Math.max(0, Math.min(1, pct)));
        g.setColor(fillColor);
        if (filled > 0) g.fillRoundRect(x, y, filled, bh, 6, 6);

        // Border
        g.setColor(new Color(80, 85, 95));
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(x, y, bw, bh, 6, 6);

        // Value text
        g.setFont(VALUE_FONT);
        g.setColor(Color.WHITE);
        g.drawString(valueText, x + bw + 8, y + bh - 1);
    }

    private void drawStatBox(Graphics2D g, int x, int y, String label,
                              String value, Color accentColor) {
        g.setFont(LABEL_FONT);
        g.setColor(new Color(180, 180, 180));
        g.drawString(label, x, y - 4);

        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.setColor(accentColor);
        g.drawString(value, x, y + 18);
    }

    private Color pollutionColor(double pct) {
        if (pct < 40) return new Color(50, 200, 80);
        if (pct < 70) return new Color(230, 200, 30);
        if (pct < 90) return new Color(240, 120, 20);
        return new Color(220, 40, 40);
    }

    private Color healthColor(int pct) {
        if (pct > 60) return new Color(50, 200, 80);
        if (pct > 30) return new Color(230, 200, 30);
        return new Color(220, 40, 40);
    }
}
