package clothingstore.ui;

import clothingstore.model.ClothingItem;
import clothingstore.repository.ClothingRepository;
import clothingstore.service.CsvService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AdminFrame extends JFrame {
    private final ClothingRepository repo = new ClothingRepository();
    private final CsvService csvService = new CsvService();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField nameField = new JTextField(12);
    private final JTextField categoryField = new JTextField(10);
    private final JTextField sizeField = new JTextField(5);
    private final JTextField colorField = new JTextField(8);
    private final JTextField priceField = new JTextField(6);
    private final JTextField stockField = new JTextField(5);
    private final JTextField imageField = new JTextField("/images/hoodie.png", 14);
    private final JProgressBar progressBar = new JProgressBar(0, 100);

    private List<ClothingItem> currentItems = new ArrayList<>();
    private Integer selectedId = null;

    public AdminFrame() {
        setTitle("Администраторски панел — Управление на склад");
        setSize(1020, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(44, 62, 80));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("АДМИН ПАНЕЛ — Дрехи и наличности");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JButton backBtn = new JButton("Назад към вход");
        backBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        topBar.add(title, BorderLayout.WEST);
        topBar.add(backBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Име", "Категория", "Размер", "Цвят", "Цена", "Наличност", "Снимка"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.setSelectionBackground(new Color(220, 234, 248));
        table.setSelectionForeground(new Color(44, 62, 80));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(0, 4, 8, 6));
        formPanel.add(new JLabel("Име:")); formPanel.add(nameField);
        formPanel.add(new JLabel("Категория:")); formPanel.add(categoryField);
        formPanel.add(new JLabel("Размер:")); formPanel.add(sizeField);
        formPanel.add(new JLabel("Цвят:")); formPanel.add(colorField);
        formPanel.add(new JLabel("Цена:")); formPanel.add(priceField);
        formPanel.add(new JLabel("Брой:")); formPanel.add(stockField);
        formPanel.add(new JLabel("Снимка:")); formPanel.add(imageField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton addBtn = new JButton("Добави");
        JButton updateBtn = new JButton("Обнови");
        JButton deleteBtn = new JButton("Изтрий");
        JButton exportBtn = new JButton("Експорт в CSV (SwingWorker)");

        addBtn.setBackground(new Color(32, 128, 72));
        addBtn.setForeground(Color.WHITE);
        updateBtn.setBackground(new Color(36, 99, 160));
        updateBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(new Color(176, 49, 49));
        deleteBtn.setForeground(Color.WHITE);

        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(220, 24));

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(exportBtn);
        btnPanel.add(progressBar);

        bottomPanel.add(formPanel, BorderLayout.NORTH);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelection();
        });
        addBtn.addActionListener(e -> addItem());
        updateBtn.addActionListener(e -> updateItem());
        deleteBtn.addActionListener(e -> deleteItem());
        exportBtn.addActionListener(e -> exportCsvAsync());

        refreshTable();
    }

    private void refreshTable() {
        currentItems = repo.findAll();
        tableModel.setRowCount(0);
        for (ClothingItem i : currentItems) {
            tableModel.addRow(new Object[]{i.getId(), i.getName(), i.getCategory(), i.getSize(), i.getColor(), i.getPrice(), i.getStock(), i.getImagePath()});
        }
        selectedId = null;
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentItems.size()) return;
        ClothingItem i = currentItems.get(row);
        selectedId = i.getId();
        nameField.setText(i.getName());
        categoryField.setText(i.getCategory());
        sizeField.setText(i.getSize());
        colorField.setText(i.getColor());
        priceField.setText(String.valueOf(i.getPrice()));
        stockField.setText(String.valueOf(i.getStock()));
        imageField.setText(i.getImagePath());
    }

    private void addItem() {
        try {
            repo.insert(readItemFromForm(0));
            refreshTable();
            JOptionPane.showMessageDialog(this, "Артикулът е добавен.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Грешни данни: " + ex.getMessage());
        }
    }

    private void updateItem() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Изберете ред за редакция.");
            return;
        }
        try {
            repo.update(readItemFromForm(selectedId));
            refreshTable();
            JOptionPane.showMessageDialog(this, "Артикулът е обновен.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Грешка: " + ex.getMessage());
        }
    }

    private void deleteItem() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Изберете ред за изтриване.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Сигурни ли сте?", "Потвърждение", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                repo.deleteById(selectedId);
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Грешка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private ClothingItem readItemFromForm(int id) {
        if (nameField.getText().trim().isEmpty() || categoryField.getText().trim().isEmpty()
                || sizeField.getText().trim().isEmpty() || colorField.getText().trim().isEmpty()
                || imageField.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Попълнете всички полета.");
        }

        double price = Double.parseDouble(priceField.getText().trim());
        int stock = Integer.parseInt(stockField.getText().trim());

        if (!Double.isFinite(price) || price < 0 || stock < 0) {
            throw new IllegalArgumentException("Цената и наличността трябва да са нула или повече.");
        }

        return new ClothingItem(
                id,
                nameField.getText().trim(),
                categoryField.getText().trim(),
                sizeField.getText().trim(),
                colorField.getText().trim(),
                price,
                stock,
                imageField.getText().trim()
        );
    }

    private void exportCsvAsync() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("products_export.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();

        progressBar.setValue(0);
        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                publish(25);
                Thread.sleep(250);
                publish(60);
                csvService.exportProductsToCsv(currentItems, file);
                Thread.sleep(250);
                publish(100);
                return null;
            }

            @Override
            protected void process(List<Integer> chunks) {
                progressBar.setValue(chunks.get(chunks.size() - 1));
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(AdminFrame.this, "Успешен експорт в: " + file.getName());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AdminFrame.this, "Грешка при експорт: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }
}
