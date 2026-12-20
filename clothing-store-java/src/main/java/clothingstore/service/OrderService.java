package clothingstore.service;

import clothingstore.db.DatabaseManager;
import clothingstore.model.ClothingItem;
import clothingstore.repository.ClothingRepository;
import clothingstore.repository.OrderRepository;

import java.sql.Connection;
import java.sql.SQLException;

public class OrderService {
    private final ClothingRepository clothingRepository = new ClothingRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    public double placeOrder(String customerName, int productId, int quantity) throws SQLException {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Въведете име на клиент.");
        }
        if (productId <= 0 || quantity <= 0) {
            throw new IllegalArgumentException("Невалиден артикул или количество.");
        }

        try (Connection connection = DatabaseManager.getConnection()) {
            connection.setAutoCommit(false);
            try {
                clothingRepository.decreaseStock(connection, productId, quantity);
                ClothingItem item = clothingRepository.findById(connection, productId);
                double totalPrice = quantity * item.getPrice();
                if (!Double.isFinite(totalPrice) || totalPrice < 0) {
                    throw new IllegalStateException("Невалидна цена на артикула.");
                }
                orderRepository.createOrder(connection, customerName.trim(), productId, quantity, totalPrice);
                connection.commit();
                return totalPrice;
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            }
        }
    }
}
