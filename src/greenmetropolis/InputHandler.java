package greenmetropolis;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

/**
 * InputHandler – Captures keyboard input.
 * Distinguishes between "held" keys (for continuous movement)
 * and "just pressed" keys (for one-shot actions like Space).
 */
public class InputHandler extends KeyAdapter {

    /** Keys currently held down */
    private final Set<Integer> held = new HashSet<>();
    /** Keys pressed since the last clearJustPressed() call */
    private final Set<Integer> justPressed = new HashSet<>();

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (!held.contains(code)) {
            justPressed.add(code); // only register once per press
        }
        held.add(code);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        held.remove(e.getKeyCode());
    }

    /** True while the key is physically held down. */
    public boolean isHeld(int keyCode) {
        return held.contains(keyCode);
    }

    /**
     * True only the first time this is called after the key was pressed.
     * Removes the flag when read (consume-once semantics).
     */
    public boolean wasJustPressed(int keyCode) {
        return justPressed.remove(keyCode);
    }

    /** Called at the end of every frame to reset single-press flags. */
    public void clearJustPressed() {
        justPressed.clear();
    }
}
