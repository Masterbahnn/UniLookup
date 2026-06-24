package database;

import java.time.LocalDateTime;

public class transfer extends database{
	public int transfer_id; // PRIMARY KEY NOT NULL,
	public int account_id; // FOREIGN KEY = account 
	public int asset_id; // FOREIGN KEY = asset_info 
	public int building_id_from; // FOREIGN KEY = buildings 
	public int building_id_to; // FOREIGN KEY = buildings 
	public LocalDateTime transfer_date;
	
	public account acc;
	public asset asset;
	public building building_from;
	public building building_to;
	
	public transfer(int transfer_id){
		this.transfer_id = transfer_id;
		
		try {
			var conn = connect();
			// Your SQL query to retrieve transfer information based on transfer_id
			String sql = "SELECT * FROM transfer_log WHERE transfer_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, transfer_id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				this.account_id = rs.getInt("account_id");
				this.asset_id = rs.getInt("asset_id");
				this.building_id_from = rs.getInt("building_id_from");
				this.building_id_to = rs.getInt("building_id_to");
				this.transfer_date = rs.getTimestamp("transfer_date").toLocalDateTime();
				
				acc = new account(this.account_id);
				asset = new asset(this.asset_id);
				building_from = new building(this.building_id_from);
				building_to = new building(this.building_id_to);
			} else {
				System.out.println("Transfer not found with ID: " + transfer_id);
			}
			
			rs.close();
			stmt.close();	
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
	}
	
	public transfer(int account_id, int asset_id, int building_id_from, int building_id_to, LocalDateTime transfer_date){
		this.transfer_id = 0;
		this.account_id = account_id;
		this.asset_id = asset_id;
		this.building_id_from = building_id_from;
		this.building_id_to = building_id_to;
		this.transfer_date = transfer_date;
		
		acc = new account(this.account_id);
		asset = new asset(this.asset_id);
		building_from = new building(this.building_id_from);
		building_to = new building(this.building_id_to);
	}
	
	public boolean add_transfer() {
		try {
			var conn = connect();
			// Your SQL query to insert new transfer
			String sql = "INSERT INTO transfer_log (transfer_id, account_id, asset_id, building_id_from, building_id_to, transfer_date) VALUES ((SELECT COALESCE(MAX(transfer_id), 10) + 1 FROM transfer_log), ?, ?, ?, ?, ?)";
			var stmt = conn.prepareStatement(sql);	
			stmt.setInt(1, this.account_id);
			stmt.setInt(2, this.asset_id);
			stmt.setInt(3, this.building_id_from);
			stmt.setInt(4, this.building_id_to);
			stmt.setTimestamp(5, java.sql.Timestamp.valueOf(this.transfer_date));
			stmt.executeUpdate();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}
	
	public boolean delete_transfer() {
		try {
			var conn = connect();
			// Your SQL query to delete the transfer
			String sql = "DELETE FROM transfer_log WHERE transfer_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.transfer_id);
			stmt.executeUpdate();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}

	public static int get_transfer_count() {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS transfer_count FROM transfer_log";
			var stmt = conn.prepareStatement(sql);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("transfer_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}

	public static int get_transferCount_byUserId(int userid) {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS transfer_count FROM transfer_log WHERE account_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, userid);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("transfer_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}
}
