package main;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import service.RideSharingService;
import ui.RideSharingGUI;

/**
 * Application entry point for the Ride Sharing System.
 */
public class Main {
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Cannot launch Swing GUI: no graphical display detected (DISPLAY is not set).");
            return;
        }

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel
        }

        SwingUtilities.invokeLater(() -> {
            RideSharingService service = new RideSharingService("Pathao");
            RideSharingGUI gui = new RideSharingGUI(service);
            gui.setVisible(true);
        });
    }
}
