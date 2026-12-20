package clothingstore.repository;

import clothingstore.db.DatabaseManager;
import clothingstore.model.ClothingItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClothingRepository {

    public List<ClothingItem> findAll() {
        String sql = "SELECT * FROM products ORDER BY id DESC";
        List<ClothingItem> items = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                items.add(mapRow(resultSet));
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Грешка при четене на артикули", exception);
        }
        return items;
    }

    public List<ClothingItem> searchByNameOrCategory(String searchText) {
        String sql = "SELECT * FROM products WHERE name LIKE ? OR category LIKE ? ORDER BY name";
        List<ClothingItem> items = new ArrayList<>();
        String searchPattern = "%" + searchText.trim() + "%";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    items.add(mapRow(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Грешка при търсене на артикули", exception);
        }
        return items;
    }

    public void insert(ClothingItem item) {
        String sql = """
            INSERT INTO products (name, category, size, color, price, stock, image_path)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getName());
            statement.setString(2, item.getCategory());
            statement.setString(3, item.getSize());
            statement.setString(4, item.getColor());
            statement.setDouble(5, item.getPrice());
            statement.setInt(6, item.getStock());
            statement.setString(7, item.getImagePath());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Грешка при добавяне на артикул", exception);
        }
    }

    public void update(ClothingItem item) {
        String sql = """
            UPDATE products
            SET name = ?, category = ?, size = ?, color = ?, price = ?, stock = ?, image_path = ?
            WHERE id = ?
            """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getName());
            statement.setString(2, item.getCategory());
            statement.setString(3, item.getSize());
            statement.setString(4, item.getColor());
            statement.setDouble(5, item.getPrice());
            statement.setInt(6, item.getStock());
            statement.setString(7, item.getImagePath());
            statement.setInt(8, item.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Грешка при обновяване на артикул", exception);
        }
    }

    public void decreaseStock(Connection connection, int productId, int quantity) throws SQLException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количеството трябва да е положително.");
        }
        String sql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Артикулът липсва или няма достатъчна наличност: #" + productId);
            }
        }
    }

    public ClothingItem findById(Connection connection, int productId) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalStateException("Артикулът не съществува: #" + productId);
                }
                return mapRow(resultSet);
            }
        }
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Неуспешно изтриване. Проверете дали артикулът има записани поръчки.", exception);
        }
    }

    private ClothingItem mapRow(ResultSet resultSet) throws SQLException {
        return new ClothingItem(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("category"),
                resultSet.getString("size"),
                resultSet.getString("color"),
                resultSet.getDouble("price"),
                resultSet.getInt("stock"),
                resultSet.getString("image_path")
        );
    }
}
