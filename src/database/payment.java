package database;

import java.time.LocalDateTime;

public class payment extends database{
	public int payment_id; // PRIMARY KEY
	public int account_id; // FOREIGN KEY = account 
	public int liquidation_id; // FOREIGN KEY = liquidation_log 
	public int receiver_id; // FOREIGN KEY = receiver
	public int payment_quantity;
	public LocalDateTime payment_date;
	
	public account acc;
	public liquidation lq_info;
	public receiver receiver;
	
	
	public payment(int payment_id){
		this.payment_id = payment_id;
		
		try {
			var conn = connect();
			// Your SQL query to retrieve payment information based on payment_id
			String sql = "SELECT * FROM payment_log WHERE payment_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, payment_id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				this.account_id = rs.getInt("account_id");
				this.liquidation_id = rs.getInt("liquidation_id");
				this.receiver_id = rs.getInt("receiver_id");
				this.payment_quantity = rs.getInt("payment_quantity");
				this.payment_date = rs.getTimestamp("payment_date").toLocalDateTime();
				
				acc = new account(this.account_id);
				lq_info = new liquidation(this.liquidation_id);
				receiver = new receiver(this.receiver_id);
				
			} else {
				System.out.println("Payment not found with ID: " + payment_id);
			}
			
			rs.close();
			stmt.close();	
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
	}
	
	public payment(int account_id, int liquidation_id, int receiver_id, int payment_quantity, LocalDateTime payment_date) {
		this.payment_id = 0;
		this.account_id = account_id;
		this.liquidation_id = liquidation_id;
		this.receiver_id = receiver_id;
		this.payment_quantity = payment_quantity;
		this.payment_date = payment_date;
		
		acc = new account(this.account_id);
		lq_info = new liquidation(this.liquidation_id);
		receiver = new receiver(this.receiver_id);
	}
	
	public boolean add_payment() {
		try {
			var conn = connect();
			// Your SQL query to insert new payment
			String sql = "INSERT INTO payment_log (payment_id, account_id, liquidation_id, receiver_id, payment_quantity, payment_date) VALUES ((SELECT COALESCE(MAX(payment_id), 0) + 1 FROM payment_log), ?, ?, ?, ?, ?)";
			var stmt = conn.prepareStatement(sql);	
			stmt.setInt(1, this.account_id);
			stmt.setInt(2, this.liquidation_id);
			stmt.setInt(3, this.receiver_id);
			stmt.setInt(4, this.payment_quantity);
			stmt.setTimestamp(5, java.sql.Timestamp.valueOf(this.payment_date));
			stmt.executeUpdate();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}
	
	public boolean delete_payment() {
		try {
			var conn = connect();
			// Your SQL query to delete the payment
			String sql = "DELETE FROM payment_log WHERE payment_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.payment_id);
			stmt.executeUpdate();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}

	public static int get_payment_count() {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS payment_count FROM payment_log";
			var stmt = conn.prepareStatement(sql);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("payment_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}

	public static double get_total_revenue() {
		try {
			var conn = connect();
			// Your SQL query to calculate the total revenue
			String sql = "SELECT SUM(payment_quantity) AS total_revenue FROM payment_log";
			var stmt = conn.prepareStatement(sql);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getDouble("total_revenue");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}

	public static int get_paymentsCount_byUserId(int id) {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS payment_count FROM payment_log WHERE account_id = ?";
			var stmt = conn.prepareStatement(sql);
			stmt.setInt(1, id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("payment_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}
	
}
