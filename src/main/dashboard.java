package main;

import java.awt.EventQueue;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import java.awt.Frame;
import java.awt.Image;
import java.awt.Dimension;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import java.awt.Font;
import javax.swing.SwingConstants;
import javax.swing.border.MatteBorder;
import java.awt.Color;
import java.awt.Component;

import javax.swing.JButton;
import javax.swing.JSeparator;
import javax.swing.JTextPane;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;

import java.awt.Toolkit;
import javax.swing.border.LineBorder;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import java.util.ArrayList;
import java.awt.event.ActionEvent;
import javax.swing.JScrollPane;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.JFileChooser;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import database.account;
import database.repositories;
import database.statistics;
//database class main
import database.building;
import database.asset;
import database.receiver;
import database.liquidation;

//database class logs
import database.payment;
import database.account;
import database.acquisition;
import database.transfer;
import database.disposal;
import database.distribution;

import javax.swing.ScrollPaneConstants;
import javax.swing.border.BevelBorder;
import java.awt.CardLayout;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.DefaultComboBoxModel;
import java.io.File;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.awt.BorderLayout;
import javax.swing.BoxLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.GroupLayout;
import javax.swing.GroupLayout.Alignment;

public class dashboard {

	JFrame frame;
	private JTable tblAssets, tblBuildings;
	private JLayeredPane layeredPane;
	private JPanel Inventories, Liquidations, Buildings, Logs, MainDashbord;
	private JTable tblLiquidations;
	private account acc;
	private repositories repo;
	private statistics stats;
	private JTextField textField;
	private JTextField textField_1;
	private JTextField textField_2;
	private JTextField tfName;
	private JTextField textField_3;
	private JTable tblLogs;
	private JComboBox cbLogsField; // combo for selecting which log to view
	private JComboBox cbLogsSortField; // sort options for logs
	private JLabel lbName;
    
    
	void switch_panel(JPanel panel) {
		layeredPane.removeAll();
		layeredPane.add(panel);
		layeredPane.revalidate();
		layeredPane.repaint();
	}
    
	private DefaultTableModel load_acquisition(JTable table) {
		DefaultTableModel model = (DefaultTableModel) table.getModel();
		model.setRowCount(0); // clears all rows
        
		for (acquisition a : repo.acquisitions_list) {
            
			model.addRow(new Object[]{
				a.acquisition_id,
				a.acc.email,
				"("+ a.asset_id + ") " + a.asset.asset_name,
				a.building.buiding_name,
				a.acquision_date
			});
		}
		return model;
	}
    
	private DefaultTableModel load_transfer(JTable table) {
		DefaultTableModel model = (DefaultTableModel) table.getModel();
		model.setRowCount(0); // clears all rows
        
		for (transfer a : repo.transfers_list) {
            
			model.addRow(new Object[]{
				a.transfer_id,
				a.acc.email,
				"("+ a.asset_id + ") " + a.asset.asset_name,
				a.building_from.buiding_name,
				a.building_to.buiding_name,
				a.transfer_date
			});
		}
		return model;
	}
    
	private DefaultTableModel load_distribution(JTable table) {
		DefaultTableModel model = (DefaultTableModel) table.getModel();
		model.setRowCount(0); // clears all rows
        
		for (distribution a : repo.distributions_list) {
            
			model.addRow(new Object[]{
				a.distribution_id,
				a.acc.email,
				"("+ a.asset_id + ") " + a.asset.asset_name,
				a.receiver.email,
				a.distribution_quantity,
				a.distribution_date
			});
		}
		return model;
	}
    
	private DefaultTableModel load_payments(JTable table) {
		DefaultTableModel model = (DefaultTableModel) table.getModel();
		model.setRowCount(0); // clears all rows
        
		for (payment a : repo.payment_list) {
            
			model.addRow(new Object[]{
				a.payment_id,
				a.acc.email,
				"("+ a.liquidation_id + ") " + a.lq_info.asset_info.asset_name,
				a.receiver.email,
				a.payment_quantity,
				a.payment_date
			});
		}
		return model;
	}
    
	private DefaultTableModel load_disposals(JTable table) {
		DefaultTableModel model = (DefaultTableModel) table.getModel();
		model.setRowCount(0); // clears all rows
        
		for (disposal a : repo.disposals_list) {
            
			model.addRow(new Object[]{
				a.disposal_date,
				a.account_info.email,
				"("+ a.asset_id + ") " + a.asset_info.asset_name,
				a.disposal_quantity,
				a.disposal_reason,
				a.disposal_date
			});
		}
		return model;
	}

	// Helper to escape CSV fields safely
	private String escapeCSV(Object o) {
		if (o == null) return "\"\"";
		String s = o.toString();
		s = s.replace("\"", "\"\"");
		return "\"" + s + "\"";
	}

	// --- Search helpers that return table models for the Logs panel ---
	private DefaultTableModel search_acquisition(JTable table, String name) {
		DefaultTableModel model = new DefaultTableModel(new Object[][] {}, new String[] {"ID", "Accountable Person", "(asset_id) Asset Name", "Building", "Acquisition Date"});
		for (acquisition a : repo.acquisitions_list) {
			// simple name match on account email or asset name
			if (name == null || name.isEmpty() || (a.acc != null && a.acc.email != null && a.acc.email.toLowerCase().contains(name.toLowerCase())) || (a.asset != null && a.asset.asset_name != null && a.asset.asset_name.toLowerCase().contains(name.toLowerCase()))) {
				model.addRow(new Object[] { a.acquisition_id, a.acc != null ? a.acc.email : "", "(" + a.asset_id + ") " + (a.asset != null ? a.asset.asset_name : ""), a.building != null ? a.building.buiding_name : "", a.acquision_date });
			}
		}
		return model;
	}

	private DefaultTableModel search_transfer(JTable table, String name) {
		DefaultTableModel model = new DefaultTableModel(new Object[][] {}, new String[] {"ID", "Accountable Person", "(asset_id) Asset Name", "Building from", "Building to", "Transfer Date"});
		String key = name != null ? name.toLowerCase() : "";
		for (transfer t : repo.transfers_list) {
			boolean match = name == null || name.isEmpty();
			try {
				if (!match && t.acc != null && t.acc.email != null && t.acc.email.toLowerCase().contains(key)) match = true;
				if (!match && t.asset != null && t.asset.asset_name != null && t.asset.asset_name.toLowerCase().contains(key)) match = true;
				if (!match && t.building_from != null && t.building_from.buiding_name != null && t.building_from.buiding_name.toLowerCase().contains(key)) match = true;
				if (!match && t.building_to != null && t.building_to.buiding_name != null && t.building_to.buiding_name.toLowerCase().contains(key)) match = true;
			} catch (Exception e) { }
			if (match) model.addRow(new Object[] { t.transfer_id, t.acc != null ? t.acc.email : "", "(" + t.asset_id + ") " + (t.asset != null ? t.asset.asset_name : ""), t.building_from != null ? t.building_from.buiding_name : "", t.building_to != null ? t.building_to.buiding_name : "", t.transfer_date });
		}
		return model;
	}

	private DefaultTableModel search_distribution(JTable table, String name) {
		DefaultTableModel model = new DefaultTableModel(new Object[][] {}, new String[] {"ID", "Accountable Person", "(asset_id) Asset Name", "Receiver", "Quantity", "Distribution Date"});
		for (distribution d : repo.distributions_list) {
			if (name == null || name.isEmpty() || (d.acc != null && d.acc.email != null && d.acc.email.toLowerCase().contains(name.toLowerCase())) || (d.asset != null && d.asset.asset_name != null && d.asset.asset_name.toLowerCase().contains(name.toLowerCase())) ) {
				model.addRow(new Object[] { d.distribution_id, d.acc != null ? d.acc.email : "", "(" + d.asset_id + ") " + (d.asset != null ? d.asset.asset_name : ""), d.receiver != null ? d.receiver.email : "", d.distribution_quantity, d.distribution_date });
			}
		}
		return model;
	}

	private DefaultTableModel search_payment(JTable table, String name) {
		DefaultTableModel model = new DefaultTableModel(new Object[][] {}, new String[] {"ID", "Accountable Person", "Liquidated Asset", "Receiver", "Quantity", "Payment Date"});
		for (payment p : repo.payment_list) {
			if (name == null || name.isEmpty() || (p.acc != null && p.acc.email != null && p.acc.email.toLowerCase().contains(name.toLowerCase())) || (p.lq_info != null && p.lq_info.asset_info != null && p.lq_info.asset_info.asset_name != null && p.lq_info.asset_info.asset_name.toLowerCase().contains(name.toLowerCase())) ) {
				model.addRow(new Object[] { p.payment_id, p.acc != null ? p.acc.email : "", "(" + p.liquidation_id + ") " + (p.lq_info != null && p.lq_info.asset_info != null ? p.lq_info.asset_info.asset_name : ""), p.receiver != null ? p.receiver.email : "", p.payment_quantity, p.payment_date });
			}
		}
		return model;
	}

	private DefaultTableModel search_disposal(JTable table, String name) {
		DefaultTableModel model = new DefaultTableModel(new Object[][] {}, new String[] {"ID", "Accountable Person", "Disposed Asset", "Quantity", "Reason", "Disposal Date"});
		for (disposal d : repo.disposals_list) {
			if (name == null || name.isEmpty() || (d.account_info != null && d.account_info.email != null && d.account_info.email.toLowerCase().contains(name.toLowerCase())) || (d.asset_info != null && d.asset_info.asset_name != null && d.asset_info.asset_name.toLowerCase().contains(name.toLowerCase())) ) {
				model.addRow(new Object[] { d.disposal_id, d.account_info != null ? d.account_info.email : "", "(" + d.asset_id + ") " + (d.asset_info != null ? d.asset_info.asset_name : ""), d.disposal_quantity, d.disposal_reason, d.disposal_date });
			}
		}
		return model;
	}

