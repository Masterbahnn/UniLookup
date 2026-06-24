package main;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.MatteBorder;

import database.account;

import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.BevelBorder;
import javax.swing.JPasswordField;
import javax.swing.JButton;
import javax.swing.border.LineBorder;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.ActionEvent;
import java.awt.Toolkit;

public class settings {

	JFrame frame;
	private JTextField tfEmail, tfFName, tfLName;
	private JPasswordField pfOld, pfNew, pfConfirm;
	private account acc;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					settings window = new settings(new account(3));
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public settings(account accs) {
		this.acc = accs;
		initialize();	
		tfEmail.setText(acc.email);
		tfFName.setText(acc.fname);
		tfLName.setText(acc.lname);
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setResizable(false);
		frame.setIconImage(Toolkit.getDefaultToolkit().getImage(settings.class.getResource("/main/icon.png")));
		frame.setAlwaysOnTop(true);
		frame.getContentPane().setBackground(new Color(255, 204, 204));
		frame.setBounds(100, 100, 986, 580);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		JLabel lblNewLabel = new JLabel("SETTINGS");
		lblNewLabel.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		lblNewLabel.setForeground(new Color(255, 255, 255));
		lblNewLabel.setBackground(new Color(128, 0, 0));
		lblNewLabel.setOpaque(true);
		lblNewLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
		lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel.setBounds(0, 0, 972, 57);
		frame.getContentPane().add(lblNewLabel);
		
		JPanel panel = new JPanel();
		panel.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		panel.setBounds(10, 101, 556, 315);
		frame.getContentPane().add(panel);
		panel.setLayout(null);
		
		tfEmail = new JTextField();
		tfEmail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfEmail.setColumns(10);
		tfEmail.setBounds(10, 62, 521, 32);
		panel.add(tfEmail);
		
		JLabel lblEmail = new JLabel("Email");
		lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblEmail.setBounds(10, 45, 521, 12);
		panel.add(lblEmail);
		
		tfFName = new JTextField();
		tfFName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfFName.setColumns(10);
		tfFName.setBounds(10, 121, 521, 32);
		panel.add(tfFName);
		
		JLabel lblFirstName = new JLabel("First Name");
		lblFirstName.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblFirstName.setBounds(10, 104, 521, 12);
		panel.add(lblFirstName);
		
		tfLName = new JTextField();
		tfLName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfLName.setColumns(10);
		tfLName.setBounds(10, 180, 521, 32);
		panel.add(tfLName);
		
		JLabel lblLastName = new JLabel("Last Name");
		lblLastName.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblLastName.setBounds(10, 163, 521, 12);
		panel.add(lblLastName);
		
		JLabel lblNewLabel_1 = new JLabel("Account Information");
		lblNewLabel_1.setFont(new Font("Segoe UI", Font.BOLD, 18));
		lblNewLabel_1.setBounds(10, 10, 536, 25);
		panel.add(lblNewLabel_1);
		
		JButton btnSaveChanges = new JButton("Save Changes");
		btnSaveChanges.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if(acc.update()) {
					acc.email = tfEmail.getText();
					acc.fname = tfFName.getText();
					acc.lname = tfLName.getText();
					JOptionPane.showMessageDialog(frame, "Account information updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
				}
				else {
					JOptionPane.showMessageDialog(frame, "Error updating account information. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		btnSaveChanges.setForeground(Color.BLACK);
		btnSaveChanges.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnSaveChanges.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnSaveChanges.setBackground(Color.WHITE);
		btnSaveChanges.setBounds(398, 273, 148, 32);
		panel.add(btnSaveChanges);
		
		JLabel lblNewLabel_1_2 = new JLabel("ID: " + acc.id + " (" + acc.access.description + ")");
		lblNewLabel_1_2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		lblNewLabel_1_2.setBounds(10, 285, 378, 25);
		panel.add(lblNewLabel_1_2);
		
		JPanel panel_1 = new JPanel();
		panel_1.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		panel_1.setBounds(585, 101, 377, 315);
		frame.getContentPane().add(panel_1);
		panel_1.setLayout(null);
		
		JLabel lblNewLabel_1_1 = new JLabel("Change Password");
		lblNewLabel_1_1.setFont(new Font("Segoe UI", Font.BOLD, 18));
		lblNewLabel_1_1.setBounds(10, 10, 357, 25);
		panel_1.add(lblNewLabel_1_1);
		
		JLabel lblOldPassword = new JLabel("Old Password");
		lblOldPassword.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblOldPassword.setBounds(10, 45, 357, 12);
		panel_1.add(lblOldPassword);
		
		pfOld = new JPasswordField();
		pfOld.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		pfOld.setBounds(10, 61, 357, 33);
		panel_1.add(pfOld);
		
		JLabel lblNewPassword = new JLabel("New Password");
		lblNewPassword.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblNewPassword.setBounds(10, 104, 357, 12);
		panel_1.add(lblNewPassword);
		
		pfNew = new JPasswordField();
		pfNew.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		pfNew.setBounds(10, 120, 357, 33);
		panel_1.add(pfNew);
		
		JLabel lblConfirmPassword = new JLabel("Confirm Password");
		lblConfirmPassword.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblConfirmPassword.setBounds(10, 163, 357, 12);
		panel_1.add(lblConfirmPassword);
		
		pfConfirm = new JPasswordField();
		pfConfirm.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		pfConfirm.setBounds(10, 179, 357, 33);
		panel_1.add(pfConfirm);
		
		JButton btnChangePassword = new JButton("Change Password");
		btnChangePassword.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String old_pass = String.valueOf(pfOld.getPassword());
				String new_pass = String.valueOf(pfNew.getPassword());
				String confirm_pass = String.valueOf(pfConfirm.getPassword());
				if(!String.valueOf(new_pass).equals(confirm_pass)) {
					JOptionPane.showMessageDialog(frame, "Incorrect both password. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
				}
				else {
					if(acc.change_password(old_pass, new_pass)) {
						JOptionPane.showMessageDialog(frame, "Password changed successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
						pfOld.setText("");
						pfNew.setText("");
						pfConfirm.setText("");
					}
					else {
						JOptionPane.showMessageDialog(frame, "Error changing password. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
					}
				}
			}
		});
		btnChangePassword.setForeground(Color.BLACK);
		btnChangePassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnChangePassword.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnChangePassword.setBackground(Color.WHITE);
		btnChangePassword.setBounds(219, 273, 148, 32);
		panel_1.add(btnChangePassword);
		
		JButton btnLogOut = new JButton("Log Out");
		btnLogOut.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to log out?", "Confirm Log Out", JOptionPane.YES_NO_OPTION);
				if (confirm == JOptionPane.YES_OPTION) {
					frame.dispose();
					login.main(null);
				}
			}
		});
		btnLogOut.setForeground(Color.BLACK);
		btnLogOut.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnLogOut.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnLogOut.setBackground(Color.WHITE);
		btnLogOut.setBounds(814, 501, 148, 32);
		frame.getContentPane().add(btnLogOut);
		
		JButton btnAdministratorAccess = new JButton("See Accounts");
		btnAdministratorAccess.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Admin admin = new Admin(acc);
				admin.frame.setVisible(true);
			}
		});
		btnAdministratorAccess.setForeground(Color.BLACK);
		btnAdministratorAccess.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAdministratorAccess.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAdministratorAccess.setBackground(Color.WHITE);
		btnAdministratorAccess.setBounds(10, 501, 148, 32);
		frame.getContentPane().add(btnAdministratorAccess);

		// only administrators should have this button enabled
		AccessControl.setButtonPermission(btnAdministratorAccess, acc, "see_accounts");
	}
}
