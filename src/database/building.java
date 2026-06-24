package database;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class building extends database {
	
	public int building_id;  // PRIMARY KEY 
	public String buiding_name;
	public String building_type; // under types
	
	public static String type[] = {"Storage", "Lecture Hall", "Labortory", "Office", "Leisure site", "Library", "Others"};
	
	public building(int building_id) {
		this.building_id = building_id;
		
		try {
			Connection conn = connect();
			// Your SQL query to retrieve building information based on building_id
			String sql = "SELECT * FROM buildings WHERE building_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, building_id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				this.buiding_name = rs.getString("building_name");
				this.building_type = rs.getString("building_type");
			} else {
				System.out.println("Building not found with ID: " + building_id);
			}
			
			rs.close();
			stmt.close();	
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
	public building(String building_name, String building_type) {
		this.building_id = 0;
		this.buiding_name = building_name;
		this.building_type = building_type;
	}
	
	public boolean add_buildings() {
		try {
			if (this.building_type.equals(type[0]) || this.building_type.equals(type[1]) || this.building_type.equals(type[2]) || this.building_type.equals(type[3]) || this.building_type.equals(type[4]) || this.building_type.equals(type[5])) {
				Connection conn = connect();
				// Your SQL query to insert new building
				String sql = "INSERT INTO buildings (building_id, building_name, building_type) VALUES ((SELECT COALESCE(MAX(building_id), 2000) + 1 FROM buildings), ?, ?)";
				String building_name = this.buiding_name;
				String building_type = this.building_type;
				PreparedStatement stmt = conn.prepareStatement(sql);	
				stmt.setString(1, building_name.trim());
				stmt.setString(2, building_type.trim());	
				stmt.executeUpdate();
				
				
				String sql2 = "SELECT MAX(building_id) AS max_id FROM buildings";	
				PreparedStatement stmt2 = conn.prepareStatement(sql2);
				var rs = stmt2.executeQuery();
				if (rs.next()) {
					this.building_id = rs.getInt("max_id");
				}
				
				return true;
			}
			else {
				return false; // Invalid building type
			}
		}
		catch (Exception e) {
			System.out.println(e.getMessage());
			return false; // Error occurred while adding building
		}
		
	}
	
	public boolean edit_building() {
		int numrows;
		try {
			Connection conn = connect();
			// Your SQL query to update the building
			String sql = "UPDATE buildings SET building_name = ?, building_type = ? WHERE building_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setString(1, this.buiding_name.trim());
			stmt.setString(2, this.building_type.trim());
			stmt.setInt(3, this.building_id);
			
			numrows = stmt.executeUpdate();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false; // Error occurred while editing building
		}
		return numrows > 0; // Building edited successfully
	}
	
	public boolean delete_building() {
		try {
			Connection conn = connect();
			// Your SQL query to delete the building
			String sql = "DELETE FROM buildings WHERE building_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.building_id);
			
			stmt.executeUpdate();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
		return true; // Building deleted successfully
	}

	public static int get_building_count() {
		try {
			Connection conn = connect();
			// Your SQL query to count the number of buildings
			String sql = "SELECT COUNT(*) AS building_count FROM buildings";
			PreparedStatement stmt = conn.prepareStatement(sql);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("building_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}
	
}
