package clothingstore.ui;

import clothingstore.model.ClothingItem;
import clothingstore.repository.ClothingRepository;
import clothingstore.service.OrderService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ClientFrame extends JFrame {
    private final ClothingRepository clothingRepo = new ClothingRepository();
    private final OrderService orderService = new OrderService();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = new JTextField(20);
    private final JLabel imageLabel = new JLabel("Изберете артикул", SwingConstants.CENTER);
    private final JLabel detailsLabel = new JLabel(" ", SwingConstants.CENTER);
    private List<ClothingItem> currentItems = new ArrayList<>();

    public ClientFrame() {
        setTitle("Онлайн магазин за дрехи — Клиентски каталог");
        setSize(950, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 248, 250));
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(new Color(36, 99, 160));

        JLabel searchLabel = new JLabel("Търси (име/категория):");
        searchLabel.setForeground(Color.WHITE);
        JButton searchBtn = new JButton("Търси");
        JButton clearBtn = new JButton("Покажи всички");
        JButton logoutBtn = new JButton("Назад към вход");

        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(clearBtn);
        topPanel.add(Box.createHorizontalStrut(120));
        topPanel.add(logoutBtn);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Име", "Категория", "Размер", "Цвят", "Цена (€)", "Наличност"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionBackground(new Color(220, 234, 248));
        table.setSelectionForeground(new Color(44, 62, 80));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setPreferredSize(new Dimension(260, 0));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        imageLabel.setPreferredSize(new Dimension(220, 220));
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JButton orderBtn = new JButton("Поръчай избрания");
        orderBtn.setBackground(new Color(32, 128, 72));
        orderBtn.setForeground(Color.WHITE);
        orderBtn.setFocusPainted(false);

        JPanel southRight = new JPanel(new BorderLayout(5, 10));
        southRight.setBackground(Color.WHITE);
        southRight.add(detailsLabel, BorderLayout.NORTH);
        southRight.add(orderBtn, BorderLayout.SOUTH);

        rightPanel.add(imageLabel, BorderLayout.CENTER);
        rightPanel.add(southRight, BorderLayout.SOUTH);
        add(rightPanel, BorderLayout.EAST);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updatePreview();
            }
        });

        searchBtn.addActionListener(e -> loadItems(clothingRepo.searchByNameOrCategory(searchField.getText())));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadItems(clothingRepo.findAll());
        });
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        orderBtn.addActionListener(e -> placeOrder());

        loadItems(clothingRepo.findAll());
    }

    private void loadItems(List<ClothingItem> items) {
        currentItems = items;
        tableModel.setRowCount(0);
        for (ClothingItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getId(), item.getName(), item.getCategory(),
                    item.getSize(), item.getColor(),
                    String.format("%.2f", item.getPrice()), item.getStock()
            });
        }
        updatePreview();
    }

    private void updatePreview() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentItems.size()) {
            imageLabel.setIcon(null);
            imageLabel.setText("Изберете артикул");
            detailsLabel.setText(" ");
            return;
        }

        ClothingItem item = currentItems.get(row);
        detailsLabel.setText("<html><center><b>" + item.getName() + "</b><br>"
                + item.getPrice() + " € | Налично: " + item.getStock() + " бр.</center></html>");

        URL imgUrl = getClass().getResource(item.getImagePath());
        if (imgUrl != null) {
            ImageIcon icon = new ImageIcon(imgUrl);
            Image scaled = icon.getImage().getScaledInstance(210, 210, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaled));
            imageLabel.setText("");
        } else {
            imageLabel.setIcon(null);
            imageLabel.setText("Няма снимка: " + item.getImagePath());
        }
    }

    private void placeOrder() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Моля, изберете артикул от таблицата.");
            return;
        }
        ClothingItem item = currentItems.get(row);
        String customer = JOptionPane.showInputDialog(this, "Вашето име:", "Поръчка", JOptionPane.PLAIN_MESSAGE);
        if (customer == null || customer.trim().isEmpty()) return;

        String qtyText = JOptionPane.showInputDialog(this, "Количество (налично " + item.getStock() + "):", "1");
        if (qtyText == null) return;

        try {
            int qty = Integer.parseInt(qtyText.trim());
            double total = orderService.placeOrder(customer, item.getId(), qty);

            JOptionPane.showMessageDialog(this, String.format("Поръчката е приета! Обща сума: %.2f €", total));
            loadItems(clothingRepo.findAll());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Грешка: " + ex.getMessage(), "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }
}
