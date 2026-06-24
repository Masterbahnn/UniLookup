package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class access_level extends database{
	public int level;
	public String description;
	
	
	public access_level(int level){
		// Load access levels from the database (not implemented here)
		try {
			Connection conn = connect();
			String sql = "SELECT * FROM access_level WHERE level = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, level);
			ResultSet rs = stmt.executeQuery();
			
			if(rs.next()) {
				this.level = rs.getInt("level");
				this.description = rs.getString("level_desc");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
