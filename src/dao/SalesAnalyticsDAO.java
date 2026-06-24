package src.dao;

import src.db.DatabaseConnection;
import src.model.Productsalessummary;
import src.model.Salerecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SalesAnalyticsDAO
 *
 * CONNECTED TO REAL DATABASE
 */
public class SalesAnalyticsDAO {

    // =============================================
    // PERIOD FILTER
    // =============================================
    private String periodFilter(String period) {

        switch (period) {

            case "Daily":
                return "DATE(o.datetime) = CURDATE()";

            case "Monthly":
                return "DATE_FORMAT(o.datetime,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m')";

            case "Annual":
                return "YEAR(o.datetime) = YEAR(NOW())";

            default:
                return "1=1";
        }
    }

    private String periodFilterNoAlias(String period) {

        switch (period) {

            case "Daily":
                return "DATE(datetime) = CURDATE()";

            case "Monthly":
                return "DATE_FORMAT(datetime,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m')";

            case "Annual":
                return "YEAR(datetime) = YEAR(NOW())";

            default:
                return "1=1";
        }
    }

    // =============================================
    // TOTAL SALES
    // =============================================
    public double getTotalSales(String period) {

        String sql = "SELECT COALESCE(SUM(total),0) " +
                "FROM orders " +
                "WHERE " + periodFilterNoAlias(period);

        try (
                Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // =============================================
    // TOTAL PRODUCTS SOLD
    // =============================================
    public int getTotalProductsSold(String period) {

        String sql = "SELECT COUNT(si.id) " +
                "FROM sale_items si " +
                "JOIN orders o ON si.sale_id = o.id " +
                "WHERE " + periodFilter(period);

        try (
                Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // =============================================
    // TOTAL CUSTOMERS
    // =============================================
    public int getTotalCustomers(String period) {

        String sql = "SELECT COUNT(DISTINCT user_id) " +
                "FROM orders " +
                "WHERE " + periodFilterNoAlias(period);

        try (
                Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // =============================================
    // TOP PRODUCT
    // =============================================
    public String[] getTopProduct(String period) {

        String sql = "SELECT p.name, SUM(si.subtotal) AS revenue " +
                "FROM sale_items si " +
                "JOIN orders o ON si.sale_id = o.id " +
                "JOIN products p ON si.product_id = p.id " +
                "WHERE " + periodFilter(period) + " " +
                "GROUP BY p.id, p.name " +
                "ORDER BY revenue DESC " +
                "LIMIT 1";

        try (
                Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {

                return new String[] {
                        rs.getString("name"),
                        String.valueOf(rs.getDouble("revenue"))
                };
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // =============================================
    // LEAST PRODUCT
    // =============================================
    public String[] getLeastProduct(String period) {

        String sql = "SELECT p.name, SUM(si.subtotal) AS revenue " +
                "FROM sale_items si " +
                "JOIN orders o ON si.sale_id = o.id " +
                "JOIN products p ON si.product_id = p.id " +
                "WHERE " + periodFilter(period) + " " +
                "GROUP BY p.id, p.name " +
                "ORDER BY revenue ASC " +
                "LIMIT 1";

        try (
                Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {

                return new String[] {
                        rs.getString("name"),
                        String.valueOf(rs.getDouble("revenue"))
                };
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // =============================================
    // PRODUCT SALES SUMMARY
    // =============================================
    public List<Productsalessummary> getProductSalesSummaries(String period) {

        List<Productsalessummary> list = new ArrayList<>();

        String sql = "SELECT " +
                "p.id AS product_id, " +
                "p.name AS product_name, " +
                "COUNT(DISTINCT si.user_id) AS num_customers, " +
                "SUM(si.subtotal) AS cumulative_sales, " +
                "SUM(si.subtotal) / NULLIF(COUNT(DISTINCT si.user_id),0) AS avg_sales " +
                "FROM sale_items si " +
                "JOIN orders o ON si.sale_id = o.id " +
                "JOIN products p ON si.product_id = p.id " +
                "WHERE " + periodFilter(period) + " " +
                "GROUP BY p.id, p.name " +
                "ORDER BY cumulative_sales DESC";

        try (
                Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Productsalessummary s = new Productsalessummary(
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getInt("num_customers"),
                        rs.getDouble("cumulative_sales"),
                        rs.getDouble("avg_sales"));

                list.add(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // =============================================
    // SALE RECORDS
    // =============================================
    public List<Salerecord> getSaleRecords(String period) {

        List<Salerecord> list = new ArrayList<>();

        String sql = "SELECT " +
                "si.id, " +
                "o.id AS order_id, " +
                "o.transaction_number, " +
                "si.user_id, " +
                "p.id AS product_id, " +
                "p.name AS product_name, " +
                "c.name AS category_name, " +
                "b.name AS brand_name, " +
                "si.price AS unit_price, " +
                "si.subtotal, " +
                "o.datetime " +
                "FROM sale_items si " +
                "JOIN orders o ON si.sale_id = o.id " +
                "JOIN products p ON si.product_id = p.id " +
                "JOIN categories c ON p.category_id = c.id " +
                "JOIN brands b ON p.brand_id = b.id " +
                "WHERE " + periodFilter(period) + " " +
                "ORDER BY o.datetime DESC";

        try (
                Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Salerecord r = new Salerecord();

                r.setId(rs.getInt("id"));
                r.setOrderId(rs.getInt("order_id"));
                r.setTransactionNumber(rs.getString("transaction_number"));
                r.setUserId(rs.getInt("user_id"));
                r.setProductId(rs.getInt("product_id"));
                r.setProductName(rs.getString("product_name"));
                r.setCategoryName(rs.getString("category_name"));
                r.setBrandName(rs.getString("brand_name"));
                r.setUnitPrice(rs.getDouble("unit_price"));
                r.setSubtotal(rs.getDouble("subtotal"));
                r.setDatetime(rs.getString("datetime"));

                list.add(r);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // =============================================
    // UPDATE TRANSACTION
    // =============================================
    public boolean updateSaleSubtotal(int saleItemId, double newSubtotal) {

        String sql = "UPDATE sale_items " +
                "SET subtotal = ? " +
                "WHERE id = ?";

        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, newSubtotal);
            ps.setInt(2, saleItemId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // =============================================
    // DELETE TRANSACTION
    // =============================================
    public boolean deleteTransaction(int saleItemId) {

        Connection conn = null;

        try {

            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // =====================================
            // GET ORDER ID FIRST
            // =====================================
            int orderId = -1;

            String getOrderSql = "SELECT sale_id FROM sale_items WHERE id = ?";

            try (PreparedStatement ps = conn.prepareStatement(getOrderSql)) {

                ps.setInt(1, saleItemId);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    orderId = rs.getInt("sale_id");
                }
            }

            // =====================================
            // DELETE SALE ITEM
            // =====================================
            String deleteSaleItemSql = "DELETE FROM sale_items WHERE id = ?";

            try (PreparedStatement ps = conn.prepareStatement(deleteSaleItemSql)) {

                ps.setInt(1, saleItemId);
                ps.executeUpdate();
            }

            // =====================================
            // DELETE ORDER
            // =====================================
            if (orderId != -1) {

                String deleteOrderSql = "DELETE FROM orders WHERE id = ?";

                try (PreparedStatement ps = conn.prepareStatement(deleteOrderSql)) {

                    ps.setInt(1, orderId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (Exception e) {

            e.printStackTrace();

            try {

                if (conn != null) {
                    conn.rollback();
                }

            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }

        return false;
    }

    // =============================================
    // DAILY SALES CHART
    // =============================================
    public List<Object[]> getDailySalesForMonth() {

        List<Object[]> data = new ArrayList<>();

        String sql = "SELECT DATE(datetime) AS day, SUM(total) AS total " +
                "FROM orders " +
                "WHERE DATE_FORMAT(datetime,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m') " +
                "GROUP BY DATE(datetime) " +
                "ORDER BY day";

        try (
                Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                data.add(new Object[] {
                        rs.getString("day"),
                        rs.getDouble("total")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return data;
    }

    // =============================================
    // MONTHLY SALES CHART
    // =============================================
    public List<Object[]> getMonthlySalesForYear() {

        List<Object[]> data = new ArrayList<>();

        String sql = "SELECT " +
                "DATE_FORMAT(datetime,'%b') AS month_label, " +
                "DATE_FORMAT(datetime,'%Y-%m') AS month_sort, " +
                "SUM(total) AS total " +
                "FROM orders " +
                "WHERE YEAR(datetime) = YEAR(NOW()) " +
                "GROUP BY month_sort, month_label " +
                "ORDER BY month_sort";

        try (
                Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                data.add(new Object[] {
                        rs.getString("month_label"),
                        rs.getDouble("total")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return data;
    }
}