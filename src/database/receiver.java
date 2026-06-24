package database;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class receiver extends database {
	public int receiver_id; //  PRIMARY KEY NOT NULL,
	public String email;
	public String fname;
	public String lname;
	
	
	public receiver(int receiver_id) {
		this.receiver_id = receiver_id;
		
		try {
			Connection conn = connect();
			// Your SQL query to retrieve receiver information based on receiver_id
			String sql = "SELECT * FROM receiver WHERE receiver_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, receiver_id);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				this.email = rs.getString("email");
				this.fname = rs.getString("fname");
				this.lname = rs.getString("lname");
			} else {
				System.out.println("Receiver not found with ID: " + receiver_id);
			}
			
			rs.close();
			stmt.close();	
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
	}
	
	public receiver(String email, String fname, String lname) {
		this.receiver_id = 0;
		this.email = email;
		this.fname = fname;
		this.lname = lname;
	}
	
	public boolean add_receiver() {
		try {
			Connection conn = connect();
			// Your SQL query to insert new receiver
			String sql = "INSERT INTO receiver (receiver_id, email, fname, lname) VALUES ((SELECT COALESCE(MAX(receiver_id), 4000) + 1 FROM receiver), ?, ?, ?)";
			PreparedStatement stmt = conn.prepareStatement(sql);	
			stmt.setString(1, this.email.trim());
			stmt.setString(2, this.fname.trim());
			stmt.setString(3, this.lname.trim());
			stmt.executeUpdate();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return false;
		}
	}
	
	public boolean delete() {
		int rowsDeleted = 0;
		try(Connection conn = connect()) {
			// Your SQL query to delete the receiver
			String sql = "DELETE FROM receiver WHERE receiver_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.receiver_id);
			
			rowsDeleted = stmt.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return rowsDeleted > 0; // Return true if deletion was successful
	}
	
	public boolean edit_receiver() {
		int rowsUpdated = 0;
		try(Connection conn = connect()) {
			// Your SQL query to update the receiver
			String sql = "UPDATE receiver SET email = ?, fname = ?, lname = ? WHERE receiver_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setString(1, this.email.trim());
			stmt.setString(2, this.fname.trim());
			stmt.setString(3, this.lname.trim());
			stmt.setInt(4, this.receiver_id);
			
			rowsUpdated = stmt.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return rowsUpdated > 0; // Return true if update was successful
	}
}
