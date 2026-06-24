package main;

import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Font;

import database.account;
//stores all files
import database.repositories;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.Toolkit;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.border.LineBorder;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.border.BevelBorder;
import javax.swing.ScrollPaneConstants;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;



public class search{

	public JFrame frame;
	private JTextField tfSearch;
	private JTable table;
	private String[] columns = {"ID", "Name", "Status", "Location"}; // sample columns, adjust as needed
	private repositories repo;
	private JComboBox cbStatus;
	private JButton btnSearch;
	private JButton btnEnter;
	private JLabel lblStatusLabel;
	private int searchType = 0;
	private main.forms parentForm = null;
	private int returnColumn = 0; // 0-based column index returned to parent
	
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					search window = new search(1, new forms(new account(1), 1, false, 0), 5);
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
	public search(forms form, int type) {
		
	}

	/**
	 * Create the application and optionally return selection to a parent form.
	 * @param type 1=account,2=asset,3=building,4=receiver,5=liquidation
	 * @param parent optional forms instance to receive the selected value
	 * @param returnColumn column index (0-based) from the table to return to parent
	 */
	public search(int type, main.forms parent, int returnColumn) {
		this.repo = new repositories();
		repo.refreshRepositories();
		this.parentForm = parent;
		this.returnColumn = returnColumn;
		this.searchType = type;

		// choose columns based on type before building UI
		switch (type) {
			case 1: // account
				columns = new String[] {"ID", "First Name", "Last Name", "Email"};
				break;
			case 2: // asset
				columns = new String[] {"ID", "Name", "Quantity", "Status", "Building"};
				break;
			case 3: // building
				columns = new String[] {"ID", "Building Name", "Type", "Asset Count"};
				break;
			case 4: // receiver
				columns = new String[] {"ID", "First Name", "Second Name", "Email"};
				break;
			case 5: // liquidation
				columns = new String[] {"ID", "Asset Name", "Quantity", "Price", "Status"};
				break;
			default:
				columns = new String[] {"ID", "Name", "Status", "Location"};
				break;
		}

		initialize();

		// populate status combobox or hide it depending on type
		if (type == 1 || type == 4) {
			// hide status controls for account and receiver
			if (cbStatus != null) cbStatus.setVisible(false);
			if (lblStatusLabel != null) lblStatusLabel.setVisible(false);
		} else if (type == 2) {
			// populate asset statuses
			try {
				cbStatus.setModel(new javax.swing.DefaultComboBoxModel(repo.getAssetStatuses()));
			} catch (Exception ex) {
				// ignore
			}
		} else if (type == 3) {
			try {
				cbStatus.setModel(new javax.swing.DefaultComboBoxModel(repo.getBuildingTypes()));
			} catch (Exception ex) {
				// ignore
			}
		} else if (type == 5) {
			// populate liquidation statuses
			try {
				cbStatus.setModel(new javax.swing.DefaultComboBoxModel(repo.getLiquidationStatuses()));
			} catch (Exception ex) {
				// ignore
			}
		}

		// load initial data
		performSearch();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setAlwaysOnTop(true);
		frame.getContentPane().setBackground(new Color(255, 204, 204));
		frame.setBounds(100, 100, 986, 580);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		JLabel headerLabel = new JLabel("SEARCH ITEM");
		headerLabel.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		headerLabel.setForeground(new Color(255, 255, 255));
		headerLabel.setBackground(new Color(128, 0, 0));
		headerLabel.setOpaque(true);
		headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
		headerLabel.setHorizontalAlignment(SwingConstants.CENTER);
		headerLabel.setBounds(0, 0, 972, 57);
		frame.getContentPane().add(headerLabel);
		
		JLabel lblName_1 = new JLabel("Name");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 67, 508, 12);
		frame.getContentPane().add(lblName_1);
		
		tfSearch = new JTextField();
		tfSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfSearch.setColumns(10);
		tfSearch.setBounds(10, 89, 508, 32);
		frame.getContentPane().add(tfSearch);
		
		cbStatus = new JComboBox();
		cbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbStatus.setBounds(528, 89, 295, 32);
		frame.getContentPane().add(cbStatus);
		
		lblStatusLabel = new JLabel("Status");
		lblStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblStatusLabel.setBounds(528, 67, 295, 12);
		frame.getContentPane().add(lblStatusLabel);
		
