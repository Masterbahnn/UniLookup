package database;

import java.time.LocalDateTime;

public class disposal extends database{
	public int disposal_id; // PRIMARY KEY
	public int account_id; // FOREIGN KEY = account 
	public int asset_id; // FOREIGN KEY = asset_info 
	public int disposal_quantity;
	public String disposal_reason;
	public LocalDateTime disposal_date;
	
	public account account_info; 
	public asset asset_info;
	
	
	public disposal(int disposal_id){
		this.disposal_id = disposal_id;
		
		try {
			var conn = connect();
			// Your SQL query to retrieve disposal information based on disposal_id
			String sql = "SELECT * FROM disposal_log WHERE disposal_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, disposal_id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				this.account_id = rs.getInt("account_id");
				this.asset_id = rs.getInt("asset_id");
				this.disposal_quantity = rs.getInt("disposal_quantity");
				this.disposal_reason = rs.getString("disposal_reason");
				this.disposal_date = rs.getTimestamp("disposal_date").toLocalDateTime();
				
				// Retrieve related account and asset information
				this.account_info = new account(this.account_id);
				this.asset_info = new asset(this.asset_id);
			} else {
				System.out.println("Disposal not found with ID: " + disposal_id);
			}
			
			rs.close();
			stmt.close();	
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
	public disposal(int account_id, int asset_id, int disposal_quantity, String disposal_reason, LocalDateTime disposal_date) {
		this.disposal_id = 0;
		this.account_id = account_id;
		this.asset_id = asset_id;
		this.disposal_quantity = disposal_quantity;
		this.disposal_reason = disposal_reason;
		this.disposal_date = disposal_date;
		
		// Retrieve related account and asset information
		this.account_info = new account(this.account_id);
		this.asset_info = new asset(this.asset_id);
	}
	
	public boolean add_disposal() {
		try {
			var conn = connect();
			// Your SQL query to insert new disposal
			String sql = "INSERT INTO disposal_log (disposal_id, account_id, asset_id, disposal_quantity, disposal_reason, disposal_date) VALUES ((SELECT COALESCE(MAX(disposal_id), 0) + 1 FROM disposal_log), ?, ?, ?, ?, ?)";
			var stmt = conn.prepareStatement(sql);	
			stmt.setInt(1, this.account_id);
			stmt.setInt(2, this.asset_id);
			stmt.setInt(3, this.disposal_quantity);
			stmt.setString(4, this.disposal_reason.trim());
			stmt.setTimestamp(5, java.sql.Timestamp.valueOf(this.disposal_date));
			stmt.executeUpdate();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}
	
	public boolean delete_disposal() {
		try {
			var conn = connect();
			// Your SQL query to delete the disposal
			String sql = "DELETE FROM disposal_log WHERE disposal_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.disposal_id);
			stmt.executeUpdate();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}

	public static int get_disposal_count() {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS disposal_count FROM disposal_log";
			var stmt = conn.prepareStatement(sql);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("disposal_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}

	public static int get_disposalCount_byUserId(int id) {
		try {
			var conn = connect();
			// Your SQL query to count the number of disposals by user ID
			String sql = "SELECT COUNT(*) AS disposal_count FROM disposal_log WHERE account_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("disposal_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return 0;
		} return 0;
	}
}
