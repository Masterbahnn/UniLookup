package main;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Image;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.border.BevelBorder;
import javax.swing.border.MatteBorder;
import javax.swing.JButton;
import javax.swing.border.LineBorder;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;

import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.awt.event.ActionEvent;


// database class main
import database.building;
import database.asset;
import database.receiver;
import database.liquidation;

// database class logs
import database.payment;
import database.account;
import database.acquisition;
import database.transfer;
import database.disposal;
import database.distribution;

// stores all files
import database.repositories;

import javax.swing.DefaultComboBoxModel;
import java.awt.Toolkit;
import java.awt.CardLayout;
import javax.swing.JTextPane;

public class forms {

	JFrame frame;
	private JTextField tfName, tfPrice, tfQuantity;
	private JPanel pnlAssets, pnlBuildings, pnlReceiver, pnlLiquidation, pnlPayments, pnlDistribute, pnlDispose, pnlTransfer;
	private JLayeredPane layeredPane;
	private JLabel headerLabel;
	private account logged_account;
	private JLabel ImageDisplay, ImageDisplayLiq, ImageDisplayDist;
	
	private boolean isEdit;
	private int lastSearchType = 0; // Track which search was initiated (5=liquidation, 4=receiver, etc)
	static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);
	
	
	// for asset addition or manipultion
	private int asset_id;
	private String fileName, prevfile;
	private File selectedFile;
	private JTextField tfExpirationDate_aset;
	private JTextField tfBuilding;
	private JButton btnUploadImage, btnBrowseBuildings;
	
	// buildings
	private int building_id;
	private JTextField tfBuildingName;
	private JComboBox cbType;
	
	// receivers
	private int receiver_id;
	private JTextField tfReceiverFName;
	private JTextField tfReceiverLName;
	private JTextField tfEmail_Receiver;
	
	// liquidation
	private JTextField tfAsset;
	private JTextField tfPrice_liq;
	private JTextField tfQuntity_liq;
	private JTextField tfExpirationDate;
	
	// payments
	private JTextField tfPrice_pay;
	private JTextField tfQuantity_pay;
	private JTextField tfReceiver;
	private JTextField tfLiquidation;
	
	private JTextField tfPricedist;
	private JTextField tfQuaantityDis;
	private JTextField tfAssetDist;
	private JTextField tfReceiverDist;
	
	private JTextField tfAssetDis;
	private JTextField tfQuantityDispose;
	private JTextField tfAssetTrans;
	private JTextField tfBfo;
	private JTextField tfBto;
	
	
	void switch_panel(JPanel panel) {
		layeredPane.removeAll();
		layeredPane.add(panel);
	    layeredPane.revalidate();
	    layeredPane.repaint();
	}
	
	
	public static boolean isInt(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
	
	public static boolean isDouble(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
	
	public static boolean isValidDate(String dateStr) {
				try {
					// Use LocalDate since the formatter is for a date (yyyy-MM-dd)
					java.time.LocalDate.parse(dateStr, formatter);
					return true;
				} catch (DateTimeParseException e) {
					return false;
				}
    }

	// Safe parsers that return null on failure
	private Integer safeParseInt(String s) {
		if (s == null) return null;
		try {
			return Integer.parseInt(s.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private Double safeParseDouble(String s) {
		if (s == null) return null;
		try {
			return Double.parseDouble(s.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					forms window = new forms(new account(0), 5, false, 0);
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
	public forms(account acc, int type, boolean isEdit, int item_id) {
		
		this.isEdit = isEdit;
		this.logged_account = acc;
		
		initialize();
		ini_assetManip();
		ini_buildingManip();
		ini_receiverManip();
		ini_liquidation();
		ini_payments();
		ini_distribute();
		ini_dispose();
		ini_transfer();
		
		switch(type) {
			case 1: {
				switch_panel(pnlAssets);
				headerLabel.setText(this.isEdit ? "Edit Asset" : "Add Asset");
				if(this.isEdit) {
					asset asset_info = new asset(item_id);
					asset_id = asset_info.asset_id;
					tfName.setText(asset_info.asset_name);
					tfPrice.setText(Double.toString(asset_info.asset_price));
					tfQuantity.setText(Integer.toString(asset_info.asset_quantity));
					tfBuilding.setText(Integer.toString(asset_info.building_id));
					tfExpirationDate_aset.setText(String.valueOf(asset_info.expiration_date));
					
					if(asset_info.asset_status.equals(asset.status[5])) {
						tfQuantity.setEditable(false);
						tfPrice.setEditable(false);
						tfName.setEditable(false);
						tfExpirationDate_aset.setEditable(false);
						btnUploadImage.setEnabled(false);
						btnBrowseBuildings.setEnabled(false);
						JOptionPane.showMessageDialog(null, "Warning: This asset is currently marked as 'Disposed'.");
					}
					prevfile = asset_info.asset_picture;
					fileName = prevfile;
					try {
						BufferedImage img = ImageIO.read(new File(prevfile));
						Image scaled = img.getScaledInstance(480, 300, Image.SCALE_SMOOTH);
						ImageDisplay.setIcon(new ImageIcon(scaled));
						ImageDisplay.setText("");
					} catch (IOException ex) {
						JOptionPane.showMessageDialog(null, "Failed to load image.");
						ImageDisplay.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
					}
					asset_id = asset_info.asset_id;
				}
				break;
			}
			case 2: {
				switch_panel(pnlBuildings); 
				headerLabel.setText(this.isEdit ? "Edit Building" : "Add Building");
				if(this.isEdit) {
					building building_info = new building(item_id);
					tfBuildingName.setText(building_info.buiding_name);
					cbType.setSelectedItem(building_info.building_type);
					building_id = building_info.building_id;
				}
				break;
			}
			case 3: {
				switch_panel(pnlReceiver); 
				headerLabel.setText(this.isEdit ? "Edit Receiver" : "Add Receiver");
				if(this.isEdit) {
					receiver receiver_info = new receiver(item_id);
					receiver_id = receiver_info.receiver_id;
					tfEmail_Receiver.setText(receiver_info.email);
					tfReceiverFName.setText(receiver_info.fname);
					tfReceiverLName.setText(receiver_info.lname);
				}
				break;
			}
			case 4: {
				switch_panel(pnlLiquidation); 
				asset as;
				headerLabel.setText(this.isEdit ? "Edit Liquidation" : "Add Liquidation");
				if(this.isEdit) {
					liquidation liq = new liquidation(item_id);
					tfAsset.setText(String.valueOf(liq.liquidation_id));
					tfPrice_liq.setText(String.valueOf(liq.liquidation_price));
					tfQuntity_liq.setText(String.valueOf(liq.liquidation_quantity));
					tfExpirationDate.setText(String.valueOf(liq.expiration_date));
					as = new asset(liq.asset_id);
				} else {
					tfAsset.setText(item_id > 0 ? String.valueOf(item_id) : "");
					as = new asset(item_id);
					tfPrice_liq.setText(String.valueOf(as.asset_price));
					tfQuntity_liq.setText(String.valueOf(as.asset_quantity));
				}
				
				
				try {
					BufferedImage img = ImageIO.read(new File(as.asset_picture));
					Image scaled = img.getScaledInstance(480, 300, Image.SCALE_SMOOTH);
					ImageDisplayLiq.setIcon(new ImageIcon(scaled));
					ImageDisplayLiq.setText("");
				} catch (IOException ex) {
					JOptionPane.showMessageDialog(null, "Failed to load image.");
					ImageDisplayLiq.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
				}
				
				break;
			}
			case 5: {
				switch_panel(pnlPayments); 
				headerLabel.setText("Initiate Payment");
				liquidation liq = new liquidation(item_id);
				tfLiquidation.setText(String.valueOf(liq.liquidation_id));
				tfQuantity_pay.setText(String.valueOf(liq.liquidation_quantity));
				tfPrice_pay.setText(String.valueOf(liq.liquidation_price));
				break;
			} 
			case 6: {
				switch_panel(pnlDistribute); 
				headerLabel.setText("Distribute Assets");
				asset asset_info = new asset(item_id);
				tfAssetDist.setText(String.valueOf(asset_info.asset_id));
				tfPricedist.setText(Double.toString(asset_info.asset_price));
				tfQuaantityDis.setText(Integer.toString(asset_info.asset_quantity));
				
				try {
					BufferedImage img = ImageIO.read(new File(asset_info.asset_picture));

					// Scale image to fit preview
					Image scaled = img.getScaledInstance(480, 300, Image.SCALE_SMOOTH);
					ImageDisplayLiq.setIcon(new ImageIcon(scaled));
					ImageDisplayLiq.setText("");

				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "Failed to load image.");
					ImageDisplayLiq.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
				}
				
				break;
			} 
			case 7: {
				switch_panel(pnlDispose); 
				headerLabel.setText("Dispose Assets");
				asset asset_info = new asset(item_id);
				tfAssetDis.setText(String.valueOf(asset_info.asset_id));
				tfQuantityDispose.setText(Integer.toString(asset_info.asset_quantity));
				break;
			} 
			case 8: {
				switch_panel(pnlTransfer); 
				headerLabel.setText("Transfer Assets");
				asset asset_info = new asset(item_id);
				tfAssetTrans.setText(String.valueOf(asset_info.asset_id));
				tfBfo.setText(Integer.toString(asset_info.building_id));
				tfQuantityDispose.setText(Integer.toString(asset_info.asset_quantity));
				break;
			}
		}
	}

	/**
	 * Receive a search result returned from the `search` window.
	 * This attempts to place the value into the most relevant visible field
	 * based on the last search type initiated.
	 */
	public void receiveSearchResult(String value) {
		if (value == null) return;
		String header = headerLabel.getText() == null ? "" : headerLabel.getText().toLowerCase();
		try {
			// Asset search result
			if (lastSearchType == 2) {
				// Place into the most relevant field depending on which panel/header is active
				if (header.contains("liquidation")) {
					if (tfAsset != null) tfAsset.setText(value);
				} else if (header.contains("distribute")) {
					if (tfAssetDist != null) tfAssetDist.setText(value);
				} else if (header.contains("transfer")) {
					if (tfAssetTrans != null) tfAssetTrans.setText(value);
				} else if (header.contains("asset") || header.contains("add asset") || header.contains("edit asset")) {
					// When searching from the asset panel, the search result may be an ID or name.
					if (tfAsset != null) tfAsset.setText(value);
				}
				// Try to interpret the value as an asset ID and populate price/quantity/image
				try {
					int id = Integer.parseInt(value);
					asset a = new asset(id);
					if (header.contains("liquidation")) {
						if (tfQuntity_liq != null) tfQuntity_liq.setText(String.valueOf(a.asset_quantity));
						if (tfPrice_liq != null) tfPrice_liq.setText(String.valueOf(a.asset_price));
						if (ImageDisplayLiq != null) {
							try {
								BufferedImage img = ImageIO.read(new File(a.asset_picture));
								Image scaled = img.getScaledInstance(480, 300, Image.SCALE_SMOOTH);
								ImageDisplayLiq.setIcon(new ImageIcon(scaled));
								ImageDisplayLiq.setText("");
							} catch (Exception ex) {
								ImageDisplayLiq.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
							}
						}
					} else if (header.contains("distribute")) {
						if (tfQuaantityDis != null) tfQuaantityDis.setText(String.valueOf(a.asset_quantity));
						if (tfPricedist != null) tfPricedist.setText(String.valueOf(a.asset_price));
						if (ImageDisplayDist != null) {
							try {
								BufferedImage img = ImageIO.read(new File(a.asset_picture));
								Image scaled = img.getScaledInstance(480, 300, Image.SCALE_SMOOTH);
								ImageDisplayDist.setIcon(new ImageIcon(scaled));
								ImageDisplayDist.setText("");
							} catch (Exception ex) {
								ImageDisplayDist.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
							}
						}
					} else if (header.contains("dispose")) {
						if (tfQuantityDispose != null) tfQuantityDispose.setText(String.valueOf(a.asset_quantity));
						if (ImageDisplayDist != null) {
							try {
								BufferedImage img = ImageIO.read(new File(a.asset_picture));
								Image scaled = img.getScaledInstance(480, 300, Image.SCALE_SMOOTH);
								ImageDisplayDist.setIcon(new ImageIcon(scaled));
								ImageDisplayDist.setText("");
							} catch (Exception ex) {
								ImageDisplayDist.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
							}
						}
					} else {
						// Asset panel or unknown: set main asset fields
						if (tfQuantity != null) tfQuantity.setText(String.valueOf(a.asset_quantity));
						if (tfPrice != null) tfPrice.setText(String.valueOf(a.asset_price));
						if (ImageDisplay != null) {
							try {
								BufferedImage img = ImageIO.read(new File(a.asset_picture));
								Image scaled = img.getScaledInstance(480, 300, Image.SCALE_SMOOTH);
								ImageDisplay.setIcon(new ImageIcon(scaled));
								ImageDisplay.setText("");
							} catch (Exception ex) {
								ImageDisplay.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
							}
						}
					}
				} catch (NumberFormatException nfe) {
					// value is not an integer ID - ignore additional population
				}
				return;
			} else if (lastSearchType == 3) {
				// building search
				if (tfBuilding != null) tfBuilding.setText(value);
				if (tfBto != null) tfBto.setText(value);
				if (tfBfo != null) tfBfo.setText(value);
				return;
			} else if (header.contains("payment")) {
				if (lastSearchType == 5) {
					if (tfLiquidation != null) tfLiquidation.setText(value);
					// try to populate liquidation details
					try {
						int id = Integer.parseInt(value);
						liquidation l = new liquidation(id);
						if (tfQuantity_pay != null) tfQuantity_pay.setText(String.valueOf(l.liquidation_quantity));
						if (tfPrice_pay != null) tfPrice_pay.setText(String.valueOf(l.liquidation_price));
					} catch (Exception ex) {
						// ignore
					}
				} else if (lastSearchType == 4) {
					if (tfReceiver != null) tfReceiver.setText(value);
				}
				return;
			} else if (header.contains("distribute")) {
				if (lastSearchType == 4) {
					if (tfReceiverDist != null) tfReceiverDist.setText(value);
				}
				return;
			} else if (header.contains("transfer")) {
				if (lastSearchType == 3) {
					if (tfBto != null) tfBto.setText(value);
				}
				return;
			}
			
		} catch (Exception e) {
			// ignore to avoid breaking caller
			e.printStackTrace();
		}
	}
	
	private void chooseImage() {
        JFileChooser fileChooser = new JFileChooser();

        // Only allow image files
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Image Files", "jpg", "jpeg", "png", "gif", "bmp", "webp"
        ));

        int result = fileChooser.showOpenDialog(null);


		if (result == JFileChooser.APPROVE_OPTION) {
			this.selectedFile = fileChooser.getSelectedFile();
			fileName = this.selectedFile.getName();

			try {
				BufferedImage img = ImageIO.read(this.selectedFile);

				// Scale image to fit preview
				Image scaled = img.getScaledInstance(480, 300, Image.SCALE_SMOOTH);
				ImageDisplay.setIcon(new ImageIcon(scaled));
				ImageDisplay.setText("");

			} catch (IOException ex) {
				JOptionPane.showMessageDialog(null, "Failed to load image.");
				ImageDisplay.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
			}
		}
	}

	// Helper to get file extension including the dot
	private String getFileExtension(String name) {
		int idx = name.lastIndexOf('.');
		return (idx >= 0) ? name.substring(idx) : "";
	}

	// Initialize the Asset manipulation panel (separated for clarity)
	private void ini_assetManip() {
		ImageDisplay = new JLabel("New label");
		ImageDisplay.setOpaque(true);
		ImageDisplay.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
		ImageDisplay.setHorizontalAlignment(SwingConstants.CENTER);
		ImageDisplay.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		ImageDisplay.setBackground(Color.WHITE);
		ImageDisplay.setBounds(395, 10, 136, 132);
		pnlAssets.add(ImageDisplay);

		btnUploadImage = new JButton("Upload Image");
		btnUploadImage.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				chooseImage();
			}
		});
		btnUploadImage.setForeground(Color.BLACK);
		btnUploadImage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnUploadImage.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnUploadImage.setBackground(Color.WHITE);
		btnUploadImage.setBounds(395, 152, 136, 32);
		pnlAssets.add(btnUploadImage);

		btnBrowseBuildings = new JButton("Browse");
		btnBrowseBuildings.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				lastSearchType = 3; // Set last search type to building
				search searchWindow = new search(3, forms.this, 0);
				searchWindow.frame.setVisible(true);
			}
		});
		btnBrowseBuildings.setForeground(Color.BLACK);
		btnBrowseBuildings.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		btnBrowseBuildings.setBorder(new LineBorder(new Color(0, 0, 0), 1));
		btnBrowseBuildings.setBackground(Color.WHITE);
		btnBrowseBuildings.setBounds(318, 142, 60, 32);
		pnlAssets.add(btnBrowseBuildings);
		if(isEdit) btnBrowseBuildings.setVisible(false); // Hide building browse in edit mode

		JButton btnAddAsset = new JButton("Submit");
		btnAddAsset.setForeground(Color.BLACK);
		btnAddAsset.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddAsset.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddAsset.setBackground(Color.WHITE);
		btnAddAsset.setBounds(383, 325, 148, 32);
		pnlAssets.add(btnAddAsset);

		tfName = new JTextField();
		tfName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfName.setColumns(10);
		tfName.setBounds(10, 27, 370, 32);
		pnlAssets.add(tfName);

		JLabel lblName = new JLabel("Name");
		lblName.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName.setBounds(10, 10, 370, 12);
		pnlAssets.add(lblName);

		tfPrice = new JTextField();
		tfPrice.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfPrice.setColumns(10);
		tfPrice.setBounds(10, 85, 214, 32);
		pnlAssets.add(tfPrice);

		JLabel lblPrice = new JLabel("Price (₱)");
		lblPrice.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblPrice.setBounds(10, 68, 214, 12);
		pnlAssets.add(lblPrice);

		tfQuantity = new JTextField();
		tfQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfQuantity.setColumns(10);
		tfQuantity.setBounds(236, 85, 144, 32);
		pnlAssets.add(tfQuantity);

		JLabel lblQuantity = new JLabel("Quantity");
		lblQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblQuantity.setBounds(236, 64, 144, 12);
		pnlAssets.add(lblQuantity);

		JLabel lblName_1 = new JLabel("Buildings");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 127, 370, 12);
		pnlAssets.add(lblName_1);

		tfBuilding = new JTextField();
		tfBuilding.setEditable(false);
		tfBuilding.setBackground(Color.WHITE);
		tfBuilding.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfBuilding.setColumns(10);
		tfBuilding.setBounds(10, 142, 298, 32);
		pnlAssets.add(tfBuilding);

		tfExpirationDate_aset = new JTextField();
		tfExpirationDate_aset.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfExpirationDate_aset.setColumns(10);
		tfExpirationDate_aset.setBounds(10, 201, 366, 32);
		pnlAssets.add(tfExpirationDate_aset);

		JLabel lblExpirationDte = new JLabel("Expiration Date (yyyy-mm-dd)");
		lblExpirationDte.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblExpirationDte.setBounds(10, 184, 214, 12);
		pnlAssets.add(lblExpirationDte);
		
		

		btnAddAsset.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// basic presence checks
				if (tfBuilding == null || tfQuantity == null || tfPrice == null || tfName == null || tfExpirationDate_aset == null) {
					JOptionPane.showMessageDialog(null, "Internal error: UI not initialized.");
					return;
				}

				// Expiration date is optional; if empty we'll auto-set a reasonable default below
				if(tfBuilding.getText().isBlank() || tfQuantity.getText().isBlank() || tfPrice.getText().isBlank() || tfName.getText().isBlank()) {
					JOptionPane.showMessageDialog(null, "Please fill in required fields (name, price, quantity, building).");
					return;
				}

				Integer qty = safeParseInt(tfQuantity.getText());
				Double price = safeParseDouble(tfPrice.getText());
				Integer buildingId = safeParseInt(tfBuilding.getText());

				if (qty == null || qty <= 0) {
					JOptionPane.showMessageDialog(null, "Quantity must be a positive integer.");
					return;
				}
				if (price == null || price < 0.0) {
					JOptionPane.showMessageDialog(null, "Price must be a non-negative number.");
					return;
				}
				if (buildingId == null || buildingId <= 0) {
					JOptionPane.showMessageDialog(null, "Invalid building selection.");
					return;
				}

				String time = tfExpirationDate_aset.getText().trim();
				LocalDateTime expiration;
				if (time.isEmpty()) {
					// Auto-set asset expiration to 1 year from today if not provided
					expiration = java.time.LocalDate.now().plusYears(1).atStartOfDay();
				} else {
					if (!isValidDate(time)) {
						JOptionPane.showMessageDialog(null, "Expiration date is not in the correct format (yyyy-MM-dd).");
						return;
					}
					expiration = java.time.LocalDate.parse(time, formatter).atStartOfDay();
				}

				// handle image file
				String filepath = prevfile != null ? prevfile : "";
				if (forms.this.selectedFile != null) {
					String selectedFileName = forms.this.selectedFile.getName();
					if (!selectedFileName.equals(prevfile)) {
						String destFolder = "asset_images";
						File folder = new File(destFolder);
						if (!folder.exists() && !folder.mkdirs()) {
							JOptionPane.showMessageDialog(null, "Failed to create image folder.");
							return;
						}
						String extension = getFileExtension(selectedFileName).toLowerCase();
						if (extension.isBlank()) {
							JOptionPane.showMessageDialog(null, "Selected image has no extension.");
							return;
						}
						// whitelist common image extensions
						String[] whitelist = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"};
						boolean ok = false;
						for (String ext : whitelist) if (extension.equals(ext)) { ok = true; break; }
						if (!ok) {
							JOptionPane.showMessageDialog(null, "Unsupported image format.");
							return;
						}

						String newFileName = "asset_" + System.currentTimeMillis() + extension;
						Path source = forms.this.selectedFile.toPath();
						Path destination = Paths.get(destFolder, newFileName);
						try {
							Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
							filepath = destination.toString();
						} catch (IOException ioe) {
							JOptionPane.showMessageDialog(null, "Failed to save image: " + ioe.getMessage());
							return;
						}
					}
				} else if (filepath.isBlank()) {
					JOptionPane.showMessageDialog(null, "Please select an image for the asset.");
					return;
				}

				// determine status
				String status = asset.status[0];
				try {
					building b = new building(buildingId);
					if (b.building_type == building.type[0]) {
						status = asset.status[1];
					}
				} catch (Exception ex) {
					// If building lookup fails, do not block adding but warn
					System.err.println("Warning: failed to determine building type: " + ex.getMessage());
				}

				asset new_asset = new asset(buildingId, logged_account != null ? logged_account.id : 0, tfName.getText().trim(), price, qty, filepath, status, LocalDateTime.now(), expiration);
				
				try {
					if(isEdit) {
						new_asset.asset_id = asset_id;
						if(new_asset.edit_asset()) {
							JOptionPane.showMessageDialog(null, "Asset updated successfully.");
						} else {
							JOptionPane.showMessageDialog(null, "Failed to update asset. Please try again.");
						}
					} else {
						if(new_asset.add_asset()) {
							acquisition new_acquisition = new acquisition(logged_account.id, new_asset.asset_id, buildingId, LocalDateTime.now());
							if (!new_acquisition.add_acquisition())  {
								JOptionPane.showMessageDialog(null, "Asset was added but failed to record acquisition.");
							} else {
								JOptionPane.showMessageDialog(null, "Asset added successfully.");
							}
						} else {
							JOptionPane.showMessageDialog(null, "Failed to add asset. Please try again.");
						}
					}
					
					
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "An error occurred: " + ex.getMessage());
				}

				frame.dispose();
			}
		});
	}
	
	
	
	private void ini_buildingManip() {
		tfBuildingName = new JTextField();
		tfBuildingName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfBuildingName.setColumns(10);
		tfBuildingName.setBounds(10, 27, 521, 32);
		pnlBuildings.add(tfBuildingName);
		
		JLabel lblBuildingName = new JLabel("Building Name");
		lblBuildingName.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblBuildingName.setBounds(10, 10, 521, 12);
		pnlBuildings.add(lblBuildingName);
		
		JButton btnAddBuilding = new JButton("Submit");
		btnAddBuilding.setForeground(Color.BLACK);
		btnAddBuilding.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddBuilding.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddBuilding.setBackground(Color.WHITE);
		btnAddBuilding.setBounds(383, 325, 148, 32);
		pnlBuildings.add(btnAddBuilding);
		
		JLabel lblName_1 = new JLabel("Building Type");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 69, 521, 12);
		pnlBuildings.add(lblName_1);
		
		cbType = new JComboBox();
		cbType.setModel(new DefaultComboBoxModel(building.type));
		cbType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cbType.setBounds(10, 86, 521, 32);
		pnlBuildings.add(cbType);
		
		btnAddBuilding.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (tfBuildingName.getText().isBlank()) {
				    JOptionPane.showMessageDialog(null, "Please fill in all fields.");
				    return;
				}

				String type = String.valueOf(cbType.getSelectedItem());
				building newBuilding = new building(tfBuildingName.getText(), type);

				if (isEdit) {
				    newBuilding.building_id = building_id;
				    if (newBuilding.edit_building()) {
				        JOptionPane.showMessageDialog(null, "Building updated successfully.");
				        frame.dispose();
				    } else {
				        JOptionPane.showMessageDialog(null, "Failed to update building. Please try again.");
				    }
				} else {
				    if (newBuilding.add_buildings()) {
				        JOptionPane.showMessageDialog(null, "Building added successfully.");
				        frame.dispose();
				    } else {
				        JOptionPane.showMessageDialog(null, "Failed to add building. Please try again.");
				    }
				}
				
				frame.dispose();
			}
		});
	}
	
	
	private void ini_receiverManip() {
		tfReceiverFName = new JTextField();
		tfReceiverFName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfReceiverFName.setColumns(10);
		tfReceiverFName.setBounds(10, 32, 521, 32);
		pnlReceiver.add(tfReceiverFName);
		
		JLabel lblReceiverFName = new JLabel("Receiver First Name");
		lblReceiverFName.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblReceiverFName.setBounds(10, 10, 521, 12);
		pnlReceiver.add(lblReceiverFName);
		
		JButton btnAddReceiver = new JButton("Submit");

		btnAddReceiver.setForeground(Color.BLACK);
		btnAddReceiver.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddReceiver.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddReceiver.setBackground(Color.WHITE);
		btnAddReceiver.setBounds(383, 325, 148, 32);
		pnlReceiver.add(btnAddReceiver);
		
		JLabel lblName_1 = new JLabel("Receiver Last Name");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 74, 521, 12);
		pnlReceiver.add(lblName_1);
		
		tfReceiverLName = new JTextField();
		tfReceiverLName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfReceiverLName.setColumns(10);
		tfReceiverLName.setBounds(10, 96, 521, 32);
		pnlReceiver.add(tfReceiverLName);
		
		tfEmail_Receiver = new JTextField();
		tfEmail_Receiver.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfEmail_Receiver.setColumns(10);
		tfEmail_Receiver.setBounds(10, 160, 521, 32);
		pnlReceiver.add(tfEmail_Receiver);
		
		JLabel lblName_1_1 = new JLabel("Receiver Email");
		lblName_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1.setBounds(10, 138, 521, 12);
		pnlReceiver.add(lblName_1_1);
		
		btnAddReceiver.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if(tfEmail_Receiver.getText().isBlank() || tfReceiverFName.getText().isBlank() || tfReceiverLName.getText().isBlank()) {
					JOptionPane.showMessageDialog(null, "Please fill in all fields.");
					return;
				}
				receiver new_rec = new receiver(tfEmail_Receiver.getText(), tfReceiverFName.getText(), tfReceiverLName.getText());;
				
				if(isEdit){
					new_rec.receiver_id = receiver_id;
					if (new_rec.edit_receiver()) {
						JOptionPane.showMessageDialog(null, "Receiver updated successfully.");
					} else {
						JOptionPane.showMessageDialog(null, "Failed to update receiver. Please try again.");
					}
				} else if (new_rec.add_receiver()) {
					JOptionPane.showMessageDialog(null, "Receiver added successfully.");
				} else {
					JOptionPane.showMessageDialog(null, "Failed to add receiver. Please try again.");
				} 
				
				frame.dispose();
			}
		});
	}
	
	private void ini_liquidation() {
		JLabel lblAsset = new JLabel("Asset Name / ID");
		lblAsset.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblAsset.setBounds(10, 11, 260, 12);
		pnlLiquidation.add(lblAsset);
		
		ImageDisplayLiq = new JLabel("New label");
		ImageDisplayLiq.setOpaque(true);
		ImageDisplayLiq.setHorizontalAlignment(SwingConstants.CENTER);
		ImageDisplayLiq.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		ImageDisplayLiq.setBackground(Color.WHITE);
		ImageDisplayLiq.setBounds(394, 11, 136, 132);
		pnlLiquidation.add(ImageDisplayLiq);
		
		tfPrice_liq = new JTextField();
		tfPrice_liq.setEditable(false);
		tfPrice_liq.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfPrice_liq.setColumns(10);
		tfPrice_liq.setBounds(10, 86, 214, 32);
		pnlLiquidation.add(tfPrice_liq);
		
		JLabel lblPrice = new JLabel("Price (₱)");
		lblPrice.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblPrice.setBounds(10, 69, 214, 12);
		pnlLiquidation.add(lblPrice);
		
		tfQuntity_liq = new JTextField();
		tfQuntity_liq.setEditable(false);
		tfQuntity_liq.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfQuntity_liq.setColumns(10);
		tfQuntity_liq.setBounds(236, 86, 144, 32);
		pnlLiquidation.add(tfQuntity_liq);
		
		JLabel lblQuantity = new JLabel("Quantity");
		lblQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblQuantity.setBounds(234, 70, 144, 12);
		pnlLiquidation.add(lblQuantity);
		
		JButton btnAddLiquidation = new JButton("Submit");

		btnAddLiquidation.setForeground(Color.BLACK);
		btnAddLiquidation.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddLiquidation.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddLiquidation.setBackground(Color.WHITE);
		btnAddLiquidation.setBounds(383, 323, 148, 32);
		pnlLiquidation.add(btnAddLiquidation);
		
		tfExpirationDate = new JTextField();
		tfExpirationDate.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfExpirationDate.setColumns(10);
		tfExpirationDate.setBounds(10, 145, 370, 32);
		pnlLiquidation.add(tfExpirationDate);
		
		JLabel lblExpirationDateyyyymmdd = new JLabel("Expiration date (yyyy-mm-dd)");
		lblExpirationDateyyyymmdd.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblExpirationDateyyyymmdd.setBounds(10, 128, 370, 12);
		pnlLiquidation.add(lblExpirationDateyyyymmdd);
		
		tfAsset = new JTextField();
		tfAsset.setEditable(false);
		tfAsset.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfAsset.setColumns(10);
		tfAsset.setBounds(10, 33, 214, 32);
		pnlLiquidation.add(tfAsset);
		
		JButton btnBrowseAssets = new JButton("Browse Assets");
		btnBrowseAssets.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// Open the asset search window. The search result will be handled
				// by receiveSearchResult(...) which will populate the fields and image.
				lastSearchType = 2; // Set last search type to asset
				search searchWindow = new search(2, forms.this, 0); // type 2 = asset, return column 0 = ID
				searchWindow.frame.setVisible(true);
			}
		});
		btnBrowseAssets.setForeground(Color.BLACK);
		btnBrowseAssets.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		btnBrowseAssets.setBorder(new LineBorder(new Color(0, 0, 0), 1));
		btnBrowseAssets.setBackground(Color.WHITE);
		btnBrowseAssets.setBounds(236, 33, 145, 30);
		pnlLiquidation.add(btnBrowseAssets);
		
		btnAddLiquidation.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (tfAsset == null || tfExpirationDate == null || tfPrice_liq == null || tfQuntity_liq == null) {
					JOptionPane.showMessageDialog(null, "Internal error: UI not initialized.");
					return;
				}

				// Expiration date for liquidations is optional; if empty auto-set to 30 days from today
				if(tfAsset.getText().isBlank()) {
					JOptionPane.showMessageDialog(null, "Please select an asset to liquidate.");
					return;
				}
				String expText = tfExpirationDate.getText().trim();
				LocalDateTime expiration;
				if (expText.isEmpty()) {
					expiration = java.time.LocalDate.now().plusDays(30).atStartOfDay();
				} else {
					if (!isValidDate(expText)) {
						JOptionPane.showMessageDialog(null, "Expiration date is not in the correct format (yyyy-MM-dd).");
						return;
					}
					expiration = java.time.LocalDate.parse(expText, formatter).atStartOfDay();
				}

				Integer asset_id = safeParseInt(tfAsset.getText());
				Integer quantity = safeParseInt(tfQuntity_liq.getText());
				Double price = safeParseDouble(tfPrice_liq.getText());
				if (asset_id == null || asset_id <= 0) { JOptionPane.showMessageDialog(null, "Invalid asset."); return; }
				if (quantity == null || quantity <= 0) { JOptionPane.showMessageDialog(null, "Invalid quantity."); return; }
				if (price == null || price < 0) { JOptionPane.showMessageDialog(null, "Invalid price."); return; }

				// create liquidation with current time as liquidation_date and parsed/auto expiration
				liquidation new_liq = new liquidation(logged_account != null ? logged_account.id : 0, asset_id, price, quantity, LocalDateTime.now(), expiration, liquidation.status[0]);

				try {
					asset as = new asset(asset_id);
					boolean added = new_liq.add_liquidation();
					boolean updated = as.update_asset_status(asset.status[2]);
					if(added || updated) {
						JOptionPane.showMessageDialog(null, "Liquidation added successfully.");
					} else {
						JOptionPane.showMessageDialog(null, "Failed to add liquidation. Please try again.");
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "An error occurred: " + ex.getMessage());
				}
				frame.dispose();
			}
		});
	}
	
	
	private void ini_payments() {
		JLabel lblName_1 = new JLabel("Liquidation Asset");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 10, 521, 12);
		pnlPayments.add(lblName_1);
		
		tfPrice_pay = new JTextField();
		tfPrice_pay.setEditable(false);
		tfPrice_pay.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfPrice_pay.setColumns(10);
		tfPrice_pay.setBounds(10, 147, 366, 32);
		pnlPayments.add(tfPrice_pay);
		
		JLabel lblPrice = new JLabel("Price (₱)");
		lblPrice.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblPrice.setBounds(10, 130, 214, 12);
		pnlPayments.add(lblPrice);
		
		tfQuantity_pay = new JTextField();
		tfQuantity_pay.setEditable(false);
		tfQuantity_pay.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfQuantity_pay.setColumns(10);
		tfQuantity_pay.setBounds(386, 147, 144, 32);
		pnlPayments.add(tfQuantity_pay);
		
		JLabel lblQuantity = new JLabel("Quantity");
		lblQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblQuantity.setBounds(384, 131, 144, 12);
		pnlPayments.add(lblQuantity);
		
		JLabel lblName_1_1 = new JLabel("Receiver");
		lblName_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1.setBounds(10, 69, 521, 12);
		pnlPayments.add(lblName_1_1);
		
		JButton btnAddPayment = new JButton("Submit");
		btnAddPayment.setForeground(Color.BLACK);
		btnAddPayment.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddPayment.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddPayment.setBackground(Color.WHITE);
		btnAddPayment.setBounds(383, 322, 148, 32);
		pnlPayments.add(btnAddPayment);
		
		tfReceiver = new JTextField();
		tfReceiver.setEditable(false);
		tfReceiver.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfReceiver.setColumns(10);
		tfReceiver.setBounds(10, 91, 366, 32);
		pnlPayments.add(tfReceiver);
		
		tfLiquidation = new JTextField();
		tfLiquidation.setEditable(false);
		tfLiquidation.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfLiquidation.setColumns(10);
		tfLiquidation.setBounds(10, 27, 366, 32);
		pnlPayments.add(tfLiquidation);
		
		JButton btnBrowseReceivers = new JButton("Browse Receivers");
		btnBrowseReceivers.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				lastSearchType = 4; // Set to receiver search type
				search searchWindow1 = new search(4, forms.this, 0); 
				searchWindow1.frame.setVisible(true);
			}
		});
		btnBrowseReceivers.setForeground(Color.BLACK);
		btnBrowseReceivers.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		btnBrowseReceivers.setBorder(new LineBorder(new Color(0, 0, 0), 1));
		btnBrowseReceivers.setBackground(Color.WHITE);
		btnBrowseReceivers.setBounds(386, 91, 145, 30);
		pnlPayments.add(btnBrowseReceivers);
		
		JButton btnBrowseLiquidations = new JButton("Browse Liquidations");
		btnBrowseLiquidations.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				lastSearchType = 5; // Set to liquidation search type
				search searchWindow = new search(5, forms.this, 0); 
				searchWindow.frame.setVisible(true);
				
			}
		});
		btnBrowseLiquidations.setForeground(Color.BLACK);
		btnBrowseLiquidations.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		btnBrowseLiquidations.setBorder(new LineBorder(new Color(0, 0, 0), 1));
		btnBrowseLiquidations.setBackground(Color.WHITE);
		btnBrowseLiquidations.setBounds(384, 28, 145, 31);
		pnlPayments.add(btnBrowseLiquidations);
		
		btnAddPayment.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (tfReceiver == null || tfLiquidation == null || tfQuantity_pay == null) {
					JOptionPane.showMessageDialog(null, "Internal error: UI not initialized.");
					return;
				}
				if(tfReceiver.getText().isBlank() || tfLiquidation.getText().isBlank()) {
					JOptionPane.showMessageDialog(null, "Please fill in all fields.");
					return;
				}

				Integer liqId = safeParseInt(tfLiquidation.getText());
				Integer receiverId = safeParseInt(tfReceiver.getText());
				Integer qty = safeParseInt(tfQuantity_pay.getText());
				if (liqId == null || liqId <= 0) { JOptionPane.showMessageDialog(null, "Invalid liquidation."); return; }
				if (receiverId == null || receiverId <= 0) { JOptionPane.showMessageDialog(null, "Invalid receiver."); return; }
				if (qty == null || qty <= 0) { JOptionPane.showMessageDialog(null, "Invalid quantity."); return; }

				payment new_payment = new payment(logged_account != null ? logged_account.id : 0, liqId, receiverId, qty, LocalDateTime.now());
				try {
					liquidation liq = new liquidation(liqId);
					asset as = new asset(liq.asset_id);
					if(new_payment.add_payment() && as.update_asset_status(asset.status[3]) && liq.update_liquidation_status(liquidation.status[1])){
						JOptionPane.showMessageDialog(null, "Payment added successfully.");
					} else {
						JOptionPane.showMessageDialog(null, "Failed to add payment. Please try again.");
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "An error occurred: " + ex.getMessage());
				}
				frame.dispose();
			}
		});
	}
	
	private void ini_distribute() {
		ImageDisplayDist = new JLabel("New label");
		ImageDisplayDist.setOpaque(true);
		ImageDisplayDist.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
		ImageDisplayDist.setHorizontalAlignment(SwingConstants.CENTER);
		ImageDisplayDist.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		ImageDisplayDist.setBackground(Color.WHITE);
		ImageDisplayDist.setBounds(395, 10, 136, 132);
		pnlDistribute.add(ImageDisplayDist);
		
		JButton btnAddDistribution = new JButton("Submit");
		btnAddDistribution.setForeground(Color.BLACK);
		btnAddDistribution.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddDistribution.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddDistribution.setBackground(Color.WHITE);
		btnAddDistribution.setBounds(383, 325, 148, 32);
		pnlDistribute.add(btnAddDistribution);
		
		tfPricedist = new JTextField();
		tfPricedist.setBackground(Color.WHITE);
		tfPricedist.setEditable(false);
		tfPricedist.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfPricedist.setColumns(10);
		tfPricedist.setBounds(10, 85, 214, 32);
		pnlDistribute.add(tfPricedist);
		
		JLabel lblPrice = new JLabel("Price (₱)");
		lblPrice.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblPrice.setBounds(10, 68, 214, 12);
		pnlDistribute.add(lblPrice);
		
		tfQuaantityDis = new JTextField();
		tfQuaantityDis.setBackground(Color.WHITE);
		tfQuaantityDis.setEditable(false);
		tfQuaantityDis.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfQuaantityDis.setColumns(10);
		tfQuaantityDis.setBounds(236, 85, 144, 32);
		pnlDistribute.add(tfQuaantityDis);
		
		JLabel lblQuantity = new JLabel("Quantity");
		lblQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblQuantity.setBounds(236, 64, 144, 12);
		pnlDistribute.add(lblQuantity);
		
		tfAssetDist = new JTextField();
		tfAssetDist.setBackground(Color.WHITE);
		tfAssetDist.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfAssetDist.setEditable(false);
		tfAssetDist.setColumns(10);
		tfAssetDist.setBounds(10, 32, 214, 32);
		pnlDistribute.add(tfAssetDist);
		
		JButton btnBrowseAssets = new JButton("Browse Assets");
		btnBrowseAssets.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// Open asset search; processing of the selected asset (price/qty/image)
				// will happen in receiveSearchResult(...) after the user selects an item.
				lastSearchType = 2; // Set to asset search type
				search searchWindow = new search(2, forms.this, 0); // type 2 = asset, return column 0 = ID
				searchWindow.frame.setVisible(true);
			}
		});
		btnBrowseAssets.setForeground(Color.BLACK);
		btnBrowseAssets.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		btnBrowseAssets.setBorder(new LineBorder(new Color(0, 0, 0), 1));
		btnBrowseAssets.setBackground(Color.WHITE);
		btnBrowseAssets.setBounds(236, 32, 145, 30);
		pnlDistribute.add(btnBrowseAssets);

		JLabel lblAsset = new JLabel("Asset Name / ID");
		lblAsset.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblAsset.setBounds(10, 10, 260, 12);
		pnlDistribute.add(lblAsset);

		tfReceiverDist = new JTextField();
		tfReceiverDist.setBackground(Color.WHITE);
		tfReceiverDist.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfReceiverDist.setEditable(false);
		tfReceiverDist.setColumns(10);
		tfReceiverDist.setBounds(10, 167, 370, 32);
		pnlDistribute.add(tfReceiverDist);

		JLabel lblName_1_1 = new JLabel("Receiver");
		lblName_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1.setBounds(10, 145, 370, 12);
		pnlDistribute.add(lblName_1_1);

		JButton btnBrowseReceivers = new JButton("Browse Receivers");
		btnBrowseReceivers.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				lastSearchType = 4; // Set to receiver search type
				search searchWindow1 = new search(4, forms.this, 0);
				searchWindow1.frame.setVisible(true);
			}
		});
		btnBrowseReceivers.setForeground(Color.BLACK);
		btnBrowseReceivers.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		btnBrowseReceivers.setBorder(new LineBorder(new Color(0, 0, 0), 1));
		btnBrowseReceivers.setBackground(Color.WHITE);
		btnBrowseReceivers.setBounds(386, 168, 145, 30);
		pnlDistribute.add(btnBrowseReceivers);
		
		btnAddDistribution.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (tfAssetDist == null || tfReceiverDist == null || tfQuaantityDis == null) {
					JOptionPane.showMessageDialog(null, "Internal error: UI not initialized.");
					return;
				}
				if(tfAssetDist.getText().isBlank() || tfReceiverDist.getText().isBlank()) {
					JOptionPane.showMessageDialog(null, "Please fill in all fields.");
					return;
				}
				Integer assetId = safeParseInt(tfAssetDist.getText());
				Integer receiverId = safeParseInt(tfReceiverDist.getText());
				Integer qty = safeParseInt(tfQuaantityDis.getText());
				if (assetId == null || assetId <= 0) { JOptionPane.showMessageDialog(null, "Invalid asset."); return; }
				if (receiverId == null || receiverId <= 0) { JOptionPane.showMessageDialog(null, "Invalid receiver."); return; }
				if (qty == null || qty <= 0) { JOptionPane.showMessageDialog(null, "Invalid quantity."); return; }

				distribution new_dist = new distribution(logged_account != null ? logged_account.id : 0, assetId, receiverId, qty, LocalDateTime.now());
				try {
					asset as = new asset(assetId);
					if(new_dist.add_distribution() && as.update_asset_status(asset.status[4])){
						JOptionPane.showMessageDialog(null, "Distribution added successfully.");
					} else {
						JOptionPane.showMessageDialog(null, "Failed to add distribution. Please try again.");
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "An error occurred: " + ex.getMessage());
				}
				frame.dispose();
			}
		});
	}
	
	
	private void ini_dispose() {
		JButton btnAddDispose = new JButton("Submit");
		btnAddDispose.setForeground(Color.BLACK);
		btnAddDispose.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddDispose.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddDispose.setBackground(Color.WHITE);
		btnAddDispose.setBounds(383, 325, 148, 32);
		pnlDispose.add(btnAddDispose);
		
		tfAssetDis = new JTextField();
		tfAssetDis.setBackground(Color.WHITE);
		tfAssetDis.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfAssetDis.setEditable(false);
		tfAssetDis.setColumns(10);
		tfAssetDis.setBounds(10, 32, 214, 32);
		pnlDispose.add(tfAssetDis);
		
		JButton btnBrowseAssets = new JButton("Browse Assets");
		btnBrowseAssets.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// Open asset search for disposing. The result will be handled
				// by receiveSearchResult(...) which will populate the fields and image.
				lastSearchType = 2; // Set to asset search type
				search searchWindow = new search(2, forms.this, 0); // type 2 = asset, return column 0 = ID
				searchWindow.frame.setVisible(true);
			}
		});
		btnBrowseAssets.setForeground(Color.BLACK);
		btnBrowseAssets.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		btnBrowseAssets.setBorder(new LineBorder(new Color(0, 0, 0), 1));
		btnBrowseAssets.setBackground(Color.WHITE);
		btnBrowseAssets.setBounds(236, 32, 145, 30);
		pnlDispose.add(btnBrowseAssets);
		
		JLabel lblAsset = new JLabel("Asset Name / ID");
		lblAsset.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblAsset.setBounds(10, 10, 260, 12);
		pnlDispose.add(lblAsset);
		
		JLabel lblName_1_1 = new JLabel("Reason");
		lblName_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1_1.setBounds(10, 69, 370, 12);
		pnlDispose.add(lblName_1_1);
		
		JTextPane tpReason = new JTextPane();
		tpReason.setBorder(new LineBorder(new Color(0, 0, 0)));
		tpReason.setBackground(Color.WHITE);
		tpReason.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tpReason.setBounds(10, 91, 521, 160);
		pnlDispose.add(tpReason);
		
		JLabel lblQuantity = new JLabel("Quantity");
		lblQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblQuantity.setBounds(395, 10, 136, 12);
		pnlDispose.add(lblQuantity);
		
		tfQuantityDispose = new JTextField();
		tfQuantityDispose.setBackground(Color.WHITE);
		tfQuantityDispose.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfQuantityDispose.setEditable(false);
		tfQuantityDispose.setColumns(10);
		tfQuantityDispose.setBounds(397, 32, 134, 32);
		pnlDispose.add(tfQuantityDispose);
		
		btnAddDispose.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (tfAssetDis == null || tfQuantityDispose == null || tpReason == null) {
					JOptionPane.showMessageDialog(null, "Internal error: UI not initialized.");
					return;
				}
				if(tfAssetDis.getText().isBlank() || tpReason.getText().isBlank()) {
					JOptionPane.showMessageDialog(null, "Please fill in all fields.");
					return;
				}
				Integer assetId = safeParseInt(tfAssetDis.getText());
				Integer qty = safeParseInt(tfQuantityDispose.getText());
				if (assetId == null || assetId <= 0) { JOptionPane.showMessageDialog(null, "Invalid asset."); return; }
				if (qty == null || qty <= 0) { JOptionPane.showMessageDialog(null, "Invalid quantity."); return; }

				try {
					disposal new_dispose = new disposal(logged_account != null ? logged_account.id : 0, assetId, qty, tpReason.getText(), LocalDateTime.now());
					asset as = new asset(assetId);
					if(new_dispose.add_disposal() && as.update_asset_status(asset.status[5])){
						JOptionPane.showMessageDialog(null, "Asset disposed successfully.");
					} else {
						JOptionPane.showMessageDialog(null, "Failed to dispose asset. Please try again.");
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "An error occurred: " + ex.getMessage());
				}
				frame.dispose();
			}
		});
		
	}
	
	private void ini_transfer() {
		JButton btnAddDispose = new JButton("Submit");
		btnAddDispose.setForeground(Color.BLACK);
		btnAddDispose.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnAddDispose.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnAddDispose.setBackground(Color.WHITE);
		btnAddDispose.setBounds(383, 325, 148, 32);
		pnlTransfer.add(btnAddDispose);
		
		tfAssetTrans = new JTextField();
		tfAssetTrans.setBackground(Color.WHITE);
		tfAssetTrans.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfAssetTrans.setEditable(false);
		tfAssetTrans.setColumns(10);
		tfAssetTrans.setBounds(10, 32, 367, 32);
		pnlTransfer.add(tfAssetTrans);
		
		JButton btnBrowseAssets = new JButton("Browse Assets");
		btnBrowseAssets.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// Open asset search for transfer. The result will be handled
				// by receiveSearchResult(...) which will populate the fields and image.
				lastSearchType = 2; // Set to asset search type
				search searchWindow = new search(2, forms.this, 0); // type 2 = asset, return column 0 = ID
				searchWindow.frame.setVisible(true);
			}
		});
		btnBrowseAssets.setForeground(Color.BLACK);
		btnBrowseAssets.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		btnBrowseAssets.setBorder(new LineBorder(new Color(0, 0, 0), 1));
		btnBrowseAssets.setBackground(Color.WHITE);
		btnBrowseAssets.setBounds(386, 33, 145, 30);
		pnlTransfer.add(btnBrowseAssets);
		
		JLabel lblAsset = new JLabel("Asset Name / ID");
		lblAsset.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblAsset.setBounds(10, 10, 367, 12);
		pnlTransfer.add(lblAsset);
		
		tfBfo = new JTextField();
		tfBfo.setBackground(Color.WHITE);
		tfBfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfBfo.setEditable(false);
		tfBfo.setColumns(10);
		tfBfo.setBounds(10, 96, 521, 32);
		pnlTransfer.add(tfBfo);
		
		JLabel lblBuildingIdFrom = new JLabel("Building ID From");
		lblBuildingIdFrom.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblBuildingIdFrom.setBounds(10, 74, 521, 12);
		pnlTransfer.add(lblBuildingIdFrom);
		
		tfBto = new JTextField();
		tfBto.setEditable(false);
		tfBto.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		tfBto.setColumns(10);
		tfBto.setBackground(Color.WHITE);
		tfBto.setBounds(10, 152, 367, 32);
		pnlTransfer.add(tfBto);
		
		JButton btnBrowseBuildings_1 = new JButton("Browse Buildings");
		btnBrowseBuildings_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				lastSearchType = 3; // Set to building search type
				search searchWindow = new search(3, forms.this, 0); // type 3 = building, return column 0 = ID
				searchWindow.frame.setVisible(true);
			}
		});
		btnBrowseBuildings_1.setForeground(Color.BLACK);
		btnBrowseBuildings_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		btnBrowseBuildings_1.setBorder(new LineBorder(new Color(0, 0, 0), 1));
		btnBrowseBuildings_1.setBackground(Color.WHITE);
		btnBrowseBuildings_1.setBounds(383, 152, 148, 32);
		pnlTransfer.add(btnBrowseBuildings_1);
		
		JLabel lblName_1 = new JLabel("Buildings");
		lblName_1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblName_1.setBounds(10, 138, 370, 12);
		pnlTransfer.add(lblName_1);
		
		btnAddDispose.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if(tfAssetTrans.getText().isBlank() || tfBfo.getText().isBlank() || tfBto.getText().isBlank()) {
					JOptionPane.showMessageDialog(null, "Please fill in all fields.");
					return;
				} 
				
				transfer trans = new transfer(
						logged_account.id,
						Integer.parseInt(tfAssetTrans.getText()),
						Integer.parseInt(tfBfo.getText()),
						Integer.parseInt(tfBto.getText()),
						LocalDateTime.now()
					);
				// validation & safe parsing
				Integer assetId = safeParseInt(tfAssetTrans.getText());
				Integer bfrom = safeParseInt(tfBfo.getText());
				Integer bto = safeParseInt(tfBto.getText());
				if (assetId == null || assetId <= 0 || bfrom == null || bfrom <= 0 || bto == null || bto <= 0) {
					JOptionPane.showMessageDialog(null, "Invalid transfer details.");
					return;
				}
				transfer transSafe = new transfer(logged_account != null ? logged_account.id : 0, assetId, bfrom, bto, LocalDateTime.now());
				try {
					if(transSafe.add_transfer() && new asset(assetId).update_asset_building(bto)) {
						JOptionPane.showMessageDialog(null, "Transfer added successfully.");
					} else {
						JOptionPane.showMessageDialog(null, "Failed to add transfer. Please try again.");
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "An error occurred: " + ex.getMessage());
				}
					
			}
		});
	}
	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setResizable(false);
		frame.setIconImage(Toolkit.getDefaultToolkit().getImage(forms.class.getResource("/main/icon.png")));
		frame.setAlwaysOnTop(true);
		frame.getContentPane().setBackground(new Color(255, 204, 204));
		frame.setBounds(100, 100, 555, 459);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		JButton btnCancel_1 = new JButton("Cancel");
		btnCancel_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				frame.dispose();
			}
		});
		btnCancel_1.setForeground(Color.BLACK);
		btnCancel_1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnCancel_1.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnCancel_1.setBackground(Color.WHITE);
		btnCancel_1.setBounds(10, 380, 148, 32);
		frame.getContentPane().add(btnCancel_1);
		
		
		headerLabel = new JLabel("<header>");
		headerLabel.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		headerLabel.setForeground(new Color(255, 255, 255));
		headerLabel.setBackground(new Color(128, 0, 0));
		headerLabel.setOpaque(true);
		headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
		headerLabel.setHorizontalAlignment(SwingConstants.CENTER);
		headerLabel.setBounds(0, 0, 541, 57);
		frame.getContentPane().add(headerLabel);
		
		layeredPane = new JLayeredPane();
		layeredPane.setBounds(0, 56, 541, 366);
		frame.getContentPane().add(layeredPane);
		
		pnlAssets = new JPanel();
		pnlAssets.setBackground(new Color(255, 204, 204));
		pnlAssets.setLayout(null);
		
		pnlBuildings = new JPanel();
		pnlBuildings.setBackground(new Color(255, 204, 204));
		pnlBuildings.setLayout(null);
		
		pnlReceiver = new JPanel();
		pnlReceiver.setLayout(null);
		pnlReceiver.setBackground(new Color(255, 204, 204));
		
		pnlLiquidation = new JPanel();
		pnlLiquidation.setLayout(null);
		pnlLiquidation.setBackground(new Color(255, 204, 204));
		layeredPane.setLayout(new CardLayout(0, 0));
		
		pnlPayments = new JPanel();
		pnlPayments.setLayout(null);
		pnlPayments.setBackground(new Color(255, 204, 204));
		
		pnlDistribute = new JPanel();
		pnlDistribute.setLayout(null);
		pnlDistribute.setBackground(new Color(255, 204, 204));
		
		pnlDispose = new JPanel();
		pnlDispose.setLayout(null);
		pnlDispose.setBackground(new Color(255, 204, 204));
		
		pnlTransfer = new JPanel();
		pnlTransfer.setLayout(null);
		pnlTransfer.setBackground(new Color(255, 204, 204));
		
		layeredPane.add(pnlPayments, "name_35343437245700");
		layeredPane.add(pnlLiquidation, "name_35343458391300");
		layeredPane.add(pnlReceiver, "name_35343524858600");
		layeredPane.add(pnlBuildings, "name_35343540921900");
		layeredPane.add(pnlAssets, "name_35343553768600");
		layeredPane.add(pnlDistribute, "name_43794930751900");
		layeredPane.add(pnlDispose, "name_46837583592500");
		layeredPane.add(pnlTransfer, "name_47570458986500");
	}
}
