package main;

import java.awt.EventQueue;
import java.awt.Image;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.ImageIcon;
import java.awt.Color;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;

import java.awt.Font;
import javax.swing.SwingConstants;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.JPasswordField;
import javax.swing.JButton;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import database.account;
import java.awt.Toolkit;

public class login {

	private JFrame frmLogin;
	private JTextField email;
	private JPasswordField pass1;
	private JPasswordField pass2;
	public static account currentAccount;
	

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					login window = new login();
					window.frmLogin.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public login() {
		initialize();
	}
	
	void switchpanel(JPanel panel, JLayeredPane layeredPane) {
		layeredPane.removeAll();
		layeredPane.add(panel);
		layeredPane.repaint();
		layeredPane.revalidate();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frmLogin = new JFrame();
		frmLogin.setResizable(false);
		frmLogin.setIconImage(Toolkit.getDefaultToolkit().getImage(login.class.getResource("/main/icon.png")));
		frmLogin.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		frmLogin.setTitle("Login Page");
		frmLogin.setBounds(100, 100, 685, 533);
		frmLogin.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frmLogin.getContentPane().setLayout(null);
		ImageIcon header =  new ImageIcon(login.class.getResource("/main/UNILOOKUP.png"));
		
		
		JLabel lblNewLabel = new JLabel("     ");
		lblNewLabel.setBorder(new MatteBorder(0, 0, 0, 2, (Color) new Color(0, 0, 0)));
		lblNewLabel.setBackground(Color.DARK_GRAY);
		lblNewLabel.setBounds(0, 0, 327, 496);
		frmLogin.getContentPane().add(lblNewLabel);
		
		ImageIcon loginbg =  new ImageIcon(login.class.getResource("/main/loginbg.jpg"));
		Image scaledImage = loginbg.getImage().getScaledInstance(
			    600,   // target width
			    lblNewLabel.getHeight(),  // target height
			    Image.SCALE_SMOOTH        // smooth scaling
		);
		
		lblNewLabel.setIcon(new ImageIcon(scaledImage));
		
		JLayeredPane layeredPane = new JLayeredPane();
		layeredPane.setBounds(326, 61, 345, 435);
		frmLogin.getContentPane().add(layeredPane);
		
		JPanel PanelLogin = new JPanel();
		PanelLogin.setBackground(Color.WHITE);
		PanelLogin.setBounds(0, 0, 345, 496);
		layeredPane.add(PanelLogin);
	
		layeredPane.setLayer(PanelLogin, Integer.valueOf(0));
		PanelLogin.setLayout(null);
		
		
		// log in panel
		JLabel headerlogin = new JLabel("   LOG IN");
		headerlogin.setHorizontalAlignment(SwingConstants.LEFT);
		headerlogin.setBorder(new MatteBorder(0, 0, 4, 0, (Color) new Color(0, 0, 0)));
		headerlogin.setOpaque(true);
		headerlogin.setIcon(null);
		headerlogin.setForeground(new Color(240, 248, 255));
		headerlogin.setBackground(new Color(128, 0, 0));
		headerlogin.setFont(new Font("Segoe UI", Font.BOLD, 25));
		headerlogin.setBounds(0, 0, 345, 75);
		
		
		PanelLogin.add(headerlogin);
		
		JTextField tfEmail = new JTextField();
		tfEmail.setBorder(new LineBorder(Color.BLACK, 2, true));
		tfEmail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		tfEmail.setBounds(33, 134, 278, 38);
		PanelLogin.add(tfEmail);
		tfEmail.setColumns(10);
		
		JLabel lbEmail = new JLabel("Email");
		lbEmail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lbEmail.setBounds(43, 112, 44, 12);
		PanelLogin.add(lbEmail);
		
		JLabel lbPass = new JLabel("Password");
		lbPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lbPass.setBounds(43, 182, 91, 12);
		PanelLogin.add(lbPass);
		
		JTextField tfPass = new JPasswordField();
		tfPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		tfPass.setBorder(new LineBorder(Color.BLACK, 2, true));
		tfPass.setBounds(33, 204, 278, 38);
		PanelLogin.add(tfPass);
		
		JButton btnLogin = new JButton("Enter Login");
		btnLogin.setBorder(new LineBorder(new Color(0, 0, 0), 3, true));
		btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btnLogin.setBounds(92, 320, 147, 38);

		PanelLogin.add(btnLogin);
		
		JLabel LbSignin = new JLabel("<html><u>No user account, please sign in here</u></html>\r\n");

		LbSignin.setForeground(new Color(240, 128, 128));
		LbSignin.setHorizontalAlignment(SwingConstants.CENTER);
		LbSignin.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		LbSignin.setBounds(33, 384, 278, 18);
		PanelLogin.add(LbSignin);
		
		
		JPanel PanelSignin = new JPanel();
		PanelSignin.setBackground(Color.WHITE);
		PanelSignin.setBounds(0, 0, 345, 496);
		layeredPane.add(PanelSignin);
	
		layeredPane.setLayer(PanelSignin, Integer.valueOf(1));
		PanelSignin.setLayout(null);
		
		JLabel headersignin = new JLabel("   SIGN IN");
		headersignin.setHorizontalAlignment(SwingConstants.LEFT);
		headersignin.setBorder(new MatteBorder(0, 0, 4, 0, (Color) new Color(0, 0, 0)));
		headersignin.setOpaque(true);
		headersignin.setIcon(null);
		headersignin.setForeground(new Color(240, 248, 255));
		headersignin.setBackground(new Color(128, 0, 0));
		headersignin.setFont(new Font("Segoe UI", Font.BOLD, 25));
		headersignin.setBounds(0, 0, 345, 75);
		
		
		PanelSignin.add(headersignin);
		
		email = new JTextField();
		email.setBorder(new LineBorder(Color.BLACK, 2, true));
		email.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		email.setBounds(33, 134, 278, 38);
		PanelSignin.add(email);
		email.setColumns(10);
		
		JLabel lblNewLabel_1 = new JLabel("Email");
		lblNewLabel_1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblNewLabel_1.setBounds(43, 112, 44, 12);
		PanelSignin.add(lblNewLabel_1);
		
		JLabel lblNewLabel_1_1 = new JLabel("Password");
		lblNewLabel_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblNewLabel_1_1.setBounds(43, 182, 91, 12);
		PanelSignin.add(lblNewLabel_1_1);
		
		pass1 = new JPasswordField();
		pass1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		pass1.setBorder(new LineBorder(Color.BLACK, 2, true));
		pass1.setBounds(33, 204, 278, 38);
		PanelSignin.add(pass1);
		
		JButton btnSignin = new JButton("Register");
		btnSignin.setBorder(new LineBorder(new Color(0, 0, 0), 3, true));
		btnSignin.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btnSignin.setBounds(92, 320, 147, 38);
		PanelSignin.add(btnSignin);
		
		JLabel LbLogin = new JLabel("<html><u>Already have account, log in here</u></html>\r\n");

		LbLogin.setForeground(new Color(240, 128, 128));
		LbLogin.setHorizontalAlignment(SwingConstants.CENTER);
		LbLogin.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		LbLogin.setBounds(33, 384, 278, 18);
		PanelSignin.add(LbLogin);
		
		pass2 = new JPasswordField();
		pass2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		pass2.setBorder(new LineBorder(Color.BLACK, 2, true));
		pass2.setBounds(33, 274, 278, 38);
		PanelSignin.add(pass2);
		
		JLabel lblNewLabel_1_1_1 = new JLabel("Confirm Password");
		lblNewLabel_1_1_1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblNewLabel_1_1_1.setBounds(43, 252, 114, 12);
		PanelSignin.add(lblNewLabel_1_1_1);
		
		
		
		JLabel lblNewLabel_2 = new JLabel("    ");
		lblNewLabel_2.setHorizontalAlignment(SwingConstants.LEFT);
		lblNewLabel_2.setBounds(326, 0, 345, 63);
		frmLogin.getContentPane().add(lblNewLabel_2);
		Image scaledImage1 = header.getImage().getScaledInstance(
			    1270,
			    lblNewLabel_2.getHeight(),  // target height
			    Image.SCALE_SMOOTH        // smooth scaling
		);
		
		lblNewLabel_2.setIcon(new ImageIcon(scaledImage1));
		
		btnLogin.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				// TODO Auto-generated method stub
				currentAccount = new account(tfEmail.getText(), String.valueOf(((JPasswordField) tfPass).getPassword()));

				if(currentAccount.id == 0) {
					JOptionPane.showMessageDialog(btnLogin, JOptionPane.ERROR_MESSAGE, "Password or Email do not match!", 0);
				} else {
					JOptionPane.showMessageDialog(btnLogin, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
					dashboard dashboard = new dashboard(currentAccount);
					dashboard.frame.setVisible(true);
					frmLogin.dispose();
				}
			}
				
		});
		
		btnSignin.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {

				if(!String.valueOf(pass1.getPassword()).equals(String.valueOf(pass2.getPassword()))) {
					JOptionPane.showMessageDialog(btnSignin, "Passwords do not match!", "Invalid Password", JOptionPane.ERROR_MESSAGE);
				} else if(String.valueOf(pass1.getPassword()).length() < 8) {
					JOptionPane.showMessageDialog(btnSignin, "Password must be at least 8 characters!", "Invalid Password", JOptionPane.ERROR_MESSAGE);
				} else if(!email.getText().matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
					JOptionPane.showMessageDialog(btnSignin, "Email must have in proper format", "Invalid email format!", JOptionPane.ERROR_MESSAGE);
				} else if(!account.register(email.getText(), String.valueOf(pass1.getPassword()))) {
					JOptionPane.showMessageDialog(btnSignin, "Registration failed! Please try again.", "Registration failed", JOptionPane.ERROR_MESSAGE);
				} else {
					JOptionPane.showMessageDialog(btnSignin, "Registration successful! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
					
					switchpanel(PanelLogin, layeredPane);
					PanelSignin.setVisible(false);
					PanelLogin.setVisible(true);
				}
			}
		});
		
		LbSignin.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				switchpanel(PanelSignin, layeredPane);
				PanelLogin.setVisible(false);
				PanelSignin.setVisible(true);
			}
		});
		
		LbLogin.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				switchpanel(PanelLogin, layeredPane);
				PanelSignin.setVisible(false);
				PanelLogin.setVisible(true);
			}
		});
		
		
		PanelLogin.setVisible(true);
		PanelSignin.setVisible(false);
		

	}
}
