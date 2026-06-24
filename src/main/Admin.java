package main;

import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Font;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.BevelBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import database.access_level;
import database.account;
import database.acquisition;
import database.disposal;
import database.distribution;
import database.liquidation;
import database.payment;
import database.repositories;
import database.transfer;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.border.LineBorder;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.Toolkit;
import javax.swing.JTextField;

public class Admin {

	JFrame frame;
	private JTable table;
	private repositories repo;
	private account current;
	private JTextField textField;
	
	
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Admin window = new Admin(new account(4)); // Replace with the actual current account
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
	public Admin(account current) {
		this.current = current;
		repo = new repositories();
		initialize();
	}
	
	
	
	private void load_accounts(){
		DefaultTableModel model = (DefaultTableModel) table.getModel();
		model.setRowCount(0); // clears all rows

		// Loop through ArrayList and add each item
		for (account a : repo.account_list) {
		    model.addRow(new Object[]{
		        a.id,
		        a.fname,
		        a.lname,
		        a.email,
		        a.access_lvl + " - " + a.access.description
		    });
		}
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setIconImage(Toolkit.getDefaultToolkit().getImage(Admin.class.getResource("/main/icon.png")));
		frame.setResizable(false);
		frame.getContentPane().setBackground(new Color(255, 204, 204));
		frame.setBounds(100, 100, 986, 580);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		JLabel lblNewLabel = new JLabel("ACCOUNTS LIST");
		lblNewLabel.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		lblNewLabel.setForeground(new Color(255, 255, 255));
		lblNewLabel.setBackground(new Color(128, 0, 0));
		lblNewLabel.setOpaque(true);
		lblNewLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
		lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel.setBounds(0, 0, 972, 57);
		frame.getContentPane().add(lblNewLabel);
		
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		scrollPane.setBounds(10, 131, 952, 322);
		frame.getContentPane().add(scrollPane);
		
		table = new JTable();
		table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
		    public Component getTableCellRendererComponent(JTable table, Object value,
		            boolean isSelected, boolean hasFocus, int row, int column) {
		        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, 
		            isSelected, hasFocus, row, column);
		        label.setBackground(new Color(128, 0, 0));
		        label.setForeground(Color.WHITE);
		        
		        label.setHorizontalAlignment(SwingConstants.CENTER);
		        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
		        
		        return label;
		    }
		});
		table.setModel(new DefaultTableModel(
			new Object[][] {
				{null, null, null, null, null},
			},
			new String[] {
				"ID", "First Name", "Second Name", "Email", "Access Level"
			}
		));
		scrollPane.setViewportView(table);
		table.setForeground(Color.BLACK);
		table.setGridColor(new Color(50, 0, 0));
		table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		table.setBackground(new Color(230, 173, 173));
		
		load_accounts();
		
		JButton btnSetRole = new JButton("Set Role");
		btnSetRole.setForeground(Color.BLACK);
		btnSetRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnSetRole.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnSetRole.setBackground(Color.WHITE);
		btnSetRole.setBounds(814, 501, 148, 32);
		frame.getContentPane().add(btnSetRole);
		
		JButton btnBack = new JButton("Back");
		btnBack.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				frame.dispose();
			}
		});
		btnBack.setForeground(Color.BLACK);
		btnBack.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnBack.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnBack.setBackground(Color.WHITE);
		btnBack.setBounds(10, 501, 148, 32);
		frame.getContentPane().add(btnBack);
		
		JButton btnSeeInfo = new JButton("See Info");
		btnSeeInfo.setForeground(Color.BLACK);
		btnSeeInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnSeeInfo.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnSeeInfo.setBackground(Color.WHITE);
		btnSeeInfo.setBounds(656, 501, 148, 32);
		frame.getContentPane().add(btnSeeInfo);
		
		JLabel lblName_1 = new JLabel("Name");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 67, 668, 12);
		frame.getContentPane().add(lblName_1);
		
		textField = new JTextField();
		textField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String searchText = textField.getText().trim().toLowerCase();
				DefaultTableModel model = (DefaultTableModel) table.getModel();
				model.setRowCount(0); // clears all rows

				// Loop through ArrayList and add each item that matches the search
				for (account a : repo.account_list) {
				    String fullName = (a.fname + " " + a.lname).toLowerCase();
				    if (fullName.contains(searchText)) {
				        model.addRow(new Object[]{
				            a.id,
				            a.fname,
				            a.lname,
				            a.email,
				            a.access_lvl + " - " + a.access.description
				        });
				    }
				}
			}
		});
		textField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		textField.setColumns(10);
		textField.setBounds(10, 89, 642, 32);
		frame.getContentPane().add(textField);
		
		JComboBox cbSortby = new JComboBox();
		cbSortby.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ID", "First Name", "Last Name", "Email", "Access Level" }));
		cbSortby.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String selectedSort = (String) cbSortby.getSelectedItem();
				if (selectedSort != null) {
				    switch (selectedSort) {
				        case "ID":
				            repo.account_list.sort((a1, a2) -> Integer.compare(a1.id, a2.id));
				            break;
						case "First Name":
							repo.account_list.sort((a1, a2) -> {
								String s1 = (a1.fname == null) ? "" : a1.fname;
								String s2 = (a2.fname == null) ? "" : a2.fname;
								return s1.compareToIgnoreCase(s2);
							});
				            break;
						case "Last Name":
							repo.account_list.sort((a1, a2) -> {
								String s1 = (a1.lname == null) ? "" : a1.lname;
								String s2 = (a2.lname == null) ? "" : a2.lname;
								return s1.compareToIgnoreCase(s2);
							});
				            break;
						case "Email":
							repo.account_list.sort((a1, a2) -> {
								String s1 = (a1.email == null) ? "" : a1.email;
								String s2 = (a2.email == null) ? "" : a2.email;
								return s1.compareToIgnoreCase(s2);
							});
				            break;
				        case "Access Level":
				            repo.account_list.sort((a1, a2) -> Integer.compare(a1.access_lvl, a2.access_lvl));
				            break;
				    }
				    load_accounts(); // Refresh the table after sorting
				}
			}
		});
		cbSortby.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbSortby.setBounds(667, 89, 295, 32);
		frame.getContentPane().add(cbSortby);
		
		JLabel lblName_1_1_1 = new JLabel("Sort by");
		lblName_1_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1_1.setBounds(667, 67, 295, 12);
		frame.getContentPane().add(lblName_1_1_1);
		
		table.getColumnModel().getColumn(0).setResizable(false);
		table.getColumnModel().getColumn(0).setPreferredWidth(58);
		table.getColumnModel().getColumn(0).setMaxWidth(58);
		
		
		btnSetRole.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = table.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select a account to change role.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} int id = (int) table.getValueAt(row, 0); // column 0 = ID
				if(id == current.id) {
					JOptionPane.showMessageDialog(frame, "Cannot change roles for your account", "Same Account", JOptionPane.WARNING_MESSAGE);
					return;
				} account selectedAccount = new account(id);
				
				// Create the combo box with options
				
				String[] accessLevels = new String[repo.access_levels.size()];	
				int idx = 0;
				for (access_level i : repo.access_levels) {
					accessLevels[idx] = String.valueOf(i.level + " - " + i.description);
					idx++;
				}
				
		        JComboBox<String> comboBox = new JComboBox<>(accessLevels);

		        // Show it inside a JOptionPane
		        int result = JOptionPane.showConfirmDialog(
		            null,                      // parent (null = no frame needed)
		            comboBox,                  // the component to display
		            "Select Access Level",     // dialog title
		            JOptionPane.OK_CANCEL_OPTION
		        );

		        // Handle the user’s choice
		        if (result == JOptionPane.OK_OPTION) {
		        	String selectedAccessLevelStr = (String) comboBox.getSelectedItem();
		        	int selectedLevel = Integer.parseInt(selectedAccessLevelStr.split(" - ")[0]);	        	
		        	access_level selectedAccessLevel = new access_level(selectedLevel);
		            selectedAccount.set_access_lvl(selectedAccessLevel);
		            JOptionPane.showMessageDialog(frame, "Access level updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
		            repo.refreshRepositories();
		            load_accounts(); // Refresh the table to show updated access level
		        }
				
			}
		});
		
		btnSeeInfo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = table.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select a account to see info.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} int id = (int) table.getValueAt(row, 0); // column 0 = ID
				System.out.println("Selected Account ID: " + id);
				account selectedAccount = new account(id);
				
				String info = "ID: " + selectedAccount.id + "\n" +
						"First Name: " + selectedAccount.fname + "\n" +
						"Last Name: " + selectedAccount.lname + "\n" +
						"Email: " + selectedAccount.email + "\n" +
						"Access Level: " + selectedAccount.access_lvl + " - " + selectedAccount.access.description + "\n" +
						"Asset Actions:\n" +
						
					    "Asset acquisitions: " + acquisition.get_acquisitionCount_byUserId(selectedAccount.id) + "\n" +
						"Transfers: " + transfer.get_transferCount_byUserId(selectedAccount.id) + "\n" +
					    "Distributions: " + distribution.get_distributionCount_byUserId(selectedAccount.id) + "\n" +
						"Disposals: " + disposal.get_disposalCount_byUserId(selectedAccount.id) + "\n" +
					    "Liquidations: " + liquidation.get_liquidationCount_byUserId(selectedAccount.id)+ "\n" +
						"Payments: " + payment.get_paymentsCount_byUserId(selectedAccount.id) + "\n";
				
				seeInfo infoWindow = new seeInfo(info, null);
				infoWindow.frame.setVisible(true);
					    
			}
		});
	}
}
