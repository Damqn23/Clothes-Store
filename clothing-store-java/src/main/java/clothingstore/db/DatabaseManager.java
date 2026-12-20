package clothingstore.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseManager {
    private static final String DATABASE_URL = "jdbc:sqlite:store.db";

    public static Connection getConnection() throws SQLException {
        Properties properties = new Properties();
        properties.setProperty("foreign_keys", "true");
        return DriverManager.getConnection(DATABASE_URL, properties);
    }

    public static void initializeDatabase() {
        String createProductsTableSql = """
            CREATE TABLE IF NOT EXISTS products (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                size TEXT NOT NULL,
                color TEXT NOT NULL,
                price REAL NOT NULL,
                stock INTEGER NOT NULL,
                image_path TEXT NOT NULL
            );
            """;

        String createOrdersTableSql = """
            CREATE TABLE IF NOT EXISTS orders (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                customer_name TEXT NOT NULL,
                product_id INTEGER NOT NULL,
                quantity INTEGER NOT NULL,
                total_price REAL NOT NULL,
                created_at TEXT NOT NULL,
                FOREIGN KEY (product_id) REFERENCES products(id)
            );
            """;

        String insertSampleProductsSql = """
            INSERT INTO products (name, category, size, color, price, stock, image_path) VALUES
            ('Худи Oversized', 'Горнища', 'L', 'Черен', 45.00, 12, '/images/hoodie.png'),
            ('Дънки Slim Fit', 'Панталони', 'M', 'Тъмносин', 62.50, 8, '/images/jeans.png'),
            ('Зимно яке Puffer', 'Якета', 'XL', 'Маслинен', 110.00, 5, '/images/jacket.png'),
            ('Тениска Heavy Cotton', 'Тениски', 'M', 'Бял', 24.00, 20, '/images/shirt.png');
            """;

        String countProductsSql = "SELECT COUNT(*) AS product_count FROM products";

        try (Connection connection = getConnection()) {
            try (PreparedStatement createProductsStatement = connection.prepareStatement(createProductsTableSql)) {
                createProductsStatement.executeUpdate();
            }
            try (PreparedStatement createOrdersStatement = connection.prepareStatement(createOrdersTableSql)) {
                createOrdersStatement.executeUpdate();
            }
            try (PreparedStatement countProductsStatement = connection.prepareStatement(countProductsSql);
                 ResultSet resultSet = countProductsStatement.executeQuery()) {
                if (resultSet.next() && resultSet.getInt("product_count") == 0) {
                    try (PreparedStatement insertProductsStatement = connection.prepareStatement(insertSampleProductsSql)) {
                        insertProductsStatement.executeUpdate();
                    }
                }
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Грешка при инициализация на базата: " + exception.getMessage(), exception);
        }
    }
}
