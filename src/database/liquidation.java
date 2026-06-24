package database;

import java.time.LocalDateTime;

public class liquidation extends database{
	public int liquidation_id; // PRIMARY KEY
	public int account_id; // FOREIGN KEY = account 
	public int asset_id; // FOREIGN KEY = asset_info 
	public double liquidation_price; // (per unit)
	public int liquidation_quantity;
	public LocalDateTime liquidation_date;
	public LocalDateTime expiration_date;
	public String liquidation_status; 
	public LocalDateTime update_date;
	
	public account account_info; // To store the account information related to this liquidation
	public asset asset_info; // To store the asset information related to this liquidation
	
	
	public static String status[] = {"Under liquidation", "Liquidated", "Cancelled", "Expired"};
	
	public liquidation(int liquidation_id){
		this.liquidation_id = liquidation_id;
		
		try {
			var conn = connect();
			// Your SQL query to retrieve liquidation information based on liquidation_id
			String sql = "SELECT * FROM liquidation_log WHERE liquidation_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, liquidation_id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				this.account_id = rs.getInt("account_id");
				this.asset_id = rs.getInt("asset_id");
				this.liquidation_price = rs.getDouble("liquidation_price");
				this.liquidation_quantity = rs.getInt("liquidation_quantity");
				this.liquidation_date = rs.getTimestamp("liquidation_date").toLocalDateTime();
				this.expiration_date = rs.getTimestamp("expiration_date").toLocalDateTime();
				this.liquidation_status = rs.getString("liquidation_status");
				this.update_date = rs.getTimestamp("update_date").toLocalDateTime();
				
				// Retrieve related account and asset information
				this.account_info = new account(this.account_id);
				this.asset_info = new asset(this.asset_id);
			} else {
				System.out.println("Liquidation not found with ID: " + liquidation_id);
			}
			
			rs.close();
			stmt.close();	
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
	}
	
	public liquidation(int account_id, int asset_id, double liquidation_price, int liquidation_quantity, LocalDateTime liquidation_date, LocalDateTime expiration_date, String liquidation_status) {
		this.liquidation_id = 0;
		this.account_id = account_id;
		this.asset_id = asset_id;
		this.liquidation_price = liquidation_price;
		this.liquidation_quantity = liquidation_quantity;
		this.liquidation_date = liquidation_date;
		this.expiration_date = expiration_date;
		this.liquidation_status = liquidation_status;
	}
	
	public boolean add_liquidation() {
		try {
			var conn = connect();
			// Your SQL query to insert new liquidation
			String sql = "INSERT INTO liquidation_log (liquidation_id, account_id, asset_id, liquidation_price, liquidation_quantity, liquidation_date, expiration_date, liquidation_status, update_date) VALUES ((SELECT COALESCE(MAX(liquidation_id), 3000) + 1 FROM liquidation_log), ?, ?, ?, ?, ?, ?, ?, ?)";
			var stmt = conn.prepareStatement(sql);	
			stmt.setInt(1, this.account_id);
			stmt.setInt(2, this.asset_id);
			stmt.setDouble(3, this.liquidation_price);
			stmt.setInt(4, this.liquidation_quantity);
			stmt.setTimestamp(5, java.sql.Timestamp.valueOf(this.liquidation_date));
			stmt.setTimestamp(6, java.sql.Timestamp.valueOf(this.expiration_date));
			stmt.setString(7, this.liquidation_status.trim());
			stmt.setTimestamp(8, java.sql.Timestamp.valueOf(LocalDateTime.now()));
			stmt.executeUpdate();
			
			String sql2 = "SELECT MAX(liquidation_id) AS new_id FROM liquidation_log";
			var stmt2 = conn.prepareStatement(sql2);
			var rs = stmt2.executeQuery();
			if (rs.next()) {
				this.liquidation_id = rs.getInt("new_id");
			}
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	} 
	
	public boolean delete_liquidation() {
		try {
			var conn = connect();
			// Your SQL query to delete the liquidation
			String sql = "DELETE FROM liquidation_log WHERE liquidation_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.liquidation_id);
			stmt.executeUpdate();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}
	
	public boolean update_liquidation_status(String new_status) {
		try {
			var conn = connect();
			// Your SQL query to update the liquidation status
			String sql = "UPDATE liquidation_log SET liquidation_status = ?, update_date = ? WHERE liquidation_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setString(1, new_status.trim());
			stmt.setTimestamp(2, java.sql.Timestamp.valueOf(LocalDateTime.now()));
			stmt.setInt(3, this.liquidation_id);
			stmt.executeUpdate();
			this.liquidation_status = new_status; // Update the status in the object as well
			this.update_date = LocalDateTime.now(); // Update the update_date in the object
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}
	
	public boolean check_and_update_expiration() {
		if (this.liquidation_status.equals(status[0]) && LocalDateTime.now().isAfter(this.expiration_date)) {
			return update_liquidation_status(status[3]); // Update status to "Expired"
		}
		return false; // No update needed
	}

	public boolean cancel_liquidation() {
		// TODO Auto-generated method stub
		 if (this.liquidation_status.equals(status[0])) { // Only allow cancellation if it's under liquidation
	            if(update_liquidation_status(status[2])) return asset_info.update_asset_status(asset.status[0]);// Update status to "Cancelled"
	        }	
		return false;
	}

	public static int get_liquidation_count() {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS liquidation_count FROM liquidation_log";
			var stmt = conn.prepareStatement(sql);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("liquidation_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}

	public static double get_total_liquidation_value() {
		try {
			var conn = connect();
			// Your SQL query to calculate the total liquidation value
			String sql = "SELECT SUM(liquidation_price * liquidation_quantity) AS total_liquidation_value FROM liquidation_log";
			var stmt = conn.prepareStatement(sql);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getDouble("total_liquidation_value");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}

	public static int get_liquidationCount_byUserId(int id) {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS liquidation_count FROM liquidation_log WHERE account_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("liquidation_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}
}
