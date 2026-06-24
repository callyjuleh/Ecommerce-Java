package src.dao;

import src.model.Order;
import src.db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    private Order mapOrder(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("id"),
                rs.getString("transaction_number"),
                rs.getInt("user_id"),
                rs.getString("datetime"),
                rs.getDouble("subtotal"),
                rs.getDouble("tax"),
                rs.getDouble("total"));
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(mapOrder(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Order getOrderById(int id) {
        String sql = "SELECT * FROM orders WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapOrder(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int addOrder(Order order) {

        int generatedId = -1;

        String sql = "INSERT INTO orders " +
                "(transaction_number, user_id, datetime, subtotal, tax, total) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, order.getTransactionNumber());
            ps.setInt(2, order.getUserId());
            ps.setString(3, order.getDatetime());
            ps.setDouble(4, order.getSubtotal());
            ps.setDouble(5, order.getTax());
            ps.setDouble(6, order.getTotal());

            int rows = ps.executeUpdate();

            if (rows > 0) {

                ResultSet rs = ps.getGeneratedKeys();

                if (rs.next()) {
                    generatedId = rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return generatedId;
    }

    public boolean updateOrder(Order o) {
        String sql = "UPDATE orders SET transaction_number=?, user_id=?, datetime=?, subtotal=?, tax=?, total=? " +
                "WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, o.getTransactionNumber());
            ps.setInt(2, o.getUserId());
            ps.setString(3, o.getDatetime());
            ps.setDouble(4, o.getSubtotal());
            ps.setDouble(5, o.getTax());
            ps.setDouble(6, o.getTotal());
            ps.setInt(7, o.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteOrder(int id) {
        String sql = "DELETE FROM orders WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Order> getOrdersByUserId(int userId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapOrder(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Order getLastInsertedOrder() {

        String sql = "SELECT * FROM orders " +
                "ORDER BY id DESC LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();

                PreparedStatement ps = conn.prepareStatement(sql);

                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                Order order = new Order();

                order.setId(rs.getInt("id"));
                order.setTransactionNumber(
                        rs.getString("transaction_number"));

                return order;
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }
}
