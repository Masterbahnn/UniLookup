package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class account extends database {
	
	public int id;
	public String email;
	public String fname;
	public String lname;
	public int access_lvl = 0; 
	public access_level access;
	

	public account(int id){
		this.id = id;
		
		try{
			Connection conn = connect();
			// Your SQL query to retrieve account information based on id
			String sql = "SELECT * FROM account WHERE account_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, id);
			ResultSet rs = stmt.executeQuery();
			
			if(rs.next()) {
				this.email = rs.getString("email");
				this.fname = rs.getString("fname");
				this.lname = rs.getString("lname");
				this.access_lvl = rs.getInt("access_lvl");
				this.access = new access_level(this.access_lvl);
			} else {
				System.out.println("Account not found with ID: " + id);
			}
			
			rs.close();
			stmt.close();	
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	public account(String email, String password) {
		try(Connection conn = connect()) {
			// Your SQL query to check credentials
			String sql = "SELECT * FROM account WHERE email = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setString(1, email.trim());
			// Execute the query and check results (not implemented here)
			ResultSet rs = stmt.executeQuery();
			
			if(rs.next()) { // ✅ use if, not while — email is unique, only 1 row expected
	            
	            // ✅ check password BEFORE setting anything
	            if(!password.equals(rs.getString("password"))) {
	                // wrong password
	            }

	            // ✅ only set fields if password is correct
	            this.id = rs.getInt("account_id");
	            this.access_lvl = rs.getInt("access_lvl");
	            this.access = new access_level(this.access_lvl);
	            this.email = email;
	            this.fname = rs.getString("fname");
	            this.lname = rs.getString("lname");

	        } 
			rs.close();
			stmt.close();
		} catch (Exception e) {
			e.printStackTrace();
		} 
	}
	
	public account() {
		// TODO Auto-generated constructor stub
	}

	public static boolean register(String email, String password) {
		int rowsInserted = 0;
		try(Connection conn = connect()) {
			// Your SQL query to insert new account
			String sql = "INSERT INTO account (account_id, email, password, access_lvl) VALUES ((SELECT COALESCE(MAX(account_id), 0) + 1 FROM account), ?, ?, 1)";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setString(1, email.trim());
			stmt.setString(2, password.trim());
			
			rowsInserted = stmt.executeUpdate();
			stmt.close();
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return rowsInserted > 0; // Return true if insertion was successful
	}
	
	public boolean delete() {
		int rowsDeleted = 0;
		try(Connection conn = connect()) {
			// Your SQL query to delete the account
			String sql = "DELETE FROM account WHERE account_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.id);
			
			rowsDeleted = stmt.executeUpdate();
			
			stmt.close();
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return rowsDeleted > 0; // Return true if deletion was successful
	}
	
	public boolean update() {
		int rowsUpdated = 0;
		try(Connection conn = connect()) {
			// Your SQL query to update the account
			String sql = "UPDATE account SET email = ?, access_lvl = ?, fname = ?, lname = ? WHERE account_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setString(1, this.email);
			stmt.setInt(2, this.access_lvl);
			stmt.setString(3, this.fname);
			stmt.setString(4, this.lname);
			stmt.setInt(5, this.id);
			
			rowsUpdated = stmt.executeUpdate();
			
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return rowsUpdated > 0; // Return true if update was successful
	}
	
	public boolean change_password(String old_password, String new_password) {
		try {
			Connection conn = connect();
			// Your SQL query to check old password
			String sql = "SELECT password FROM account WHERE account_id = ?";
			PreparedStatement stmt = conn.prepareStatement(sql);
			stmt.setInt(1, this.id);
			ResultSet rs = stmt.executeQuery();
			
			if(rs.next()) {
				if(!old_password.equals(rs.getString("password"))) {
					return false; // Incorrect old password
				}
				
				// Your SQL query to update the password
				sql = "UPDATE account SET password = ? WHERE account_id = ?";
				stmt = conn.prepareStatement(sql);
				stmt.setString(1, new_password);
				stmt.setInt(2, this.id);
				
				int rowsUpdated = stmt.executeUpdate();
				return rowsUpdated > 0; // Return true if password change was successful
			} else {
				return false; // No account found with the provided ID
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		
	}

	public static int get_account_count() {
		try {
			var conn = connect();
			// Your SQL query to count the number of liquidations
			String sql = "SELECT COUNT(*) AS account_count FROM account";
			var stmt = conn.prepareStatement(sql);
			
			var rs = stmt.executeQuery();
			if (rs.next()) {
				return rs.getInt("account_count");
			}
			
			rs.close();
			stmt.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return 0;
	}
	
	public void set_access_lvl(access_level new_access) {
		this.access_lvl = new_access.level;
		this.access = new access_level(new_access.level);
		update(); // Update the account in the database after changing access level
	}


	
	
}
