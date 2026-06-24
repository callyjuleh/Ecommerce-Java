package src.dao;

import src.model.Brand;
import src.db.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BrandDAO {
    public List<Brand> getAllBrands() {
        List<Brand> list = new ArrayList<>();
        String sql = "SELECT * FROM brands";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while(rs.next()) list.add(new Brand(rs.getInt("id"), rs.getString("name"), rs.getString("description")));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Brand getBrandById(int id) {
        String sql = "SELECT * FROM brands WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) return new Brand(rs.getInt("id"), rs.getString("name"), rs.getString("description"));
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public Brand getBrandByName(String name) {
        String sql = "SELECT * FROM brands WHERE name=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) return new Brand(rs.getInt("id"), rs.getString("name"), rs.getString("description"));
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean addBrand(Brand b) {
        String sql = "INSERT INTO brands(name, description) VALUES(?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getName());
            ps.setString(2, b.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ===== Update product =====
    public boolean updateBrand(Brand b) {
        String sql = "UPDATE brands SET name=?, description=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, b.getName());
            ps.setString(2, b.getDescription());
            ps.setInt(3, b.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== Delete product =====
    public boolean deleteBrand(int id) {
        String sql = "DELETE FROM brands WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
