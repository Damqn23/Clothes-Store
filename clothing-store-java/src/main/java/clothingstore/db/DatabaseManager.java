package clothingstore.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:store.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {
        String createProducts = """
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

        String createOrders = """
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

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createProducts);
            stmt.execute(createOrders);

            var rs = stmt.executeQuery("SELECT COUNT(*) AS cnt FROM products");
            if (rs.next() && rs.getInt("cnt") == 0) {
                stmt.executeUpdate("""
                    INSERT INTO products (name, category, size, color, price, stock, image_path) VALUES
                    ('Худи Oversized', 'Горнища', 'L', 'Черен', 45.00, 12, '/images/hoodie.png'),
                    ('Дънки Slim Fit', 'Панталони', 'M', 'Тъмносин', 62.50, 8, '/images/jeans.png'),
                    ('Зимно яке Puffer', 'Якета', 'XL', 'Маслинен', 110.00, 5, '/images/jacket.png'),
                    ('Тениска Heavy Cotton', 'Тениски', 'M', 'Бял', 24.00, 20, '/images/shirt.png');
                    """);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при инициализация на базата: " + e.getMessage(), e);
        }
    }
}
