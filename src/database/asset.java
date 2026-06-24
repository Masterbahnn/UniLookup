package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;

import javax.swing.ComboBoxModel;

public class asset extends database{
	public int asset_id; // PRIMARY KEY
	public int building_id; // FOREIGN KEY = buildings
	public int account_id;  // FOREIGN KEY = account  (accountable person)
	public String asset_name;
	public double asset_price; // (per unit)
	public int asset_quantity;
	public String asset_picture; // (picture link)
	public String asset_status; // under status 
	public LocalDateTime acquisition_date;
	public LocalDateTime expiration_date;
	public LocalDateTime update_date;
	
	public building building_info; // To store the building information related to this asset
	public account account_info; // To store the account information related to this asset
	
	public static final String[] status = {"Active", "On storage", "Under liquidation", "Liquidated", "Distributed", "Disposed", "Expired"};
	
	
	public asset(int asset_id){
		this.asset_id = asset_id;
		
		try {
			Connection conn = connect();
			// Your SQL query to retrieve asset information based on asset_id
			String sql = "SELECT * FROM assets WHERE asset_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, asset_id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				this.building_id = rs.getInt("building_id");
				this.account_id = rs.getInt("account_id");
				this.asset_name = rs.getString("asset_name");
				this.asset_price = rs.getDouble("asset_price");
				this.asset_quantity = rs.getInt("asset_quantity");
				this.asset_picture = rs.getString("asset_picture");
				this.asset_status = rs.getString("asset_status");
				this.acquisition_date = rs.getTimestamp("acquisition_date").toLocalDateTime();
				this.expiration_date = rs.getTimestamp("expiration_date").toLocalDateTime();
				this.update_date = rs.getTimestamp("update_date").toLocalDateTime();
				
				building_info = new building(this.building_id);
				account_info = new account(this.account_id);
			} else {
				System.out.println("Asset not found with ID: " + asset_id);
			}
			
			rs.close();
			stmt.close();	
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
	public asset(int building_id, int account_id, String asset_name, double asset_price, int asset_quantity, String asset_picture, String asset_status, LocalDateTime acquisition_date, LocalDateTime expiration_date) {
		this.asset_id = 0;
		this.building_id = building_id;
		this.account_id = account_id;
		this.asset_name = asset_name;
		this.asset_price = asset_price;
		this.asset_quantity = asset_quantity;
		this.asset_picture = asset_picture;
		this.asset_status = asset_status;
		this.acquisition_date = acquisition_date;
		this.expiration_date = expiration_date;
		this.update_date = LocalDateTime.now();
		
		building_info = new building(this.building_id);
		account_info = new account(this.account_id);
	}
	
	public boolean add_asset() { // add asset and acquisites it
		int rowAffected = 0;
		try {
			Connection conn = connect();
			// Your SQL query to insert new asset
			String sql = "INSERT INTO assets (asset_id, building_id, account_id, asset_name, asset_price, asset_quantity, asset_picture, asset_status, acquisition_date, expiration_date, update_date) VALUES ((SELECT COALESCE(MAX(asset_id), 1000) + 1 FROM assets), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.building_id);	
			stmt.setInt(2, this.account_id);
			stmt.setString(3, this.asset_name);
			stmt.setDouble(4, this.asset_price);
			stmt.setInt(5, this.asset_quantity);
			stmt.setString(6, this.asset_picture);
			stmt.setString(7, this.asset_status);
			stmt.setTimestamp(8, this.acquisition_date != null ? java.sql.Timestamp.valueOf(this.acquisition_date) : null);
			stmt.setTimestamp(9, this.expiration_date != null ? java.sql.Timestamp.valueOf(this.expiration_date) : null);
			stmt.setTimestamp(10, java.sql.Timestamp.valueOf(this.update_date));
			
			rowAffected = stmt.executeUpdate();
			stmt.close();
			
			String sql2 = "SELECT MAX(asset_id) AS new_asset_id FROM assets";
			PreparedStatement stmt2 = conn.prepareStatement(sql2);
			var rs = stmt2.executeQuery();
			if (rs.next()) {
				this.asset_id = rs.getInt("new_asset_id");
			}
			rs.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false; // Error occurred while adding asset
		}
		return rowAffected > 0; // Asset added successfully
	}
	
	public boolean edit_asset() { // edit specific asset information
		int rowAffected = 0;
		try {
			Connection conn = connect();
			// Your SQL query to update the asset
			String sql = "UPDATE assets SET building_id = ?, account_id = ?, asset_name = ?, asset_price = ?, asset_quantity = ?, asset_picture = ?, asset_status = ?, expiration_date = ?, update_date = ? WHERE asset_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.building_id);	
			stmt.setInt(2, this.account_id);
			stmt.setString(3, this.asset_name);
			stmt.setDouble(4, this.asset_price);
			stmt.setInt(5, this.asset_quantity);
			stmt.setString(6, this.asset_picture);
			stmt.setString(7, this.asset_status);
			stmt.setTimestamp(8, this.expiration_date != null ? java.sql.Timestamp.valueOf(this.expiration_date) : null);	
			stmt.setTimestamp(9, java.sql.Timestamp.valueOf(LocalDateTime.now())); 
			stmt.setInt(10, this.asset_id);
			
			rowAffected = stmt.executeUpdate();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false; // Error occurred while editing asset
		}
		return rowAffected > 0;
	}
	
	
	public boolean delete_asset() { // delete specific asset
		try {
			Connection conn = connect();
			// Your SQL query to delete the asset
			String sql = "DELETE FROM asset WHERE asset_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, asset_id);
			
			stmt.executeUpdate();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false; // Error occurred while deleting asset
		}
		return true; // Asset deleted successfully
	}
	
	public boolean update_asset_status(String new_status) { // update asset status
		try {
			Connection conn = connect();
			// Your SQL query to update the asset status
			String sql = "UPDATE assets SET asset_status = ? WHERE asset_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setString(1, new_status.trim());
			stmt.setInt(2, this.asset_id);
			
			stmt.executeUpdate();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false; // Error occurred while updating asset status
		}
		return true; // Asset status updated successfully
	}
	
	public boolean check_and_update_expiration() {
		if (this.asset_status.equals(status[0]) && LocalDateTime.now().isAfter(this.expiration_date)) {
			return update_asset_status(status[6]); // Update status to "Expired"
		}
		return false; // No update needed
	}

	public boolean update_asset_building(int int1) {
		try {
			Connection conn = connect();
			// Your SQL query to update the asset building
			String sql = "UPDATE assets SET building_id = ? WHERE asset_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, int1);
			stmt.setInt(2, this.asset_id);
			
			stmt.executeUpdate();
			building_info = new building(int1); // Update the building_info object with the new building_id
			if(asset_status.equals(status[0]) && building_info.building_type == building.type[0]) { // If asset is active and building is changed, update status to "On storage"
				update_asset_status(status[1]);
			} else if(asset_status.equals(status[1]) && building_info.building_type == building.type[1]) { // If asset is on storage and building is changed to active, update status to "Active"
				update_asset_status(status[0]);
			}
			stmt.close();
			
			return true; // Asset building updated successfully
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
		return false;
	}

	public static int get_asset_count() {
		try {
			Connection conn = connect();
			String sql = "SELECT COUNT(*) AS asset_count FROM assets";
			PreparedStatement stmt = conn.prepareStatement(sql);
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("asset_count");
			}
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}

	public static double get_total_asset_value() {
		try {
			Connection conn = connect();
			String sql = "SELECT SUM(asset_price * asset_quantity) AS total_value FROM assets";
			PreparedStatement stmt = conn.prepareStatement(sql);
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getDouble("total_value");
			}
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}
	
}
