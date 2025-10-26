package src;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main entry point to launch the Swing GUI.
 */
public class Main {
    public static void main(String[] args) {
        // Use system look & feel for polished appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            GymGUI gui = new GymGUI(new GymManager());
            gui.setVisible(true);
        });
    }
}
