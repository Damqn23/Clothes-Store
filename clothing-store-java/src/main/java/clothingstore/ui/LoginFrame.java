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

        JLabel title = new JLabel("Добре дошли в Modera Store", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(title, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 15));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 45, 25, 45));

        JButton clientBtn = new JButton("Вход като Клиент");
        clientBtn.setBackground(new Color(46, 134, 171));
        clientBtn.setForeground(Color.BLACK);
        clientBtn.setFocusPainted(false);
        clientBtn.setFont(new Font("Arial", Font.BOLD, 14));

        JButton adminBtn = new JButton("Вход като Администратор");
        adminBtn.setBackground(new Color(52, 73, 94));
        adminBtn.setForeground(Color.BLACK);
        adminBtn.setFocusPainted(false);
        adminBtn.setFont(new Font("Arial", Font.BOLD, 14));

        clientBtn.addActionListener(e -> {
            new ClientFrame().setVisible(true);
            dispose();
        });

        adminBtn.addActionListener(e -> {
            String pass = JOptionPane.showInputDialog(this, "Въведете администраторска парола:", "Админ вход", JOptionPane.QUESTION_MESSAGE);
            if ("admin123".equals(pass)) {
                new AdminFrame().setVisible(true);
                dispose();
            } else if (pass != null) {
                JOptionPane.showMessageDialog(this, "Грешна парола!", "Грешка", JOptionPane.ERROR_MESSAGE);
            }
        });

        centerPanel.add(clientBtn);
        centerPanel.add(adminBtn);
        add(centerPanel, BorderLayout.CENTER);
    }
}
