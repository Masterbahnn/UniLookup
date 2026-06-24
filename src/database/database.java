package database;

import java.sql.Connection;
import java.sql.DriverManager;

public class database {
	
	// Your 3 key details:
    private static final String URL      = "jdbc:postgresql://localhost:5432/Inventory_DB"; // your pg url
    private static final String USERNAME = "postgres";   // your pg username
    private static final String PASSWORD = "admin123"; // your pg password
    
   
    private static Connection sharedConn = null; // ✅ single shared connection

    public static Connection connect() {
        try {
            // ✅ reuse if still open
            if (sharedConn != null && !sharedConn.isClosed()) {
                return sharedConn;
            }

            sharedConn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("Connected to PostgreSQL!");
            return sharedConn;

        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        connect(); // test it
    }
    
    
    
	
}
