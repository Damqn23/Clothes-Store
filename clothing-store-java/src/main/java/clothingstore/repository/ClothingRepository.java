package clothingstore.repository;

import clothingstore.db.DatabaseManager;
import clothingstore.model.ClothingItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClothingRepository {

    public List<ClothingItem> findAll() {
        String sql = "SELECT * FROM products ORDER BY id DESC";
        List<ClothingItem> result = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при четене на артикули", e);
        }
        return result;
    }

    public List<ClothingItem> searchByNameOrCategory(String query) {
        String sql = "SELECT * FROM products WHERE name LIKE ? OR category LIKE ? ORDER BY name";
        List<ClothingItem> result = new ArrayList<>();
        String pattern = "%" + query.trim() + "%";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при търсене на артикули", e);
        }
        return result;
    }

    public void insert(ClothingItem item) {
        String sql = """
            INSERT INTO products (name, category, size, color, price, stock, image_path)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setString(3, item.getSize());
            ps.setString(4, item.getColor());
            ps.setDouble(5, item.getPrice());
            ps.setInt(6, item.getStock());
            ps.setString(7, item.getImagePath());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при добавяне на артикул", e);
        }
    }

    public void update(ClothingItem item) {
        String sql = """
            UPDATE products
            SET name = ?, category = ?, size = ?, color = ?, price = ?, stock = ?, image_path = ?
            WHERE id = ?
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setString(3, item.getSize());
            ps.setString(4, item.getColor());
            ps.setDouble(5, item.getPrice());
            ps.setInt(6, item.getStock());
            ps.setString(7, item.getImagePath());
            ps.setInt(8, item.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при обновяване на артикул", e);
        }
    }

    public void decreaseStock(Connection connection, int productId, int quantity) throws SQLException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количеството трябва да е положително.");
        }
        String sql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Артикулът липсва или няма достатъчна наличност: #" + productId);
            }
        }
    }

    public ClothingItem findById(Connection connection, int productId) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("Артикулът не съществува: #" + productId);
                }
                return mapRow(rs);
            }
        }
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при изтриване на артикул", e);
        }
    }

    private ClothingItem mapRow(ResultSet rs) throws SQLException {
        return new ClothingItem(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getString("size"),
                rs.getString("color"),
                rs.getDouble("price"),
                rs.getInt("stock"),
                rs.getString("image_path")
        );
    }
}