	/**
	 * Refresh the logs data and table layout according to the current
	 * selection in cbLogsField. This forces repository refresh and
	 * reloads the appropriate table model.
	 */
	private void refreshLogsView() {
		if (cbLogsField == null || cbLogsSortField == null || tblLogs == null) return;

		// ensure latest repository data
		repo.refreshRepositories();

		String selected = (String) cbLogsField.getSelectedItem();
		// update available sort options for the selected log using repository helper
		cbLogsSortField.setModel(new DefaultComboBoxModel(repo.getSortOptions(selected)));

		tblLogs.removeAll();

		if (selected.equals("Acquisition")) {
			tblLogs.setModel(new DefaultTableModel(
					new Object[][] {{null, null, null, null, null, null}},
					new String[] {"ID", "Accountable Person", "(asset_id) Asset Name", "Building", "Acquisition Date"}
			));
			load_acquisition(tblLogs);
		} else if (selected.equals("Transfer")) {
			tblLogs.setModel(new DefaultTableModel(
					new Object[][] {{null, null, null, null, null, null}},
					new String[] {"ID", "Accountable Person", "(asset_id) Asset Name", "Building from", "Building to", "Transfer Date"}
			));
			load_transfer(tblLogs);
		} else if (selected.equals("Distribution")) {
			tblLogs.setModel(new DefaultTableModel(
					new Object[][] {{null, null, null, null, null, null}},
					new String[] {"ID", "Accountable Person", "(asset_id) Asset Name", "Receiver", "Quantity", "Distribution Date"}
			));
			load_distribution(tblLogs);
		} else if (selected.equals("Payment")) {
			tblLogs.setModel(new DefaultTableModel(
					new Object[][] {{null, null, null, null, null, null}},
					new String[] {"ID", "Accountable Person", "Liquidated Asset", "Receiver", "Quantity", "Payment Date"}
			));
			load_payments(tblLogs);
		} else if (selected.equals("Disposal")) {
			tblLogs.setModel(new DefaultTableModel(
					new Object[][] {{null, null, null, null, null, null}},
					new String[] {"ID", "Accountable Person", "Disposed Asset", "Quantity", "Reason", "Disposal Date"}
			));
			load_disposals(tblLogs);
		}
	}

