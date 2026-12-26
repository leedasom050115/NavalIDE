package navalide;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point; IDEFrame builds the Swing interface. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The default Swing look and feel is a safe fallback.
            }
            new IDEFrame().setVisible(true);
        });
    }
}
