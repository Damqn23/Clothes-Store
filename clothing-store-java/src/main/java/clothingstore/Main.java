package clothingstore;

import clothingstore.db.DatabaseManager;
import clothingstore.ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
