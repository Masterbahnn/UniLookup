package main;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.awt.Color;
import java.awt.Component;

import javax.swing.border.MatteBorder;
import javax.swing.border.BevelBorder;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.border.LineBorder;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import database.account;
import database.asset;
import database.receiver;
import database.repositories;

import javax.swing.ScrollPaneConstants;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.ActionEvent;
import javax.swing.JComboBox;

public class receivers {

	JFrame frame;
	private JTextField tfSearch;
	private JTable table;
	private repositories repo = new repositories();
	private account account;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					receivers window = new receivers(new account(1));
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
	public receivers(account user) {
		this.repo = new repositories();
		this.account = user;
		initialize();
	}
	
	private void load_receivers(){
		DefaultTableModel model = (DefaultTableModel) table.getModel();
		model.setRowCount(0); // clears all rows

		// Loop through ArrayList and add each item
		for (receiver a : repo.receivers_list) {
		    model.addRow(new Object[]{
		        a.receiver_id,
		        a.fname,
		        a.lname,
		        a.email
		    });
		}
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setResizable(false);
		frame.getContentPane().setBackground(new Color(255, 204, 204));
		frame.setBounds(100, 100, 986, 580);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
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
				{null, null, null, null},
			},
			new String[] {
				"ID", "First Name", "Second Name", "Email"
			}
		));
		scrollPane.setViewportView(table);
		table.setForeground(Color.BLACK);
		table.setGridColor(new Color(50, 0, 0));
		table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		table.setBackground(new Color(230, 173, 173));
		
		table.getColumnModel().getColumn(0).setResizable(false);
		table.getColumnModel().getColumn(0).setPreferredWidth(58);
		table.getColumnModel().getColumn(0).setMaxWidth(58);
		
		load_receivers();
		
		tfSearch = new JTextField();
		tfSearch.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String searchText = tfSearch.getText().toLowerCase();
				DefaultTableModel model = (DefaultTableModel) table.getModel();
				model.setRowCount(0); // clears all rows

				// Loop through ArrayList and add each item that matches the search
				for (receiver a : repo.receivers_list) {
				    if (a.fname.toLowerCase().contains(searchText) || a.lname.toLowerCase().contains(searchText) || a.email.toLowerCase().contains(searchText)) {
				        model.addRow(new Object[]{
				            a.receiver_id,
				            a.fname,
				            a.lname,
				            a.email
				        });
				    }
				}
			}
		});
		tfSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfSearch.setColumns(10);
		tfSearch.setBounds(10, 89, 635, 32);
		frame.getContentPane().add(tfSearch);
		
		
		JLabel lblName_1 = new JLabel("Name");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 67, 668, 12);
		frame.getContentPane().add(lblName_1);
		
		JButton btnDelete = new JButton("Delete");
		btnDelete.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = table.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
				    JOptionPane.showMessageDialog(frame, "Please select a receiver to process payment.", "No Selection", JOptionPane.WARNING_MESSAGE);
				    return;
				} int id = (int) table.getValueAt(row, 0); // column 0 = ID
				receiver rec = new receiver(id);
				if(rec.delete()) {
					JOptionPane.showMessageDialog(frame, "Receiver deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
					repo.refreshRepositories();
					load_receivers();
				} else {
					JOptionPane.showMessageDialog(frame, "Error deleting receiver. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
				}
				
				
			}
		});
		btnDelete.setForeground(Color.BLACK);
		btnDelete.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnDelete.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnDelete.setBackground(Color.WHITE);
		btnDelete.setBounds(814, 501, 148, 32);
		frame.getContentPane().add(btnDelete);
		
		JButton btnEdit = new JButton("Edit");
		btnEdit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = table.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
				    JOptionPane.showMessageDialog(frame, "Please select a receiver to process payment.", "No Selection", JOptionPane.WARNING_MESSAGE);
				    return;
				} int id = (int) table.getValueAt(row, 0); // column 0 = ID
				forms newwindow = new forms(account, 3, true, id);
				newwindow.frame.addWindowListener(new WindowAdapter() {
					@Override
					public void windowClosed(WindowEvent e) {
						repo.refreshRepositories();
						load_receivers();
					}
				});
				newwindow.frame.setVisible(true);
				
	
				
			}
		});
		btnEdit.setForeground(Color.BLACK);
		btnEdit.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnEdit.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnEdit.setBackground(Color.WHITE);
		btnEdit.setBounds(656, 501, 148, 32);
		frame.getContentPane().add(btnEdit);

		// Apply access control to receiver actions
		AccessControl.setButtonPermission(btnDelete, account, "delete_receiver");
		AccessControl.setButtonPermission(btnEdit, account, "edit_receiver");
		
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
		
		JButton btnAddReceiver = new JButton("Add Receiver");
		btnAddReceiver.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				forms newwindow = new forms(account, 3, false, 0);
				
				newwindow.frame.addWindowListener(new WindowAdapter() {
					@Override
					public void windowClosed(WindowEvent e) {
						repo.refreshRepositories();
						load_receivers();
					}
				});
				newwindow.frame.setVisible(true);
			}
		});
		btnAddReceiver.setForeground(Color.BLACK);
		btnAddReceiver.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddReceiver.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddReceiver.setBackground(Color.WHITE);
		btnAddReceiver.setBounds(833, 14, 129, 32);
		frame.getContentPane().add(btnAddReceiver);

		AccessControl.setButtonPermission(btnAddReceiver, account, "add_receiver");
		
		JLabel lblNewLabel = new JLabel("RECEIVER LISTS");
		lblNewLabel.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		lblNewLabel.setForeground(new Color(255, 255, 255));
		lblNewLabel.setBackground(new Color(128, 0, 0));
		lblNewLabel.setOpaque(true);
		lblNewLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
		lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel.setBounds(0, 0, 972, 57);
		frame.getContentPane().add(lblNewLabel);
		
		JComboBox cbSortby = new JComboBox();
		cbSortby.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ID", "First Name", "Last Name", "Email", "Access Level" }));
		cbSortby.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String selectedSort = (String) cbSortby.getSelectedItem();
				if (selectedSort != null) {
				    switch (selectedSort) {
				        case "ID":
				            repo.receivers_list.sort((r1, r2) -> Integer.compare(r1.receiver_id, r2.receiver_id));
				            break;
						case "First Name":
							repo.receivers_list.sort((r1, r2) -> {
								String s1 = (r1.fname == null) ? "" : r1.fname;
								String s2 = (r2.fname == null) ? "" : r2.fname;
								return s1.compareToIgnoreCase(s2);
							});
				            break;
						case "Last Name":
							repo.receivers_list.sort((r1, r2) -> {
								String s1 = (r1.lname == null) ? "" : r1.lname;
								String s2 = (r2.lname == null) ? "" : r2.lname;
								return s1.compareToIgnoreCase(s2);
							});
				            break;
						case "Email":
							repo.receivers_list.sort((r1, r2) -> {
								String s1 = (r1.email == null) ? "" : r1.email;
								String s2 = (r2.email == null) ? "" : r2.email;
								return s1.compareToIgnoreCase(s2);
							});
				            break;
				        default:
				            break;
				    }
				    load_receivers(); // Refresh the table after sorting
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
	}

}
