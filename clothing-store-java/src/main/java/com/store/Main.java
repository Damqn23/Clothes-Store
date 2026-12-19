package com.store;

import com.store.db.DatabaseManager;
import com.store.ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
