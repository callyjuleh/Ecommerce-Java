package src.db; // Package declaration

import java.sql.*; // Import JDBC classes: Connection, DriverManager, PreparedStatement, ResultSet, etc.

public class DatabaseConnection { // Class that handles database connections
    private static final String URL = "jdbc:mysql://localhost:3306/ecommerce_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
