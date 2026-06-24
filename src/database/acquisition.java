package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;

public class acquisition extends database{
	public int acquisition_id; // PRIMARY KEY NOT NULL,
	public int account_id; // FOREIGN KEY = account
	public int asset_id; //FOREIGN KEY = asset_info 
	public int building_id; // FOREIGN KEY = buildings 
	public LocalDateTime acquision_date; // TIMESTAMP NOT NULL
	
	public account acc;
	public asset asset;
	public building building;
	
	public acquisition(int acquisition_id){
		this.acquisition_id = acquisition_id;
		
		try {
			Connection conn = connect();
			// Your SQL query to retrieve acquisition information based on acquisition_id
			String sql = "SELECT * FROM acquision_log WHERE acquisition_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, acquisition_id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				this.account_id = rs.getInt("account_id");
				this.asset_id = rs.getInt("asset_id");
				this.building_id = rs.getInt("building_id");
				this.acquision_date = rs.getTimestamp("acquision_date").toLocalDateTime();
				
				acc = new account(this.account_id);
				asset = new asset(this.asset_id);
				building = new building(this.building_id);
			} else {
				System.out.println("Acquisition not found with ID: " + acquisition_id);
			}
			
			rs.close();
			stmt.close();	
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
	}
	
	public acquisition(int account_id, int asset_id, int building_id, LocalDateTime acquision_date){
		this.acquisition_id = 0;
		this.account_id = account_id;
		this.asset_id = asset_id;
		this.building_id = building_id;
		this.acquision_date = acquision_date;
		
		acc = new account(this.account_id);
		asset = new asset(this.asset_id);
		building = new building(this.building_id);
	}
	
	public boolean add_acquisition() {
		try {
			Connection conn = connect();
			// Your SQL query to insert new acquisition
			String sql = "INSERT INTO acquision_log (acquisition_id, account_id, asset_id, building_id, acquision_date) VALUES ((SELECT COALESCE(MAX(acquisition_id), 10) + 1 FROM acquision_log), ?, ?, ?, ?)";
			PreparedStatement stmt = conn.prepareStatement(sql);	
			stmt.setInt(1, this.account_id);
			stmt.setInt(2, this.asset_id);
			stmt.setInt(3, this.building_id);
			stmt.setTimestamp(4, java.sql.Timestamp.valueOf(this.acquision_date));
			stmt.executeUpdate();
			stmt.close();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}
	
	public boolean delete_acquisition() {
		try {
			Connection conn = connect();
			// Your SQL query to delete the acquisition
			String sql = "DELETE FROM acquision_log WHERE acquisition_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.acquisition_id);
			stmt.executeUpdate();
			stmt.close();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}

	public static int get_acquisition_count() {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS acquision_count FROM acquision_log";
			var stmt = conn.prepareStatement(sql);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("acquision_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}

	public static int get_acquisitionCount_byUserId(int userid) {
		try {
			var conn = connect();
			// Your SQL query to count the number of acquisitions by user ID
			String sql = "SELECT COUNT(*) AS acquisition_count FROM acquision_log WHERE account_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, userid);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("acquisition_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return 0;
		}
		return 0;
	}
	
}
