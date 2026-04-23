package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
	
	private static final String URL = "jdbc:postgresql://localhost:5432/Guitars";
    private static final String USER = "postgres";
    private static final String PASSWORD = "password";

    public static Connection connect() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to PostgreSQL.");
            return conn;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

}