	/**
	 * Auto-set expiration on assets and liquidations.
	 * Called when the program opens to check and update expired items.
	 */
	private void autoSetExpiration() {
		int assetsExpired = 0;
		int liquidationsExpired = 0;
		
		try {
			// Check all assets for expiration
			for (asset a : repo.asset_list) {
				if (a.check_and_update_expiration()) {
					assetsExpired++;
					System.out.println("Asset " + a.asset_id + " (" + a.asset_name + ") marked as Expired");
				}
			}
			
			// Check all liquidations for expiration
			for (liquidation l : repo.liquidations_list) {
				if (l.check_and_update_expiration()) {
					liquidationsExpired++;
					System.out.println("Liquidation " + l.liquidation_id + " marked as Expired");
				}
			}
			
			// Refresh repositories if any items were updated
			if (assetsExpired > 0 || liquidationsExpired > 0) {
				repo.refreshRepositories();
				System.out.println("Auto-expiration: " + assetsExpired + " assets and " + liquidationsExpired + " liquidations updated");
			}
		} catch (Exception e) {
			System.err.println("Error during auto-expiration check: " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					dashboard window = new dashboard(new account(12));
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
	public dashboard(account acc) {
		this.acc = acc;
		this.repo = new repositories();
		this.stats = new statistics();
        
		System.out.println("Assets loaded: " + repo.asset_list.size());
		System.out.println("Buildings loaded: " + repo.buildings_list.size());
		System.out.println("Receivers loaded: " + repo.receivers_list.size());
        
		// Auto-set expiration on assets and liquidations when program opens
		autoSetExpiration();
        
		initialize();
		ini_inventories();
		ini_buildings();
		ini_liquidations();
		ini_logs();
		ini_mainDashboard();
	}

	private void load_inventory_list() {
		DefaultTableModel model = (DefaultTableModel) tblAssets.getModel();
		model.setRowCount(0); // clears all rows

		// Loop through ArrayList and add each item
		for (asset a : repo.asset_list) {
			model.addRow(new Object[]{
				a.asset_id,
				a.asset_name,
				a.asset_quantity,
				a.asset_status,
				a.building_info.buiding_name,
				a.acquisition_date,
				a.expiration_date
			});
		}
	}

	private void load_building_list() {
		DefaultTableModel model = (DefaultTableModel) tblBuildings.getModel();
		model.setRowCount(0); // clears all rows

		// Loop through ArrayList and add each item
		for (building a : repo.buildings_list) {
			int count = repo.getBuildingAssetCount(a.building_id);
            
			model.addRow(new Object[]{
				a.building_id,
				a.buiding_name,
				a.building_type,
				count
			});
		}
	}

	private void load_liquidation_list() {
		DefaultTableModel model = (DefaultTableModel) tblLiquidations.getModel();
		model.setRowCount(0); // clears all rows
		// Loop through ArrayList and add each item
		for (liquidation a : repo.liquidations_list) {
			model.addRow(new Object[]{
				a.liquidation_id,
				a.asset_info.asset_name,
				a.liquidation_price,
				a.liquidation_quantity,
				a.account_info.email,
				a.expiration_date, 
				a.liquidation_status
			});
		}
	}

	private void ini_inventories() {
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		scrollPane.setBackground(new Color(255, 255, 255));
		scrollPane.setForeground(new Color(0, 0, 0));
		scrollPane.setFont(new Font("Segoe UI", Font.PLAIN, 22));
		scrollPane.setBounds(10, 117, 1520, 499);
		Inventories.add(scrollPane);
    
        
		tblAssets = new JTable(){
			@Override
			public boolean isCellEditable(int row, int column) {
				return false; // ✅ makes all cells non-editable
			}
		};
		tblAssets.setBackground(new Color(230, 173, 173));
		tblAssets.setForeground(new Color(0, 0, 0));
		tblAssets.setGridColor(new Color(50, 0, 0));
        
		tblAssets.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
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
        
        
		tblAssets.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		tblAssets.setModel(new DefaultTableModel(
			new Object[][] {
				{null, null, null, null, null, null, null},
			},
			new String[] {
				"ID", "Name", "Quantity", "Status", "Building", "Aquisition Date", "Expiration Date"
			}
		));
		tblAssets.getColumnModel().getColumn(0).setResizable(false);
		tblAssets.getColumnModel().getColumn(0).setPreferredWidth(58);
		tblAssets.getColumnModel().getColumn(0).setMaxWidth(58);
		tblAssets.getColumnModel().getColumn(1).setResizable(false);
		tblAssets.getColumnModel().getColumn(1).setPreferredWidth(400);
		tblAssets.getColumnModel().getColumn(1).setMaxWidth(400);
		tblAssets.getColumnModel().getColumn(2).setResizable(false);
		tblAssets.getColumnModel().getColumn(2).setPreferredWidth(90);
		tblAssets.getColumnModel().getColumn(2).setMaxWidth(90);
		tblAssets.getColumnModel().getColumn(3).setResizable(false);
		tblAssets.getColumnModel().getColumn(3).setPreferredWidth(90);
		tblAssets.getColumnModel().getColumn(3).setMaxWidth(90);
		tblAssets.getColumnModel().getColumn(4).setResizable(false);
		tblAssets.getColumnModel().getColumn(4).setPreferredWidth(400);
		tblAssets.getColumnModel().getColumn(4).setMaxWidth(400);
		tblAssets.getColumnModel().getColumn(5).setResizable(false);
		tblAssets.getColumnModel().getColumn(5).setPreferredWidth(200);
		tblAssets.getColumnModel().getColumn(5).setMaxWidth(200);
		tblAssets.getColumnModel().getColumn(6).setPreferredWidth(100);
		scrollPane.setViewportView(tblAssets);    
        
		load_inventory_list();
        
        
		JButton btnSeeInfo = new JButton("See Info");
		btnSeeInfo.setForeground(Color.BLACK);
		btnSeeInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnSeeInfo.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnSeeInfo.setBackground(Color.WHITE);
		btnSeeInfo.setBounds(10, 658, 149, 40);
		Inventories.add(btnSeeInfo);
        
		JButton btnAddAsset = new JButton("Add Asset");
		btnAddAsset.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddAsset.setBackground(new Color(255, 255, 255));
		btnAddAsset.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddAsset.setBounds(1381, 9, 149, 33);
		Inventories.add(btnAddAsset);
		JButton btnEdit = new JButton("Edit");

		btnEdit.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnEdit.setForeground(new Color(0, 0, 0));
		btnEdit.setBackground(new Color(255, 255, 255));
		btnEdit.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnEdit.setBounds(745, 658, 149, 40);
		Inventories.add(btnEdit);
        
		JButton btnTransfer = new JButton("Transfer");
		btnTransfer.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnTransfer.setForeground(new Color(0, 0, 0));
		btnTransfer.setBackground(new Color(255, 255, 255));
		btnTransfer.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnTransfer.setBounds(904, 658, 149, 40);
		Inventories.add(btnTransfer);
        
		JButton btnDistribute = new JButton("Distribute");
		btnDistribute.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnDistribute.setForeground(new Color(0, 0, 0));
		btnDistribute.setBackground(new Color(255, 255, 255));
		btnDistribute.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnDistribute.setBounds(1063, 658, 149, 40);
		Inventories.add(btnDistribute);
        
		JButton btnDispose = new JButton("Dispose");
		btnDispose.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnDispose.setForeground(new Color(0, 0, 0));
		btnDispose.setBackground(new Color(255, 255, 255));
		btnDispose.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnDispose.setBounds(1222, 658, 149, 40);
		Inventories.add(btnDispose);
        
		JButton btnLiquidate = new JButton("Liquidate");
		btnLiquidate.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnLiquidate.setForeground(new Color(0, 0, 0));
		btnLiquidate.setBackground(new Color(255, 255, 255));
		btnLiquidate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnLiquidate.setBounds(1381, 658, 149, 40);
		Inventories.add(btnLiquidate);

		// Apply access control for Inventories panel buttons using AccessControl helper
		AccessControl.setButtonPermission(btnAddAsset, acc, "add_asset");
		AccessControl.setButtonPermission(btnEdit, acc, "edit_asset");
		AccessControl.setButtonPermission(btnTransfer, acc, "transfer");
		AccessControl.setButtonPermission(btnDistribute, acc, "distribute");
		AccessControl.setButtonPermission(btnDispose, acc, "dispose");
		AccessControl.setButtonPermission(btnLiquidate, acc, "liquidate");
        
		JLabel pnlHeader_Inventories = new JLabel("    Current Assets");
		pnlHeader_Inventories.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		pnlHeader_Inventories.setBackground(new Color(220, 220, 220));
		pnlHeader_Inventories.setOpaque(true);
		pnlHeader_Inventories.setFont(new Font("Segoe UI", Font.BOLD, 24));
		pnlHeader_Inventories.setBounds(0, 2, 1540, 49);
		Inventories.add(pnlHeader_Inventories);
        
		JComboBox cbStatus = new JComboBox();
		cbStatus.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String name = textField.getText().trim();
				String status = cbStatus.getSelectedItem().toString();
                
				DefaultTableModel model = (DefaultTableModel) tblAssets.getModel();
				model.setRowCount(0); // clears all rows

				// Loop through ArrayList and add each item
				for (asset a : repo.asset_list) {
					boolean matchesName = name.isEmpty() || a.asset_name.toLowerCase().contains(name.toLowerCase());
					boolean matchesStatus = status.equals("All") || a.asset_status.equals(status);
                    
					if (matchesName && matchesStatus) {
						model.addRow(new Object[]{
							a.asset_id,
							a.asset_name,
							a.asset_quantity,
							a.asset_status,
							a.building_info.buiding_name,
							a.acquisition_date,
							a.expiration_date
						});
					}
				}
			}
		});
		cbStatus.setBackground(Color.WHITE);
		cbStatus.setModel(new DefaultComboBoxModel(asset.status));
		cbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbStatus.setBounds(528, 75, 295, 32);
    
        
        
		Inventories.add(cbStatus);
        
		textField = new JTextField();
		textField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String name = textField.getText().trim();
				String status = cbStatus.getSelectedItem().toString();
                
				DefaultTableModel model = (DefaultTableModel) tblAssets.getModel();
				model.setRowCount(0); // clears all rows

				// Loop through ArrayList and add each item
				for (asset a : repo.asset_list) {
					boolean matchesName = name.isEmpty() || a.asset_name.toLowerCase().contains(name.toLowerCase());
					boolean matchesStatus = status.equals("All") || a.asset_status.equals(status);
                    
					if (matchesName && matchesStatus) {
						model.addRow(new Object[]{
							a.asset_id,
							a.asset_name,
							a.asset_quantity,
							a.asset_status,
							a.building_info.buiding_name,
							a.acquisition_date,
							a.expiration_date
						});
					}
				}
			}
		});
		textField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		textField.setColumns(10);
		textField.setBounds(10, 75, 508, 32);
		Inventories.add(textField);
        
		JLabel lblName_1_1 = new JLabel("Status");
		lblName_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1.setBounds(528, 53, 295, 12);
		Inventories.add(lblName_1_1);
        
		JLabel lblName_1 = new JLabel("Name");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 53, 508, 12);
		Inventories.add(lblName_1);
        
		JComboBox cbSortby = new JComboBox();
		
		// Use asset-specific sort options to match sort_assets() keys
		cbSortby.setModel(new DefaultComboBoxModel(repo.assetSortBy));
		cbSortby.setBackground(Color.WHITE);
		cbSortby.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbSortby.setBounds(1235, 74, 295, 32);
		
		Inventories.add(cbSortby);
        
		JLabel lblName_1_1_1 = new JLabel("Sort by");
		lblName_1_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1_1.setBounds(1235, 52, 295, 12);
		Inventories.add(lblName_1_1_1);
		btnSeeInfo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblAssets.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select a asset to see info.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} int id = (int) tblAssets.getValueAt(row, 0); // column 0 = ID
				asset a = new asset(id);
				String info = "ID: " + a.asset_id + "\n" +
						"Accountable Person: " + a.account_info.email + "\n" +
						"Name: " + a.asset_name + "\n" +
						"Quantity: " + a.asset_quantity + "\n" +
						"Status: " + a.asset_status + "\n" +
						"Building: " + a.building_info.buiding_name + "\n" +
						"Asset price: " + a.asset_price + "\n" +
						"Asset quantity: " + a.asset_quantity + "\n" +
						"Acquisition Date: " + a.acquisition_date + "\n" +
						"Expiration Date: " + a.expiration_date + "\n" +
						"Updated Date: " + a.update_date;
				seeInfo infoWindow = new seeInfo(info, a.asset_picture);
				infoWindow.frame.setVisible(true);
			}
		});
		btnAddAsset.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				forms anotherwindow = new forms(acc, 1, false, 0);
				// refresh when the child form is closed
				anotherwindow.frame.addWindowListener(new WindowAdapter() {
					public void windowClosed(WindowEvent ev) {
						repo.refreshRepositories();
						load_inventory_list();
					}
				});
				anotherwindow.frame.setVisible(true);
			}
		});
		btnEdit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblAssets.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select an asset to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				}
                
				int id = (int) tblAssets.getValueAt(row, 0); // column 0 = ID
				forms anotherwindow = new forms(acc, 1, true, id);
				anotherwindow.frame.addWindowListener(new WindowAdapter() {
					public void windowClosed(WindowEvent ev) {
						repo.refreshRepositories();
						load_inventory_list();
					}
				});
				anotherwindow.frame.setVisible(true);
			}
		});
		btnTransfer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblAssets.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select an asset to transfer.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} int id = (int) tblAssets.getValueAt(row, 0); // column 0 = ID
				asset a = new asset(id);
				if(a.asset_status.equals(asset.status[2]) || a.asset_status.equals(asset.status[3]) || a.asset_status.equals(asset.status[4]) || a.asset_status.equals(asset.status[5])) {
					JOptionPane.showMessageDialog(frame, "Cannot transfer asset, already processed or under liquidation" , "Invalid Action", JOptionPane.WARNING_MESSAGE);
					return;
				}
                
				// open transfer form (type 8)
				forms anotherwindow = new forms(acc, 8, true, id);
				anotherwindow.frame.addWindowListener(new WindowAdapter() {
					public void windowClosed(WindowEvent ev) {
						repo.refreshRepositories();
						load_inventory_list();
						load_building_list();
					}
				});
				anotherwindow.frame.setVisible(true);
                
			}
		});
		btnDistribute.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblAssets.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select an asset to distribute.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} int id = (int) tblAssets.getValueAt(row, 0); // column 0 = ID
				asset a = new asset(id);
				if(a.asset_status.equals(asset.status[2]) || a.asset_status.equals(asset.status[3]) || a.asset_status.equals(asset.status[4]) || a.asset_status.equals(asset.status[5])) {
					JOptionPane.showMessageDialog(frame, "Cannot transfer asset, already processed or under liquidation" , "Invalid Action", JOptionPane.WARNING_MESSAGE);
					return;
				}
				// open distribute form (type 6)
				forms anotherwindow = new forms(acc, 6, true, id);
				anotherwindow.frame.addWindowListener(new WindowAdapter() {
					public void windowClosed(WindowEvent ev) {
						repo.refreshRepositories();
						load_inventory_list();
						// distributions affect logs as well
						// reload current logs view if needed (simplest: reset acquisition view)
						// tblLogs will be reloaded when user switches view; keep consistent data now
					}
				});
				anotherwindow.frame.setVisible(true);
			}
		});
		btnDispose.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblAssets.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select an asset to dispose.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				}int id = (int) tblAssets.getValueAt(row, 0); // column 0 = ID
				asset a = new asset(id);
				if(a.asset_status.equals(asset.status[2]) || a.asset_status.equals(asset.status[3]) || a.asset_status.equals(asset.status[4]) || a.asset_status.equals(asset.status[5])) {
					JOptionPane.showMessageDialog(frame, "Cannot transfer asset, already processed or under liquidation" , "Invalid Action", JOptionPane.WARNING_MESSAGE);
					return;
				}
				// open dispose form (type 7)
				forms anotherwindow = new forms(acc, 7, true, id);
				anotherwindow.frame.addWindowListener(new WindowAdapter() {
					public void windowClosed(WindowEvent ev) {
						repo.refreshRepositories();
						load_inventory_list();
					}
				});
				anotherwindow.frame.setVisible(true);
			}
		});
		btnLiquidate.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblAssets.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select an asset to liquidate.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} int id = (int) tblAssets.getValueAt(row, 0); // column 0 = ID
				asset a = new asset(id);
				if(a.asset_status.equals(asset.status[2]) || a.asset_status.equals(asset.status[3]) || a.asset_status.equals(asset.status[4]) || a.asset_status.equals(asset.status[5])) {
					JOptionPane.showMessageDialog(frame, "Cannot transfer asset, already processed or under liquidation" , "Invalid Action", JOptionPane.WARNING_MESSAGE);
					return;
				}
                
				// open liquidation form (type 4)
				forms anotherwindow = new forms(acc, 4, false, id);
				anotherwindow.frame.addWindowListener(new WindowAdapter() {
					public void windowClosed(WindowEvent ev) {
						repo.refreshRepositories();
						load_inventory_list();
						load_liquidation_list();
					}
				});
				anotherwindow.frame.setVisible(true);
			}
		});
		cbSortby.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ArrayList<asset> ab = repo.sort_assets(cbSortby.getSelectedItem().toString());
				DefaultTableModel model = (DefaultTableModel) tblAssets.getModel();
				model.setRowCount(0); // clears all rows
				// Loop through ArrayList and add each item
				for (asset a : ab) {
					model.addRow(new Object[]{
						a.asset_id,
						a.asset_name,
						a.asset_quantity,
						a.asset_status,
						a.building_info.buiding_name,
						a.acquisition_date,
						a.expiration_date
					});
				}
			}
		});

	}
    
	private void ini_buildings() {
		JButton btnAddBuilding = new JButton("Add Building");
		btnAddBuilding.setForeground(Color.BLACK);
		btnAddBuilding.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddBuilding.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddBuilding.setBackground(Color.WHITE);
		btnAddBuilding.setBounds(1381, 9, 149, 33);
		Buildings.add(btnAddBuilding);
        
		JButton btnDelete = new JButton("Delete");
		btnDelete.setForeground(Color.BLACK);
		btnDelete.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnDelete.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnDelete.setBackground(Color.WHITE);
		btnDelete.setBounds(1381, 658, 149, 40);
		Buildings.add(btnDelete);
        
		JButton btnEdit_1 = new JButton("Edit");
		btnEdit_1.setForeground(Color.BLACK);
		btnEdit_1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnEdit_1.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnEdit_1.setBackground(Color.WHITE);
		btnEdit_1.setBounds(1222, 658, 149, 40);
		Buildings.add(btnEdit_1);
        
		JButton btnSeeInfo = new JButton("See Info");
		btnSeeInfo.setForeground(Color.BLACK);
		btnSeeInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnSeeInfo.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnSeeInfo.setBackground(Color.WHITE);
		btnSeeInfo.setBounds(10, 658, 149, 40);
		Buildings.add(btnSeeInfo);

		// Apply access controls for Buildings panel using AccessControl helper
		AccessControl.setButtonPermission(btnAddBuilding, acc, "manage_building");
		AccessControl.setButtonPermission(btnEdit_1, acc, "manage_building");
		AccessControl.setButtonPermission(btnDelete, acc, "manage_building");
        
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		scrollPane.setBackground(new Color(255, 255, 255));
		scrollPane.setForeground(new Color(0, 0, 0));
		scrollPane.setFont(new Font("Segoe UI", Font.PLAIN, 22));
		scrollPane.setBounds(10, 117, 1520, 499);
		Buildings.add(scrollPane);
        
		tblBuildings = new JTable(){
			@Override
			public boolean isCellEditable(int row, int column) {
				return false; // ✅ makes all cells non-editable
			}
		};
		scrollPane.setViewportView(tblBuildings);
		tblBuildings.setBackground(new Color(230, 173, 173));
		tblBuildings.setForeground(new Color(0, 0, 0));
		tblBuildings.setGridColor(new Color(50, 0, 0));
		tblBuildings.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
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
        
		tblBuildings.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		tblBuildings.setModel(new DefaultTableModel(
			new Object[][] {
				{null, null, null, null},
			},
			new String[] {
				"ID", "Name", "Type", "Asset Count"
			}
		));
		tblBuildings.getColumnModel().getColumn(0).setResizable(false);
		tblBuildings.getColumnModel().getColumn(0).setPreferredWidth(58);
		tblBuildings.getColumnModel().getColumn(0).setMaxWidth(58);
		tblBuildings.getColumnModel().getColumn(1).setResizable(false);
		tblBuildings.getColumnModel().getColumn(1).setPreferredWidth(1000);
		tblBuildings.getColumnModel().getColumn(1).setMaxWidth(1000);
        
		load_building_list();
        
        
		JLabel pnlHeader_Buildings = new JLabel("    University Buildings");
		pnlHeader_Buildings.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		pnlHeader_Buildings.setBackground(new Color(220, 220, 220));
		pnlHeader_Buildings.setOpaque(true);
		pnlHeader_Buildings.setFont(new Font("Segoe UI", Font.BOLD, 24));
		pnlHeader_Buildings.setBounds(0, 2, 1540, 49);
		Buildings.add(pnlHeader_Buildings);
        
		textField_1 = new JTextField();
		textField_1.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		textField_1.setColumns(10);
		textField_1.setBounds(10, 75, 508, 32);
		Buildings.add(textField_1);
        
		JLabel lblName_1 = new JLabel("Name");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 53, 508, 12);
		Buildings.add(lblName_1);
        
		JComboBox cbSortby = new JComboBox();
		cbSortby.setModel(new DefaultComboBoxModel(repo.buildingSortBy));
		cbSortby.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbSortby.setBounds(1235, 75, 295, 32);
		Buildings.add(cbSortby);
        
		JLabel lblName_1_1_1 = new JLabel("Sort by");
		lblName_1_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1_1.setBounds(1235, 53, 295, 12);
		Buildings.add(lblName_1_1_1);
        
		btnAddBuilding.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				forms anotherwindow = new forms(acc, 2, false, 0);
				anotherwindow.frame.addWindowListener(new WindowAdapter() {
					public void windowClosed(WindowEvent ev) {
						repo.refreshRepositories();
						load_building_list();
					}
				});
				anotherwindow.frame.setVisible(true);
			}
		});
		btnDelete.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblBuildings.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select a building to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				}
                
				int id = (int) tblBuildings.getValueAt(row, 0); // column 0 = ID
				int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to delete this building?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
				if (confirm == JOptionPane.YES_OPTION) {
					building n = new building(id);
					if (n.delete_building()) {
						JOptionPane.showMessageDialog(frame, "Building deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
						repo.refreshRepositories();
						// Refresh the table model here
					} else {
						JOptionPane.showMessageDialog(frame, "Failed to delete building. Make sure there are no assets assigned to it.", "Error", JOptionPane.ERROR_MESSAGE);
					}
				} 
                
				repo.refreshRepositories();
				load_building_list();
			}
		});
		btnEdit_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblBuildings.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select a building to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} else {
					int id = (int) tblBuildings.getValueAt(row, 0); // column 0 = ID
								forms anotherwindow = new forms(acc, 2, true, id);
								anotherwindow.frame.addWindowListener(new WindowAdapter() {
									public void windowClosed(WindowEvent ev) {
										repo.refreshRepositories();
										load_building_list();
									}
								});
								anotherwindow.frame.setVisible(true);
							}
			}
		});
		btnSeeInfo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblBuildings.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select a building to see info.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} int id = (int) tblBuildings.getValueAt(row, 0); // column 0 = ID
				building a = new building(id);
				String info = "ID: " + a.building_id + "\n" +
					"Name: " + a.buiding_name + "\n" +
					"Type: " + a.building_type + "\n" +
					"Number of Assets: " + repo.getBuildingAssetCount(a.building_id);
				seeInfo infoWindow = new seeInfo(info, null);
				infoWindow.frame.setVisible(true);
			}
		});

		textField_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String name = textField_1.getText().trim();
                
				DefaultTableModel model = (DefaultTableModel) tblBuildings.getModel();
				model.setRowCount(0); // clears all rows
 
				// Loop through ArrayList and add each item
				for (building a : repo.buildings_list) {
					boolean matchesName = name.isEmpty() || a.buiding_name.toLowerCase().contains(name.toLowerCase());
                    
					if (matchesName) {
						int count = repo.getBuildingAssetCount(a.building_id);
						model.addRow(new Object[]{
							a.building_id,
							a.buiding_name,
							a.building_type,
							count
						});
					}
				}
			}
		});
		cbSortby.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ArrayList<building> ab = repo.sort_buildings(cbSortby.getSelectedItem().toString());
				DefaultTableModel model = (DefaultTableModel) tblBuildings.getModel();
				model.setRowCount(0); // clears all rows
				// Loop through ArrayList and add each item
				for (building a : ab) {
					int count = repo.getBuildingAssetCount(a.building_id);
					model.addRow(new Object[]{
						a.building_id,
						a.buiding_name,
						a.building_type,
						count
					});
				}
			}
		});
	}
    
	private void ini_liquidations(){
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		scrollPane.setBackground(new Color(255, 255, 255));
		scrollPane.setForeground(new Color(0, 0, 0));
		scrollPane.setFont(new Font("Segoe UI", Font.PLAIN, 22));
		scrollPane.setBounds(10, 117, 1520, 499);
		Liquidations.add(scrollPane);
        
		tblLiquidations = new JTable(){
			@Override
			public boolean isCellEditable(int row, int column) {
				return false; // ✅ makes all cells non-editable
			}
		};
		tblLiquidations.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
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
		tblLiquidations.setModel(new DefaultTableModel(
			new Object[][] {
				{null, null, null, null, null, null, null},
			},
			new String[] {
				"ID", "Name of Asset", "Price (Per Unit)", "Quantity", "Liquidation by", "Expiration Date", "Status"
			}
		));
		scrollPane.setViewportView(tblLiquidations);
		tblLiquidations.setForeground(Color.BLACK);
		tblLiquidations.setGridColor(new Color(50, 0, 0));
		tblLiquidations.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		tblLiquidations.setBackground(new Color(230, 173, 173));
        
		tblLiquidations.getColumnModel().getColumn(0).setResizable(false);
		tblLiquidations.getColumnModel().getColumn(0).setPreferredWidth(58);
		tblLiquidations.getColumnModel().getColumn(0).setMaxWidth(58);
        
		load_liquidation_list();
        
		JButton btnPayment = new JButton("Process Payment");
		btnPayment.setForeground(Color.BLACK);
		btnPayment.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnPayment.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnPayment.setBackground(Color.WHITE);
		btnPayment.setBounds(1381, 658, 149, 40);
		Liquidations.add(btnPayment);
        
		JButton btnCancelLiquidation = new JButton("Cancel Liquidation");
		btnCancelLiquidation.setForeground(Color.BLACK);
		btnCancelLiquidation.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnCancelLiquidation.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnCancelLiquidation.setBackground(Color.WHITE);
		btnCancelLiquidation.setBounds(1222, 658, 149, 40);
		Liquidations.add(btnCancelLiquidation);
        
		JLabel pnlHeader_Liquidation = new JLabel("    Liquidations");
		pnlHeader_Liquidation.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		pnlHeader_Liquidation.setBackground(new Color(220, 220, 220));
		pnlHeader_Liquidation.setOpaque(true);
		pnlHeader_Liquidation.setFont(new Font("Segoe UI", Font.BOLD, 24));
		pnlHeader_Liquidation.setBounds(0, 2, 1540, 49);
		Liquidations.add(pnlHeader_Liquidation);
        
		JButton btnSeeInfo_1 = new JButton("See Info");
		btnSeeInfo_1.setForeground(Color.BLACK);
		btnSeeInfo_1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnSeeInfo_1.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnSeeInfo_1.setBackground(Color.WHITE);
		btnSeeInfo_1.setBounds(10, 658, 149, 40);
		Liquidations.add(btnSeeInfo_1);

		// Apply access controls for Liquidations panel using AccessControl helper
		AccessControl.setButtonPermission(btnPayment, acc, "process_payment");
		AccessControl.setButtonPermission(btnCancelLiquidation, acc, "cancel_liquidation");
		// btnSeeReceivers is a view action; interns and auditors should be able to open it so leave enabled by default
        
		textField_2 = new JTextField();
		textField_2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		textField_2.setColumns(10);
		textField_2.setBounds(10, 75, 508, 32);
		Liquidations.add(textField_2);
        
		JLabel lblName_1 = new JLabel("Name");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 53, 508, 12);
		Liquidations.add(lblName_1);
        
		JComboBox cbStatus = new JComboBox ();
		cbStatus.setModel(new DefaultComboBoxModel(liquidation.status));
		cbStatus.setBackground(Color.WHITE);
		cbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbStatus.setBounds(528, 75, 295, 32);
		Liquidations.add(cbStatus);
        
		JLabel lblName_1_1 = new JLabel("Status");
		lblName_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1.setBounds(528, 53, 295, 12);
		Liquidations.add(lblName_1_1);
        
		JComboBox cbSortby = new JComboBox();
		cbSortby.setModel(new DefaultComboBoxModel(repo.liquidationSortBy));
		cbSortby.setBackground(Color.WHITE);
		cbSortby.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbSortby.setBounds(1235, 75, 295, 32);
		Liquidations.add(cbSortby);
        
		JLabel lblName_1_1_1 = new JLabel("Sort by");
		lblName_1_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1_1.setBounds(1235, 53, 295, 12);
		Liquidations.add(lblName_1_1_1);
		
		
		textField_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String name = textField_2.getText().trim();
				
				DefaultTableModel model = (DefaultTableModel) tblLiquidations.getModel();
				model.setRowCount(0); // clears all rows
 
				// Loop through ArrayList and add each item
				for (liquidation a : repo.liquidations_list) {
					boolean matchesName = name.isEmpty() || a.asset_info.asset_name.toLowerCase().contains(name.toLowerCase());
					
					if (matchesName) {
						model.addRow(new Object[]{
							a.liquidation_id,
							"("+ a.asset_id + ") " + a.asset_info.asset_name,
							a.liquidation_price,
							a.liquidation_quantity,
							a.account_info.email,
							a.expiration_date, 
							a.liquidation_status
						});
					}
				}
			}
		});
		cbStatus.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ArrayList<liquidation> ab = repo.sort_liquidation_log(cbSortby.getSelectedItem().toString());
				DefaultTableModel model = (DefaultTableModel) tblLiquidations.getModel();
				model.setRowCount(0); // clears all rows
				// Loop through ArrayList and add each item
				for (liquidation a : ab) {
					model.addRow(new Object[]{
						a.liquidation_id,
						"("+ a.asset_id + ") " + a.asset_info.asset_name,
						a.liquidation_price,
						a.liquidation_quantity,
						a.account_info.email,
						a.expiration_date, 
						a.liquidation_status
					});
				}
			}
		});
		btnPayment.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblLiquidations.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select a liquidation to process payment.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} int id = (int) tblLiquidations.getValueAt(row, 0); // column 0 = ID
                
				liquidation n = new liquidation(id);
				if(n.liquidation_status.equals(liquidation.status[1]) || n.liquidation_status.equals(liquidation.status[2]) || n.liquidation_status.equals(liquidation.status[3])) {
					JOptionPane.showMessageDialog(frame, "Cannot process payment with processed liquidatons.", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
                
				// open payment form (type 5)
				forms anotherwindow = new forms(acc, 5, true, id);
				anotherwindow.frame.addWindowListener(new WindowAdapter() {
					public void windowClosed(WindowEvent ev) {
						repo.refreshRepositories();
						load_liquidation_list();
						load_inventory_list();
					}
				});
				anotherwindow.frame.setVisible(true);
			}
		});
		btnCancelLiquidation.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblLiquidations.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select a liquidation to cancel.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} 
				int id = (int) tblLiquidations.getValueAt(row, 0); // column 0 = ID
				liquidation n = new liquidation(id);
				if(n.liquidation_status.equals(liquidation.status[1]) || n.liquidation_status.equals(liquidation.status[2]) || n.liquidation_status.equals(liquidation.status[3])) {
					JOptionPane.showMessageDialog(frame, "Cannot cancel liquidation with processed liquidatons.", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
				int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to cancel this liquidation?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
				if (confirm == JOptionPane.YES_OPTION) {
                    
					if (n.cancel_liquidation()) {
						JOptionPane.showMessageDialog(frame, "Liquidation cancelled successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
						repo.refreshRepositories();
						load_liquidation_list();
					} else {
						JOptionPane.showMessageDialog(frame, "Failed to cancel liquidation. Make sure there are no payments processed for it.", "Error", JOptionPane.ERROR_MESSAGE);
					}
				}
			}
		});
		btnSeeInfo_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblLiquidations.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select a liquidation to see info.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				} int id = (int) tblLiquidations.getValueAt(row, 0); // column 0 = ID
				liquidation a = new liquidation(id);
				String info = "ID: " + a.liquidation_id + "\n" +
					"Asset: ("+ a.asset_id + ") " + a.asset_info.asset_name + "\n" +
					"Price: " + a.liquidation_price + "\n" +
					"Quantity: " + a.liquidation_quantity + "\n" +
					"Liquidation by: " + a.account_info.email + "\n" +
					"Expiration Date: " + a.expiration_date + "\n" +
					"Liquidation Date: " + a.liquidation_date + "\n" +
					"Updated Date: " + a.update_date + "\n" +	
					"Status: " + a.liquidation_status;
				seeInfo infoWindow = new seeInfo(info, a.asset_info.asset_picture);
				infoWindow.frame.setVisible(true);
			}
		});
		cbSortby.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ArrayList<liquidation> ab = repo.sort_liquidation_log(cbSortby.getSelectedItem().toString());
				DefaultTableModel model = (DefaultTableModel) tblLiquidations.getModel();
				model.setRowCount(0); // clears all rows
				// Loop through ArrayList and add each item
				for (liquidation a : ab) {
					model.addRow(new Object[]{
						a.liquidation_id,
						"("+ a.asset_id + ") " + a.asset_info.asset_name,
						a.liquidation_price,
						a.liquidation_quantity,
						a.account_info.email,
						a.expiration_date, 
						a.liquidation_status
					});
				}
			}
		});
	}
    
	private void ini_logs() {
		JLabel lblName_1_1_1 = new JLabel("View");
		lblName_1_1_1.setHorizontalAlignment(SwingConstants.RIGHT);
		lblName_1_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1_1.setBounds(1135, 12, 95, 22);
		Logs.add(lblName_1_1_1);
        
        
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setForeground(Color.BLACK);
		scrollPane.setFont(new Font("Segoe UI", Font.PLAIN, 22));
		scrollPane.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		scrollPane.setBackground(Color.WHITE);
		scrollPane.setBounds(10, 115, 1520, 499);
		Logs.add(scrollPane);
        
		tblLogs = new JTable(){
			@Override
			public boolean isCellEditable(int row, int column) {
				return false; // ✅ makes all cells non-editable
			}
		};
		tblLogs.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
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
		scrollPane.setViewportView(tblLogs);
        
		scrollPane.setViewportView(tblLogs);
		tblLogs.setForeground(Color.BLACK);
		tblLogs.setGridColor(new Color(50, 0, 0));
		tblLogs.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		tblLogs.setBackground(new Color(230, 173, 173));
        
		String logs[] = {"Acquisition", "Transfer", "Distribution", "Payment", "Disposal"};
        
		cbLogsField = new JComboBox();
		cbLogsField.setModel(new DefaultComboBoxModel(logs));
		cbLogsField.setBackground(Color.WHITE);
		cbLogsField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbLogsField.setBounds(1235, 12, 295, 26);
		Logs.add(cbLogsField);
 
        
		tfName = new JTextField();
		tfName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfName.setColumns(10);
		tfName.setBounds(10, 73, 508, 32);
		Logs.add(tfName);
        
		JLabel lblName_1 = new JLabel("Name");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 51, 508, 12);
		Logs.add(lblName_1);
        
		JLabel pnlHeader_Liquidation = new JLabel("   Logs");
		pnlHeader_Liquidation.setOpaque(true);
		pnlHeader_Liquidation.setFont(new Font("Segoe UI", Font.BOLD, 24));
		pnlHeader_Liquidation.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		pnlHeader_Liquidation.setBackground(new Color(220, 220, 220));
		pnlHeader_Liquidation.setBounds(0, 0, 1540, 49);
		Logs.add(pnlHeader_Liquidation);
        
		cbLogsSortField = new JComboBox();
		// Default to acquisition sort options; will be updated when log selection changes
		cbLogsSortField.setModel(new DefaultComboBoxModel(repo.getSortOptions("Acquisition")));
		cbLogsSortField.setBackground(Color.WHITE);
		cbLogsSortField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbLogsSortField.setBounds(1235, 73, 295, 32);
		Logs.add(cbLogsSortField);
        
		JLabel lblName_1_1_1_1 = new JLabel("Sort by");
		lblName_1_1_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1_1_1.setBounds(1235, 52, 295, 12);
		Logs.add(lblName_1_1_1_1);
        
		JButton btnExportLog = new JButton("Export Log");
		btnExportLog.setForeground(Color.BLACK);
		btnExportLog.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnExportLog.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnExportLog.setBackground(Color.WHITE);
		btnExportLog.setBounds(1401, 668, 129, 32);
		Logs.add(btnExportLog);
        
		JButton btnSeeInfo = new JButton("See Info");

		btnSeeInfo.setForeground(Color.BLACK);
		btnSeeInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnSeeInfo.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnSeeInfo.setBackground(Color.WHITE);
		btnSeeInfo.setBounds(10, 668, 129, 32);
		Logs.add(btnSeeInfo);

		// Apply access controls for Logs panel (exports/reporting)
		AccessControl.setButtonPermission(btnExportLog, acc, "export");
		AccessControl.setButtonPermission(btnSeeInfo, acc, "export");
        
		tblLogs.setModel(new DefaultTableModel(
				new Object[][] {
					{null, null, null, null, null, null},
				},
				new String[] {
					"ID", 
					"Accountable Person", 
					"(asset_id) Asset Name", 
					"Building", 
					"Acquisition Date"
				}
			));
		// initialize with latest data
		repo.refreshRepositories();
		tblLogs.setModel(load_acquisition(tblLogs));
        
		// action: when user changes the log selection, refresh repository and update table/layout
		cbLogsField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				refreshLogsView();
			}
		});
		
		cbLogsSortField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				tblLogs.removeAll();
				String selected = (String) cbLogsField.getSelectedItem();
				String choice = (String) cbLogsSortField.getSelectedItem();

				if (selected.equals("Acquisition")) {
					repo.acquisitions_list = repo.sort_acquisition_log(choice);
					tblLogs.setModel(load_acquisition(tblLogs));
				} else if (selected.equals("Transfer")) {
					repo.transfers_list = repo.sort_transfer_log(choice);
					tblLogs.setModel(load_transfer(tblLogs));
				} else if (selected.equals("Distribution")) {
					repo.distributions_list = repo.sort_distribution_log(choice);
					tblLogs.setModel(load_distribution(tblLogs));
				} else if (selected.equals("Payment")) {
					repo.payment_list = repo.sort_payment_log(0, choice);
					tblLogs.setModel(load_payments(tblLogs));
				} else if (selected.equals("Disposal")) {
					repo.disposals_list = repo.sort_disposal_log(choice);
					tblLogs.setModel(load_disposals(tblLogs));
				} else {
					// fallback
					repo.acquisitions_list = repo.sort_acquisition_log(choice);
					tblLogs.setModel(load_acquisition(tblLogs));
				}
			}
		});
		tfName.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				tblLogs.removeAll();
				String selected = (String) cbLogsField.getSelectedItem();
				String name = tfName.getText().trim();

				if (selected.equals("Acquisition")) {
					tblLogs.setModel(search_acquisition(tblLogs, name));
				} else if (selected.equals("Transfer")) {
					tblLogs.setModel(search_transfer(tblLogs, name));
				} else if (selected.equals("Distribution")) {
					tblLogs.setModel(search_distribution(tblLogs, name));
				} else if (selected.equals("Payment")) {
					tblLogs.setModel(search_payment(tblLogs, name));
				} else if (selected.equals("Disposal")) {
					tblLogs.setModel(search_disposal(tblLogs, name));
				} else {
					// fallback
					tblLogs.setModel(search_acquisition(tblLogs, name));
				}
			}
		});


		btnSeeInfo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = tblLogs.getSelectedRow();
				if (row == -1) { // -1 means nothing selected
					JOptionPane.showMessageDialog(frame, "Please select a log entry to see info.", "No Selection", JOptionPane.WARNING_MESSAGE);
					return;
				}
				int id = -1;
				try {
					Object val = tblLogs.getValueAt(row, 0);
					if (val instanceof Integer) id = (Integer) val;
					else id = Integer.parseInt(val.toString());
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(frame, "Unable to determine selected log ID.", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}

				String selected = cbLogsField.getSelectedItem().toString();
				try {
					switch (selected) {
					case "Acquisition": {
						acquisition a = new acquisition(id);
						String info = "ID: " + a.acquisition_id + "\n"
							+ "Accountable Person: " + (a.acc != null ? a.acc.email : "") + "\n"
							+ "Asset: (" + a.asset_id + ") " + (a.asset != null ? a.asset.asset_name : "") + "\n"
							+ "Building: " + (a.building != null ? a.building.buiding_name : "") + "\n"
							+ "Acquisition Date: " + a.acquision_date;
						String imgPath = null;
						try { if (a.asset != null && a.asset.asset_picture != null) imgPath = a.asset.asset_picture; } catch (Exception ex) {}
						seeInfo infoWindow = new seeInfo(info, imgPath);
						infoWindow.frame.setVisible(true);
						break;
					}
					case "Transfer": {
						transfer t = new transfer(id);
						String info = "ID: " + t.transfer_id + "\n"
							+ "Accountable Person: " + (t.acc != null ? t.acc.email : "") + "\n"
							+ "Asset: (" + t.asset_id + ") " + (t.asset != null ? t.asset.asset_name : "") + "\n"
							+ "From: " + (t.building_from != null ? t.building_from.buiding_name : "") + "\n"
							+ "To: " + (t.building_to != null ? t.building_to.buiding_name : "") + "\n"
							+ "Transfer Date: " + t.transfer_date;
						String imgPath = null; try { if (t.asset != null && t.asset.asset_picture != null) imgPath = t.asset.asset_picture; } catch (Exception ex) {}
						seeInfo wind = new seeInfo(info, imgPath); wind.frame.setVisible(true);
						break;
					}
					case "Distribution": {
						distribution d = new distribution(id);
						String info = "ID: " + d.distribution_id + "\n"
							+ "Accountable Person: " + (d.acc != null ? d.acc.email : "") + "\n"
							+ "Asset: (" + d.asset_id + ") " + (d.asset != null ? d.asset.asset_name : "") + "\n"
							+ "Receiver: " + (d.receiver != null ? d.receiver.email : "") + "\n"
							+ "Quantity: " + d.distribution_quantity + "\n"
							+ "Date: " + d.distribution_date;
						String imgPath = null; try { if (d.asset != null && d.asset.asset_picture != null) imgPath = d.asset.asset_picture; } catch (Exception ex) {}
						seeInfo wind = new seeInfo(info, imgPath); wind.frame.setVisible(true);
						break;
					}
					case "Payment": {
						payment p = new payment(id);
						String info = "ID: " + p.payment_id + "\n"
							+ "Accountable Person: " + (p.acc != null ? p.acc.email : "") + "\n"
							+ "Liquidated Asset: (" + p.liquidation_id + ") " + (p.lq_info != null && p.lq_info.asset_info != null ? p.lq_info.asset_info.asset_name : "") + "\n"
							+ "Receiver: " + (p.receiver != null ? p.receiver.email : "") + "\n"
							+ "Quantity: " + p.payment_quantity + "\n"
							+ "Payment Date: " + p.payment_date;
						String imgPath = null; try { if (p.lq_info != null && p.lq_info.asset_info != null && p.lq_info.asset_info.asset_picture != null) imgPath = p.lq_info.asset_info.asset_picture; } catch (Exception ex) {}
						seeInfo wind = new seeInfo(info, imgPath); wind.frame.setVisible(true);
						break;
					}
					case "Disposal": {
						disposal d = new disposal(id);
						String info = "ID: " + d.disposal_id + "\n"
							+ "Accountable Person: " + (d.account_info != null ? d.account_info.email : "") + "\n"
							+ "Asset: (" + d.asset_id + ") " + (d.asset_info != null ? d.asset_info.asset_name : "") + "\n"
							+ "Quantity: " + d.disposal_quantity + "\n"
							+ "Reason: " + d.disposal_reason + "\n"
							+ "Date: " + d.disposal_date;
						String imgPath = null; try { if (d.asset_info != null && d.asset_info.asset_picture != null) imgPath = d.asset_info.asset_picture; } catch (Exception ex) {}
						seeInfo wind = new seeInfo(info, imgPath); wind.frame.setVisible(true);
						break;
					}
					default:
						JOptionPane.showMessageDialog(frame, "Unknown log type.", "Error", JOptionPane.ERROR_MESSAGE);
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(frame, "Failed to load log details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		btnExportLog.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// Export the currently displayed tblLogs data to CSV with detailed information
				javax.swing.table.TableModel model = tblLogs.getModel();
				String selectedLogType = cbLogsField.getSelectedItem().toString();
				JFileChooser fc = new JFileChooser();
				fc.setDialogTitle("Save log as CSV");
				if (fc.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) return;
				File file = fc.getSelectedFile();
				if (!file.getName().toLowerCase().endsWith(".csv")) {
					file = new File(file.getParentFile(), file.getName() + ".csv");
				}
				try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
					// Write headers based on log type
					if (selectedLogType.equals("Acquisition")) {
						bw.write("ID,Accountable Person Email,Accountable Person Name,Account ID,Asset ID,Asset Name,Asset Quantity,Asset Status,Building Name,Acquisition Date");
					} else if (selectedLogType.equals("Transfer")) {
						bw.write("ID,Accountable Person Email,Accountable Person Name,Account ID,Asset ID,Asset Name,Building From,Building To,Transfer Date,Asset Quantity");
					} else if (selectedLogType.equals("Distribution")) {
						bw.write("ID,Accountable Person Email,Accountable Person Name,Account ID,Asset ID,Asset Name,Receiver Email,Receiver Name,Quantity,Distribution Date");
					} else if (selectedLogType.equals("Payment")) {
						bw.write("ID,Accountable Person Email,Accountable Person Name,Account ID,Liquidation ID,Asset ID,Asset Name,Receiver Email,Receiver Name,Quantity,Payment Date");
					} else if (selectedLogType.equals("Disposal")) {
						bw.write("ID,Accountable Person Email,Accountable Person Name,Account ID,Asset ID,Asset Name,Quantity,Reason,Disposal Date");
					}
					bw.write(System.lineSeparator());
					
					// Export detailed rows based on log type
					int rows = model.getRowCount();
					for (int r = 0; r < rows; r++) {
						try {
							int id = -1;
							Object val = model.getValueAt(r, 0);
							if (val instanceof Integer) id = (Integer) val;
							else id = Integer.parseInt(val.toString());
							
							if (selectedLogType.equals("Acquisition")) {
								acquisition a = new acquisition(id);
								bw.write(escapeCSV(a.acquisition_id) + "," +
									escapeCSV(a.acc != null ? a.acc.email : "") + "," +
									escapeCSV((a.acc != null ? a.acc.fname + " " + a.acc.lname : "")) + "," +
									escapeCSV(a.acc != null ? a.acc.id : "") + "," +
									escapeCSV(a.asset_id) + "," +
									escapeCSV(a.asset != null ? a.asset.asset_name : "") + "," +
									escapeCSV(a.asset != null ? a.asset.asset_quantity : "") + "," +
									escapeCSV(a.asset != null ? a.asset.asset_status : "") + "," +
									escapeCSV(a.building != null ? a.building.buiding_name : "") + "," +
									escapeCSV(a.acquision_date));
							} else if (selectedLogType.equals("Transfer")) {
								transfer t = new transfer(id);
								bw.write(escapeCSV(t.transfer_id) + "," +
									escapeCSV(t.acc != null ? t.acc.email : "") + "," +
									escapeCSV((t.acc != null ? t.acc.fname + " " + t.acc.lname : "")) + "," +
									escapeCSV(t.acc != null ? t.acc.id : "") + "," +
									escapeCSV(t.asset_id) + "," +
									escapeCSV(t.asset != null ? t.asset.asset_name : "") + "," +
									escapeCSV(t.building_from != null ? t.building_from.buiding_name : "") + "," +
									escapeCSV(t.building_to != null ? t.building_to.buiding_name : "") + "," +
									escapeCSV(t.transfer_date) + "," +
									escapeCSV(t.asset != null ? t.asset.asset_quantity : ""));
							} else if (selectedLogType.equals("Distribution")) {
								distribution d = new distribution(id);
								bw.write(escapeCSV(d.distribution_id) + "," +
									escapeCSV(d.acc != null ? d.acc.email : "") + "," +
									escapeCSV((d.acc != null ? d.acc.fname + " " + d.acc.lname : "")) + "," +
									escapeCSV(d.acc != null ? d.acc.id : "") + "," +
									escapeCSV(d.asset_id) + "," +
									escapeCSV(d.asset != null ? d.asset.asset_name : "") + "," +
									escapeCSV(d.receiver != null ? d.receiver.email : "") + "," +
									escapeCSV((d.receiver != null ? d.receiver.fname + " " + d.receiver.lname : "")) + "," +
									escapeCSV(d.distribution_quantity) + "," +
									escapeCSV(d.distribution_date));
							} else if (selectedLogType.equals("Payment")) {
								payment p = new payment(id);
								bw.write(escapeCSV(p.payment_id) + "," +
									escapeCSV(p.acc != null ? p.acc.email : "") + "," +
									escapeCSV((p.acc != null ? p.acc.fname + " " + p.acc.lname : "")) + "," +
									escapeCSV(p.acc != null ? p.acc.id : "") + "," +
									escapeCSV(p.liquidation_id) + "," +
									escapeCSV((p.lq_info != null && p.lq_info.asset_info != null) ? p.lq_info.asset_info.asset_id : "") + "," +
									escapeCSV((p.lq_info != null && p.lq_info.asset_info != null) ? p.lq_info.asset_info.asset_name : "") + "," +
									escapeCSV(p.receiver != null ? p.receiver.email : "") + "," +
									escapeCSV((p.receiver != null ? p.receiver.fname + " " + p.receiver.lname : "")) + "," +
									escapeCSV(p.payment_quantity) + "," +
									escapeCSV(p.payment_date));
							} else if (selectedLogType.equals("Disposal")) {
								disposal d = new disposal(id);
								bw.write(escapeCSV(d.disposal_id) + "," +
									escapeCSV(d.account_info != null ? d.account_info.email : "") + "," +
									escapeCSV((d.account_info != null ? d.account_info.fname + " " + d.account_info.lname : "")) + "," +
									escapeCSV(d.account_info != null ? d.account_info.id : "") + "," +
									escapeCSV(d.asset_id) + "," +
									escapeCSV(d.asset_info != null ? d.asset_info.asset_name : "") + "," +
									escapeCSV(d.disposal_quantity) + "," +
									escapeCSV(d.disposal_reason) + "," +
									escapeCSV(d.disposal_date));
							}
							bw.write(System.lineSeparator());
						} catch (Exception ex) {
							// Skip row if unable to load details
							System.err.println("Error loading details for row " + r + ": " + ex.getMessage());
						}
					}
					bw.flush();
					JOptionPane.showMessageDialog(frame, "Log exported to " + file.getAbsolutePath(), "Export Complete", JOptionPane.INFORMATION_MESSAGE);
				} catch (IOException ex) {
					JOptionPane.showMessageDialog(frame, "Failed to export log: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
        
	}
    
	private void ini_mainDashboard() {
		// dashbord header
		JLabel pnlHeader_Liquidation = new JLabel("          Dashboard");
		pnlHeader_Liquidation.setOpaque(true);
		pnlHeader_Liquidation.setFont(new Font("Segoe UI", Font.BOLD, 33));
		pnlHeader_Liquidation.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		pnlHeader_Liquidation.setBackground(new Color(220, 220, 220));
		pnlHeader_Liquidation.setBounds(0, 0, 1540, 96);
		MainDashbord.add(pnlHeader_Liquidation);
                
		JPanel panel_1 = new JPanel();
		panel_1.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		panel_1.setBounds(245, 283, 225, 161);
		MainDashbord.add(panel_1);
		panel_1.setLayout(null);
		
		JLabel lblNewLabel_1 = new JLabel("Asset Count");
		lblNewLabel_1.setBounds(10, 10, 205, 20);
		lblNewLabel_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1.setFont(new Font("Segoe UI", Font.BOLD, 14));
		panel_1.add(lblNewLabel_1);
		
		JLabel lbAssetCount = new JLabel(stats.asset_count + "");
		lbAssetCount.setHorizontalAlignment(SwingConstants.CENTER);
		lbAssetCount.setFont(new Font("Segoe UI", Font.BOLD, 53));
		lbAssetCount.setBounds(10, 40, 205, 111);
		panel_1.add(lbAssetCount);
                
		JPanel panel_1_1 = new JPanel();
		panel_1_1.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		panel_1_1.setBounds(0, 95, 235, 642);
		MainDashbord.add(panel_1_1);
		panel_1_1.setLayout(new CardLayout(0, 0));
                
		JLabel Imagedashbord = new JLabel("   ");
		Imagedashbord.setIcon(new ImageIcon(dashboard.class.getResource("/main/loginbg.jpg")));
                
		URL imgUrl = login.class.getResource("/main/loginbg.jpg");
		if (imgUrl != null) {
			ImageIcon loginbg2 = new ImageIcon(imgUrl);
			Image scaledImage5 = loginbg2.getImage().getScaledInstance(1000, 1000, Image.SCALE_SMOOTH);
			Imagedashbord.setIcon(new ImageIcon(scaledImage5));
		} else {
			System.err.println("Image not found: /main/loginbg.jpg");
		}

                
		panel_1_1.add(Imagedashbord, "name_13696802789800");
                
		JPanel panel_1_1_1 = new JPanel();
		panel_1_1_1.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		panel_1_1_1.setBounds(245, 454, 344, 234);
		MainDashbord.add(panel_1_1_1);
		panel_1_1_1.setLayout(null);
		
		JLabel lblNewLabel_1_3 = new JLabel("Log Counts");
		lblNewLabel_1_3.setBounds(10, 10, 324, 30);
		lblNewLabel_1_3.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1_3.setFont(new Font("Segoe UI", Font.BOLD, 22));
		panel_1_1_1.add(lblNewLabel_1_3);
		
		String logCounts = "<html>Acquisition: " + stats.acquisition_count + "<br>" +
			"Transfer: " + stats.transfer_count + "<br>" +
			"Distribution: " + stats.distribution_count  + "<br>" +
			"Payment: " + stats.payment_count + "<br>" +
			"Disposal: " + stats.disposal_count+ "</html>";
		
		JLabel lblNewLabel_1_4 = new JLabel(logCounts);
		lblNewLabel_1_4.setBounds(10, 50, 324, 174);
		lblNewLabel_1_4.setHorizontalAlignment(SwingConstants.LEFT);
		lblNewLabel_1_4.setFont(new Font("Segoe UI", Font.PLAIN, 21));
		panel_1_1_1.add(lblNewLabel_1_4);
		
		JPanel panel_1_3 = new JPanel();
		panel_1_3.setLayout(null);
		panel_1_3.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		panel_1_3.setBounds(480, 283, 225, 161);
		MainDashbord.add(panel_1_3);
		
		JLabel lblNewLabel_1_1 = new JLabel("Building Count");
		lblNewLabel_1_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1_1.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lblNewLabel_1_1.setBounds(10, 10, 205, 20);
		panel_1_3.add(lblNewLabel_1_1);
		
		JLabel lbBuildingCount = new JLabel(stats.building_count + "");
		lbBuildingCount.setHorizontalAlignment(SwingConstants.CENTER);
		lbBuildingCount.setFont(new Font("Segoe UI", Font.BOLD, 53));
		lbBuildingCount.setBounds(10, 40, 205, 111);
		panel_1_3.add(lbBuildingCount);
		
		JPanel panel_1_4 = new JPanel();
		panel_1_4.setLayout(null);
		panel_1_4.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		panel_1_4.setBounds(715, 283, 225, 161);
		MainDashbord.add(panel_1_4);
		
		JLabel lblNewLabel_1_2 = new JLabel("Liquidation Count");
		lblNewLabel_1_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1_2.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lblNewLabel_1_2.setBounds(10, 10, 205, 20);
		panel_1_4.add(lblNewLabel_1_2);
		
		JLabel lbLiquidationCount = new JLabel(stats.liquidation_count + "");
		lbLiquidationCount.setHorizontalAlignment(SwingConstants.CENTER);
		lbLiquidationCount.setFont(new Font("Segoe UI", Font.BOLD, 53));
		lbLiquidationCount.setBounds(10, 40, 205, 111);
		panel_1_4.add(lbLiquidationCount);
		
		JPanel panel_1_1_1_1 = new JPanel();
		panel_1_1_1_1.setLayout(null);
		panel_1_1_1_1.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		panel_1_1_1_1.setBounds(595, 454, 344, 234);
		MainDashbord.add(panel_1_1_1_1);
		
		JLabel lblNewLabel_1_3_1 = new JLabel("Revenue");
		lblNewLabel_1_3_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1_3_1.setFont(new Font("Segoe UI", Font.BOLD, 22));
		lblNewLabel_1_3_1.setBounds(10, 10, 324, 30);
		panel_1_1_1_1.add(lblNewLabel_1_3_1);
		
		String revenueInfo = "<html>Total Revenue: " + String.format("%.2f", stats.revenue) + "<br>" +
			"Asset Value: " + String.format("%.2f", stats.asset_value) + "<br>" +
			"Liquidation Value: " + String.format("%.2f", stats.liquidation_value) + "</html>";
		JLabel lblNewLabel_1_4_1 = new JLabel(revenueInfo);
		lblNewLabel_1_4_1.setHorizontalAlignment(SwingConstants.LEFT);
		lblNewLabel_1_4_1.setFont(new Font("Segoe UI", Font.PLAIN, 21));
		lblNewLabel_1_4_1.setBounds(10, 50, 324, 174);
		panel_1_1_1_1.add(lblNewLabel_1_4_1);
		
		JButton btnSeeInventoriesassets = new JButton("See Inventories (Assets)");
		btnSeeInventoriesassets.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				repo.refreshRepositories();
				load_inventory_list();
				switch_panel(Inventories);
			}
		});
		btnSeeInventoriesassets.setFont(new Font("Segoe UI", Font.BOLD, 19));
		btnSeeInventoriesassets.setBorder(new LineBorder(Color.PINK, 2));
		btnSeeInventoriesassets.setBackground(Color.WHITE);
		btnSeeInventoriesassets.setBounds(951, 168, 581, 72);
		MainDashbord.add(btnSeeInventoriesassets);
		
		JButton btnSeeLiquidations = new JButton("Liquidations List");
		btnSeeLiquidations.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				repo.refreshRepositories();
				load_liquidation_list();
				switch_panel(Liquidations);
			}
		});
		btnSeeLiquidations.setFont(new Font("Segoe UI", Font.BOLD, 19));
		btnSeeLiquidations.setBorder(new LineBorder(Color.PINK, 2));
		btnSeeLiquidations.setBackground(Color.WHITE);
		btnSeeLiquidations.setBounds(951, 244, 581, 72);
		MainDashbord.add(btnSeeLiquidations);
		
		JButton btnSeeLogs = new JButton("Recorded Logs");
		btnSeeLogs.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				repo.refreshRepositories();
				refreshLogsView();
				switch_panel(Logs);
			}
		});
		btnSeeLogs.setFont(new Font("Segoe UI", Font.BOLD, 19));
		btnSeeLogs.setBorder(new LineBorder(Color.PINK, 2));
		btnSeeLogs.setBackground(Color.WHITE);
		btnSeeLogs.setBounds(951, 321, 581, 72);
		MainDashbord.add(btnSeeLogs);
		
		JButton btnReceiversList = new JButton("Receivers List");
		btnReceiversList.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				receivers receivers_window = new receivers(acc);
				receivers_window.frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
				// refresh dashboard data when receivers window is closed
				receivers_window.frame.addWindowListener(new WindowAdapter() {
					public void windowClosed(WindowEvent ev) {
						repo.refreshRepositories();
						// refresh tables that might be impacted by receiver changes
						load_liquidation_list();
						load_inventory_list();
					}
				});
				receivers_window.frame.setVisible(true);
			}
		});
		btnReceiversList.setForeground(Color.BLACK);
		btnReceiversList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnReceiversList.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnReceiversList.setBackground(Color.WHITE);
		btnReceiversList.setBounds(950, 435, 581, 44);
		MainDashbord.add(btnReceiversList);
		
		JButton btnAccountList = new JButton("Account List");
		btnAccountList.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Admin admin = new Admin(acc);
				admin.frame.addWindowListener(new WindowAdapter() {
					public void windowClosed(WindowEvent ev) {
						repo.refreshRepositories();
						// refresh tables that might be impacted by receiver changes
						load_liquidation_list();
						load_inventory_list();
					}
				});
				admin.frame.setVisible(true);
				
			}
		});
		btnAccountList.setForeground(Color.BLACK);
		btnAccountList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAccountList.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAccountList.setBackground(Color.WHITE);
		btnAccountList.setBounds(950, 489, 581, 44);
		MainDashbord.add(btnAccountList);
		
		// only administrators should have this button enabled
		AccessControl.setButtonPermission(btnAccountList, acc, "see_accounts");
		
		JPanel panel_1_2 = new JPanel();
		panel_1_2.setLayout(null);
		panel_1_2.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		panel_1_2.setBounds(245, 106, 695, 161);
		MainDashbord.add(panel_1_2);
		
		JLabel lblNewLabel_1_5 = new JLabel("   Welcome to UniLookup!");
		lblNewLabel_1_5.setHorizontalAlignment(SwingConstants.LEFT);
		lblNewLabel_1_5.setFont(new Font("Segoe UI", Font.BOLD, 19));
		lblNewLabel_1_5.setBounds(10, 10, 675, 34);
		panel_1_2.add(lblNewLabel_1_5);
		
		lbName = new JLabel("    " + acc.fname + " " + acc.lname);
		lbName.setHorizontalAlignment(SwingConstants.LEFT);
		lbName.setFont(new Font("Segoe UI", Font.BOLD, 38));
		lbName.setBounds(10, 54, 675, 97);
		panel_1_2.add(lbName);
		
		JLabel lblNewLabel_1_2_1 = new JLabel("MENU");
		lblNewLabel_1_2_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1_2_1.setFont(new Font("Segoe UI", Font.BOLD, 25));
		lblNewLabel_1_2_1.setBounds(949, 106, 583, 52);
		MainDashbord.add(lblNewLabel_1_2_1);
		
		JPanel panel_1_4_1 = new JPanel();
		panel_1_4_1.setLayout(null);
		panel_1_4_1.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		panel_1_4_1.setBounds(949, 545, 581, 143);
		MainDashbord.add(panel_1_4_1);
		
		String versionInfo = "<html>Version 1.0 <br>For the compliance of Information Management <br>by Matthew Kristoff Gonzales</html>";
		
		JLabel lblNewLabel_1_2_2 = new JLabel(versionInfo);
		lblNewLabel_1_2_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1_2_2.setFont(new Font("Segoe UI", Font.BOLD, 21));
		lblNewLabel_1_2_2.setBounds(10, 10, 561, 123);
		panel_1_4_1.add(lblNewLabel_1_2_2);
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setUndecorated(true);
		frame.setResizable(false);
		frame.setIconImage(Toolkit.getDefaultToolkit().getImage(dashboard.class.getResource("/main/icon.png")));
		frame.setExtendedState(Frame.MAXIMIZED_BOTH);
		frame.getContentPane().setMaximumSize(new Dimension(2147483647, 999999999));
		frame.getContentPane().setLayout(null);
        
		JPanel panel = new JPanel();
		panel.setBackground(new Color(128, 64, 64));
		panel.setBorder(new MatteBorder(3, 0, 2, 0, (Color) new Color(0, 0, 0)));
		panel.setBounds(0, 0, 1540, 137);
		frame.getContentPane().add(panel);
		panel.setLayout(null);
        
		ImageIcon loginbg =  new ImageIcon(login.class.getResource("/main/UNILOOKUP.png"));
		frame.setBounds(100, 100, 1604, 879);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		JLabel lblNewLabel = new JLabel("  ");
		lblNewLabel.setBorder(new MatteBorder(2, 0, 2, 0, (Color) new Color(0, 0, 0)));
		lblNewLabel.setBounds(0, 0, 1540, 79);
		panel.add(lblNewLabel);
		lblNewLabel.setHorizontalTextPosition(SwingConstants.LEFT);
		lblNewLabel.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
		Image scaledImage = loginbg.getImage().getScaledInstance(
				lblNewLabel.getWidth(),   // target width
				lblNewLabel.getHeight(),  // target height
				Image.SCALE_SMOOTH        // smooth scaling
		);
        
		lblNewLabel.setIcon(new ImageIcon(scaledImage));
        
		JButton btnDashboard = new JButton("Dashboard");
		btnDashboard.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				repo.refreshRepositories();
				stats.refresh();
				// keep dashboard panel current then show
				switch_panel(MainDashbord);
			}
		});
		btnDashboard.setBorder(new LineBorder(Color.PINK, 2));
		btnDashboard.setBackground(Color.WHITE);
		btnDashboard.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		btnDashboard.setBounds(10, 85, 120, 34);
		panel.add(btnDashboard);
        
		JButton btnInventory = new JButton("Inventories");
		btnInventory.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				repo.refreshRepositories();
				load_inventory_list();
				switch_panel(Inventories);
			}
		});
		btnInventory.setBorder(new LineBorder(Color.PINK, 2));
		btnInventory.setBackground(Color.WHITE);
		btnInventory.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		btnInventory.setBounds(143, 85, 120, 34);
		panel.add(btnInventory);
        
		JButton btnLiquidations = new JButton("Liquidations");
		btnLiquidations.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				repo.refreshRepositories();
				load_liquidation_list();
				switch_panel(Liquidations);
			}
		});
		btnLiquidations.setBorder(new LineBorder(Color.PINK, 2));
		btnLiquidations.setBackground(Color.WHITE);
		btnLiquidations.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		btnLiquidations.setBounds(273, 85, 150, 34);
		panel.add(btnLiquidations);
        
		JButton btnBuildings = new JButton("Buildings");
		btnBuildings.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				repo.refreshRepositories();
				load_building_list();
				switch_panel(Buildings);
			}
		});
		btnBuildings.setBorder(new LineBorder(Color.PINK, 2));
		btnBuildings.setBackground(Color.WHITE);
		btnBuildings.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		btnBuildings.setBounds(433, 85, 120, 34);
		panel.add(btnBuildings);
        
		JButton btnSettings = new JButton("Settings");
		btnSettings.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				settings anotherwindow = new settings(acc);
				anotherwindow.frame.setVisible(true);
			}
		});
		btnSettings.setBackground(Color.WHITE);
		btnSettings.setBorder(new LineBorder(Color.PINK, 2));
		btnSettings.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		btnSettings.setBounds(1288, 85, 120, 34);
		panel.add(btnSettings);
        
		JButton btnLogs = new JButton("Logs");
		btnLogs.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// refresh underlying repository and update logs view before showing
				repo.refreshRepositories();
				// ensure cbLogsField exists and then refresh view
				if (cbLogsField != null) cbLogsField.setSelectedIndex(cbLogsField.getSelectedIndex());
				refreshLogsView();
				switch_panel(Logs);
			}
		});
		btnLogs.setBorder(new LineBorder(Color.PINK, 2));
		btnLogs.setBackground(Color.WHITE);
		btnLogs.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		btnLogs.setBounds(563, 85, 120, 34);
		panel.add(btnLogs);
        
		JButton btnExit = new JButton("Exit");
		btnExit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				frame.dispose();
			}
		});
		btnExit.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		btnExit.setBorder(new LineBorder(Color.PINK, 2));
		btnExit.setBackground(Color.WHITE);
		btnExit.setBounds(1418, 85, 112, 34);
		panel.add(btnExit);
        
		layeredPane = new JLayeredPane();
		layeredPane.setBorder(new MatteBorder(4, 0, 0, 0, (Color) Color.BLACK));
		layeredPane.setBounds(0, 128, 1540, 741);
		layeredPane.setLayout(new CardLayout(0, 0));
		frame.getContentPane().add(layeredPane);
        
		Inventories = new JPanel();
		Inventories.setBackground(new Color(255, 204, 204));
		Inventories.setLayout(null);
        
		Buildings = new JPanel();
		Buildings.setLayout(null);
		Buildings.setBackground(new Color(255, 204, 204));
        
		Liquidations = new JPanel();
		Liquidations.setBackground(new Color(255, 204, 204));
		Liquidations.setLayout(null);
        
		Logs = new JPanel();
		Logs.setLayout(null);
		Logs.setBackground(new Color(255, 204, 204));
        
		MainDashbord = new JPanel();
		MainDashbord.setLayout(null);
		MainDashbord.setBackground(new Color(255, 204, 204));
        
		// Ordering of the panels
		layeredPane.add(Buildings, "name_7021948827200");
		layeredPane.add(Inventories, "name_7021902751200");
		layeredPane.add(Logs, "name_7021917360400");
		layeredPane.add(Liquidations, "name_7021954434400");
		switch_panel(MainDashbord);
        
    
	}
}