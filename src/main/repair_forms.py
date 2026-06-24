from pathlib import Path
import sys

path = Path('src/main/forms.java')
text = path.read_text(encoding='utf-8')
start = text.find('private void chooseImage() {')
end = text.find('private void ini_buildingManip() {')
if start == -1 or end == -1:
    print('marker missing', start, end)
    sys.exit(1)
print('start', start, 'end', end)
replacement = '''private void chooseImage() {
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
            }
        }
    }

    private void ini_assetManip() {
        ImageDisplay = new JLabel("New label");
        ImageDisplay.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
        ImageDisplay.setOpaque(true);
        ImageDisplay.setHorizontalAlignment(SwingConstants.CENTER);
        ImageDisplay.setBorder(new BevelBorder(BevelBorder.LOWERED, None, None, None, None));
        ImageDisplay.setBackground(Color.WHITE);
        ImageDisplay.setBounds(395, 10, 136, 132);
        pnlAssets.add(ImageDisplay);

        JButton btnUploadImage = new JButton("Upload Image");
        btnUploadImage.addActionListener(new ActionListener() {
            @Override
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

        JButton btnBrowseBuildings = new JButton("Browse");
        btnBrowseBuildings.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lastSearchType = 3; // Set last search type to building
                search searchWindow = new search(3, forms.this, 1);
                searchWindow.frame.setVisible(true);
            }
        });
        btnBrowseBuildings.setForeground(Color.BLACK);
        btnBrowseBuildings.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnBrowseBuildings.setBorder(new LineBorder(new Color(0, 0, 0), 1));
        btnBrowseBuildings.setBackground(Color.WHITE);
        btnBrowseBuildings.setBounds(318, 142, 60, 32);
        pnlAssets.add(btnBrowseBuildings);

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

        JLabel lblBuildingLabel = new JLabel("Buildings");
        lblBuildingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblBuildingLabel.setBounds(10, 127, 370, 12);
        pnlAssets.add(lblBuildingLabel);

        tfBuilding = new JTextField();
        tfBuilding.setEditable(False);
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
            @Override
            public void actionPerformed(ActionEvent e) {
                if(tfBuilding.getText().isBlank() or tfQuantity.getText().isBlank() or
                        tfPrice.getText().isBlank() or tfName.getText().isBlank() or tfExpirationDate_aset.getText().isBlank()) {
                    JOptionPane.showMessageDialog(None, "Please fill in all fields.");
                    return;
                } else if (not isInt(tfQuantity.getText()) or not isDouble(tfPrice.getText())) {
                    JOptionPane.showMessageDialog(None, "Price or Quantity is not in the correct format.");
                    return;
                } else if(fileName == None or fileName.isBlank() or selectedFile == None) {
                    JOptionPane.showMessageDialog(None, "Please select an image for the asset.");
                    return;
                }

                String filepath = "";
                String selectedFileName = selectedFile.getName();
                if(prevfile == None or not selectedFileName.equals(prevfile)) {
                    try {
                        String destFolder = "asset_images";
                        File folder = new File(destFolder);
                        if (!folder.exists()) folder.mkdirs();
                        String extension = getFileExtension(selectedFile.getName());
                        String newFileName = "asset_" + System.currentTimeMillis() + extension;
                        Path source = selectedFile.toPath();
                        Path destination = Paths.get(destFolder, newFileName);
                        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
                        filepath = destination.toString();
                    } catch (IOException e1) {
                        JOptionPane.showMessageDialog(None, "Failed to save image.");
                        return;
                    }
                } else {
                    filepath = prevfile;
                }

                String name = tfName.getText().trim();
                int Quantity = Integer.parseInt(tfQuantity.getText().trim());
                double Price = Double.parseDouble(tfPrice.getText().trim());
                int building_id = Integer.parseInt(tfBuilding.getText().trim());
                String status = asset.status[0];
                String time = tfExpirationDate_aset.getText().trim();
                LocalDateTime expiration = LocalDateTime.parse(time, formatter);

                if(new building(building_id).building_type == building.type[0]) {
                    status = asset.status[1];
                }

                asset new_asset = new asset(
                        building_id,
                        logged_account.id,
                        name,
                        Price,
                        Quantity,
                        filepath,
                        status,
                        LocalDateTime.now(),
                        expiration);

                if(new_asset.add_asset()) {
                    JOptionPane.showMessageDialog(None, "Asset added successfully.");
                } else {
                    JOptionPane.showMessageDialog(None, "Failed to add asset. Please try again.");
                }

                frame.dispose();
            }
        });
    }

    private void ini_buildingManip() {
'''
new_text = text[:start] + replacement + text[end:]
path.write_text(new_text, encoding='utf-8')
print('patched')