		btnSearch = new JButton("Search");
		btnSearch.setForeground(Color.BLACK);
		btnSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnSearch.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnSearch.setBackground(Color.WHITE);
		btnSearch.setBounds(833, 89, 129, 32);
		frame.getContentPane().add(btnSearch);
		btnSearch.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				performSearch();
			}
		});
		
		btnEnter = new JButton("Enter");
		btnEnter.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = table.getSelectedRow();
				if (row < 0) return;
				int cols = table.getColumnCount();
				int col = Math.min(Math.max(0, returnColumn), cols - 1);
				Object val = table.getValueAt(row, col);
				if (parentForm != null) {
					parentForm.receiveSearchResult(val == null ? "" : String.valueOf(val));
				}
				frame.dispose();
			}
		});
		btnEnter.setForeground(Color.BLACK);
		btnEnter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnEnter.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnEnter.setBackground(Color.WHITE);
		btnEnter.setBounds(814, 501, 148, 32);
		frame.getContentPane().add(btnEnter);
		
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		scrollPane.setBounds(10, 142, 952, 337);
		frame.getContentPane().add(scrollPane);
		
		table = new JTable(){
		    @Override
		    public boolean isCellEditable(int row, int column) {
		        return false; // ✅ makes all cells non-editable
		    }
		};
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
				columns
			));
		
		table.setForeground(Color.BLACK);
		table.setGridColor(new Color(50, 0, 0));
		table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		table.setBackground(new Color(230, 173, 173));
		
		table.getColumnModel().getColumn(0).setResizable(false);
		table.getColumnModel().getColumn(0).setPreferredWidth(58);
		table.getColumnModel().getColumn(0).setMaxWidth(58);
		scrollPane.setViewportView(table);
	}

	private void performSearch() {
		String keyword = tfSearch.getText() == null ? "" : tfSearch.getText().trim();
		DefaultTableModel model = new DefaultTableModel();
		model.setColumnIdentifiers(columns);
		try {
			switch (searchType) {
				case 1: { // account - load all if empty, or search by keyword
					java.util.ArrayList<database.account> list;
					if (keyword.isEmpty()) {
						// Load all accounts
						list = repo.account_list;
					} else {
						int id = 0;
						try { id = Integer.parseInt(keyword); } catch (Exception ex) { id = 0; }
						list = repo.search_account(id, keyword);
					}
					for (database.account a : list) {
						model.addRow(new Object[]{a.id, a.fname != null ? a.fname : "", a.lname != null ? a.lname : "", a.email != null ? a.email : ""});
					}
					break;
				}
				case 2: { // asset - load all if empty, or search
					java.util.ArrayList<database.asset> list;
					if (keyword.isEmpty()) {
						list = repo.asset_list;
					} else {
						int id = 0;
						try { id = Integer.parseInt(keyword); } catch (Exception ex) { id = 0; }
						list = repo.search_asset(id, keyword);
					}
					for (database.asset a : list) {
						String building = "";
						try { building = a.building_info != null ? a.building_info.buiding_name : ""; } catch (Exception ex) {}
						model.addRow(new Object[]{a.asset_id, a.asset_name != null ? a.asset_name : "", a.asset_quantity, a.asset_status != null ? a.asset_status : "", building});
					}
					break;
				}
				case 3: { // building - load all if empty, or search
					java.util.ArrayList<database.building> list;
					if (keyword.isEmpty()) {
						list = repo.buildings_list;
					} else {
						int id = 0;
						try { id = Integer.parseInt(keyword); } catch (Exception ex) { id = 0; }
						list = repo.search_building(id, keyword);
					}
					for (database.building b : list) {
						int count = repo.getBuildingAssetCount(b.building_id);
						model.addRow(new Object[]{b.building_id, b.buiding_name != null ? b.buiding_name : "", b.building_type != null ? b.building_type : "", count});
					}
					break;
				}
				case 4: { // receiver - load all if empty, or search
					java.util.ArrayList<database.receiver> list;
					if (keyword.isEmpty()) {
						list = repo.receivers_list;
					} else {
						int id = 0;
						try { id = Integer.parseInt(keyword); } catch (Exception ex) { id = 0; }
						list = repo.search_receiver(id, keyword, null);
					}
					for (database.receiver r : list) {
						model.addRow(new Object[]{r.receiver_id, r.fname != null ? r.fname : "", r.lname != null ? r.lname : "", r.email != null ? r.email : ""});
					}
					break;
				}
				case 5: { // liquidation - load all if empty, or search
					java.util.ArrayList<database.liquidation> list;
					if (keyword.isEmpty()) {
						list = repo.liquidations_list;
					} else {
						int id = 0;
						try { id = Integer.parseInt(keyword); } catch (Exception ex) { id = 0; }
						list = repo.search_liquidation(id, keyword);
					}
					for (database.liquidation l : list) {
						String assetName = "";
						try { assetName = l.asset_info != null ? l.asset_info.asset_name : ""; } catch (Exception ex) {}
						model.addRow(new Object[]{l.liquidation_id, assetName, l.liquidation_quantity, l.liquidation_price, l.liquidation_status != null ? l.liquidation_status : ""});
					}
					break;
				}
				default: {
					break;
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		table.setModel(model);
		try {
			table.getColumnModel().getColumn(0).setResizable(false);
			table.getColumnModel().getColumn(0).setPreferredWidth(58);
			table.getColumnModel().getColumn(0).setMaxWidth(58);
		} catch (Exception ex) {}
	}
}
