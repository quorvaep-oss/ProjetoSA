package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class JDBConnection {
	static final String DB_URL = "jdbc:mysql://localhost/wegSA";
	static final String user = "root";
	static final String password = "admin12345";
	
	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(DB_URL, user, password);
	}
	
		
}
	
	
