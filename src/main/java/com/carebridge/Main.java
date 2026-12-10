package com.carebridge;

import com.carebridge.db.DBConnection;
import com.carebridge.ui.LoginFrame;
import com.carebridge.ui.common.UIStyle;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Application entry point. */
public class Main {

    public static void main(String[] args) {
        UIStyle.installLookAndFeel();

        // Safety net: any unexpected error is shown in a dialog instead of breaking the app
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Something went wrong: " + error.getMessage(), "Unexpected error", JOptionPane.ERROR_MESSAGE));
        });

        SwingUtilities.invokeLater(() -> {
            if (!DBConnection.testConnection()) {
                JOptionPane.showMessageDialog(null,
                        "CareBridge cannot reach the MySQL database.\n\n"
                                + "1. Start Docker Desktop.\n"
                                + "2. In the project folder run:  docker compose up -d\n"
                                + "3. Wait about 30 seconds, then start CareBridge again.",
                        "Database not reachable", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }
            new LoginFrame().setVisible(true);
        });
    }
}
