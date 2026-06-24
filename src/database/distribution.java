package database;

import java.time.LocalDateTime;

public class distribution extends database{
	public int distribution_id; // PRIMARY KEY
	public int account_id; // FOREIGN KEY = account 
	public int asset_id; // FOREIGN KEY = asset_info 
	public int receiver_id; // FOREIGN KEY = receiver
	public int distribution_quantity;
	public LocalDateTime distribution_date;
	
	public account acc;
	public asset asset;
	public receiver receiver;
	
	public distribution(int distribution_id){
		this.distribution_id = distribution_id;
		
		try {
			var conn = connect();
			// Your SQL query to retrieve distribution information based on distribution_id
			String sql = "SELECT * FROM distribution_log WHERE distribution_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, distribution_id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				this.account_id = rs.getInt("account_id");
				this.asset_id = rs.getInt("asset_id");
				this.receiver_id = rs.getInt("receiver_id");
				this.distribution_quantity = rs.getInt("distribution_quantity");
				this.distribution_date = rs.getTimestamp("distribution_date").toLocalDateTime();
				
				acc = new account(this.account_id);
				asset = new asset(this.asset_id);
				receiver = new receiver(this.receiver_id);
			} else {
				System.out.println("Distribution not found with ID: " + distribution_id);
			}
			
			rs.close();
			stmt.close();	
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
	public distribution(int account_id, int asset_id, int receiver_id, int distribution_quantity, LocalDateTime distribution_date) {
		this.distribution_id = 0;
		this.account_id = account_id;
		this.asset_id = asset_id;
		this.receiver_id = receiver_id;
		this.distribution_quantity = distribution_quantity;
		this.distribution_date = distribution_date;
		
		acc = new account(this.account_id);
		asset = new asset(this.asset_id);
		receiver = new receiver(this.receiver_id);
	}
	
	public boolean add_distribution() {
		try {
			var conn = connect();
			// Your SQL query to insert new distribution
			String sql = "INSERT INTO distribution_log (distribution_id, account_id, asset_id, receiver_id, distribution_quantity, distribution_date) VALUES ((SELECT COALESCE(MAX(distribution_id), 0) + 1 FROM distribution_log), ?, ?, ?, ?, ?)";
			var stmt = conn.prepareStatement(sql);	
			stmt.setInt(1, this.account_id);
			stmt.setInt(2, this.asset_id);
			stmt.setInt(3, this.receiver_id);
			stmt.setInt(4, this.distribution_quantity);
			stmt.setTimestamp(5, java.sql.Timestamp.valueOf(this.distribution_date));
			stmt.executeUpdate();
			
			stmt.close();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}
	
	public boolean delete_distribution() {
		try {
			var conn = connect();
			// Your SQL query to delete the distribution
			String sql = "DELETE FROM distribution_log WHERE distribution_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.distribution_id);
			stmt.executeUpdate();
			stmt.close();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}

	public static int get_distribution_count() {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS distribution_count FROM distribution_log";
			var stmt = conn.prepareStatement(sql);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("distribution_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}

	public static int get_distributionCount_byUserId(int id) {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS distribution_count FROM distribution_log WHERE account_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("distribution_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}
}
