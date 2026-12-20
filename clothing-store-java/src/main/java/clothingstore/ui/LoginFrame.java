package clothingstore.ui;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("Онлайн магазин за дрехи — Вход");
        setSize(420, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 248, 250));

        JLabel title = new JLabel("Добре дошли в Modera Store", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(new Color(44, 62, 80));
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(title, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 15));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 45, 25, 45));

        JButton clientBtn = new JButton("Вход като Клиент");
        clientBtn.setBackground(new Color(36, 99, 160));
        clientBtn.setForeground(Color.WHITE);
        clientBtn.setFocusPainted(false);
        clientBtn.setFont(new Font("Arial", Font.BOLD, 14));

        JButton adminBtn = new JButton("Вход като Администратор");
        adminBtn.setBackground(new Color(52, 73, 94));
        adminBtn.setForeground(Color.WHITE);
        adminBtn.setFocusPainted(false);
        adminBtn.setFont(new Font("Arial", Font.BOLD, 14));

        clientBtn.addActionListener(e -> {
            new ClientFrame().setVisible(true);
            dispose();
        });

        adminBtn.addActionListener(e -> {
            JPasswordField passwordField = new JPasswordField();
            int result = JOptionPane.showConfirmDialog(this,
                    new Object[]{"Въведете администраторска парола:", passwordField},
                    "Админ вход", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            String pass = new String(passwordField.getPassword());
            if ("admin123".equals(pass)) {
                new AdminFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Грешна парола!", "Грешка", JOptionPane.ERROR_MESSAGE);
            }
        });

        centerPanel.add(clientBtn);
        centerPanel.add(adminBtn);
        add(centerPanel, BorderLayout.CENTER);
    }
}
