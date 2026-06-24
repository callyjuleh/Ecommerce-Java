package src.dao;

import src.model.SaleItem;
import src.db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleItemDAO {

    private SaleItem mapSaleItem(ResultSet rs) throws SQLException {
        return new SaleItem(
                rs.getInt("id"),
                rs.getInt("sale_id"),
                rs.getInt("user_id"),
                rs.getInt("product_id"),
                rs.getDouble("price"),
                rs.getDouble("subtotal"));
    }

    public List<SaleItem> getAllSaleItems() {
        List<SaleItem> list = new ArrayList<>();
        String sql = "SELECT * FROM sale_items";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(mapSaleItem(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public SaleItem getSaleItemById(int id) {
        String sql = "SELECT * FROM sale_items WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapSaleItem(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addSaleItem(SaleItem item) {

        String sql = "INSERT INTO sale_items " +
                "(sale_id, user_id, product_id, price, subtotal) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, item.getSaleId());
            ps.setInt(2, item.getUserId());
            ps.setInt(3, item.getProductId());
            ps.setDouble(4, item.getPrice());
            ps.setDouble(5, item.getSubtotal());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateSaleItem(SaleItem s) {
        String sql = "UPDATE sale_items SET sale_id=?, user_id=?, product_id=?, price=?, subtotal=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getSaleId());
            ps.setInt(2, s.getUserId());
            ps.setInt(3, s.getProductId());
            ps.setDouble(4, s.getPrice());
            ps.setDouble(5, s.getSubtotal());
            ps.setInt(6, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteSaleItem(int id) {
        String sql = "DELETE FROM sale_items WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<SaleItem> getSaleItemsBySaleId(int saleId) {
        List<SaleItem> list = new ArrayList<>();
        String sql = "SELECT * FROM sale_items WHERE sale_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, saleId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapSaleItem(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}