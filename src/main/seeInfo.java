package main;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JTextPane;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;

import javax.swing.border.MatteBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.BevelBorder;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.awt.event.ActionEvent;
import java.awt.Toolkit;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

public class seeInfo {

	JFrame frame;
	JTextPane tpDescription;
	JLabel ImageDisplayDist;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					seeInfo window = new seeInfo("Test item, this is a description of the item. surely it needs some more text to be a good test case for the text pane. maybe even some more text to make sure it works as intended.", null);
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
	public seeInfo(String description, String picture_path) {
		initialize();
		
		tpDescription.setText(description);
		if (picture_path != null && !picture_path.isEmpty()) {
			try {
				BufferedImage img = ImageIO.read(new File(picture_path));
				Image scaled = img.getScaledInstance(480, 300, Image.SCALE_SMOOTH);
				ImageDisplayDist.setIcon(new ImageIcon(scaled));
				ImageDisplayDist.setText("");
			} catch (Exception ex) {
				ImageDisplayDist.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
			}
		} else {
			ImageDisplayDist.setIcon(new ImageIcon(forms.class.getResource("/asset_images/default.png")));
		}
		
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setResizable(false);
		frame.setIconImage(Toolkit.getDefaultToolkit().getImage(seeInfo.class.getResource("/main/icon.png")));
		frame.getContentPane().setBackground(new Color(255, 204, 204));
		frame.setBounds(100, 100, 562, 482);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setBounds(10, 59, 341, 337);
		frame.getContentPane().add(scrollPane);
		
		tpDescription = new JTextPane();
		scrollPane.setViewportView(tpDescription);
		tpDescription.setText("adsad");
		tpDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		tpDescription.setEditable(false);
		tpDescription.setBorder(new LineBorder(new Color(0, 0, 0)));
		
		JLabel lblNewLabel = new JLabel("SEE INFORMATION");
		lblNewLabel.setBorder(new MatteBorder(0, 0, 2, 0, (Color) new Color(0, 0, 0)));
		lblNewLabel.setForeground(Color.WHITE);
		lblNewLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
		lblNewLabel.setBackground(new Color(165, 42, 42));
		lblNewLabel.setOpaque(true);
		lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel.setBounds(0, 0, 548, 49);
		frame.getContentPane().add(lblNewLabel);
		
		ImageDisplayDist = new JLabel("New label");
		ImageDisplayDist.setOpaque(true);
		ImageDisplayDist.setIcon(new ImageIcon(seeInfo.class.getResource("/asset_images/default.png")));
		ImageDisplayDist.setHorizontalAlignment(SwingConstants.CENTER);
		ImageDisplayDist.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		ImageDisplayDist.setBackground(Color.WHITE);
		ImageDisplayDist.setBounds(361, 59, 177, 176);
		frame.getContentPane().add(ImageDisplayDist);
		
		JButton btnCancel_1 = new JButton("Back");
		btnCancel_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				frame.dispose();
			}
		});
		btnCancel_1.setForeground(Color.BLACK);
		btnCancel_1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		btnCancel_1.setBorder(new LineBorder(new Color(0, 0, 0), 2));
		btnCancel_1.setBackground(Color.WHITE);
		btnCancel_1.setBounds(361, 403, 177, 32);
		frame.getContentPane().add(btnCancel_1);
	}
}
