package clothingstore.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderRepository {

    public void createOrder(Connection connection, String customerName, int productId,
                            int quantity, double totalPrice) throws SQLException {
        String sql = """
            INSERT INTO orders (customer_name, product_id, quantity, total_price, created_at)
            VALUES (?, ?, ?, ?, ?)
            """;
        String createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customerName);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);
            statement.setDouble(4, totalPrice);
            statement.setString(5, createdAt);
            statement.executeUpdate();
        }
    }
}
