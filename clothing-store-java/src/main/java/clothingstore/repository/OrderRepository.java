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
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, customerName);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            ps.setDouble(4, totalPrice);
            ps.setString(5, timestamp);
            ps.executeUpdate();
        }
    }
}
