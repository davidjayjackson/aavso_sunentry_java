package AAVSOtools;

//UserInfo.java

/**
* UserInfo.java creates a GUI which gets a website username and
* password from the user and validates them. 
*
* @author Sara J. Beck
* @version 06/12/08
*/

import java.awt.*;
import java.awt.event.*;
import java.math.*;
import java.security.*;
import java.sql.*;
import javax.swing.*;
import java.util.*;

public class UserInfo extends JDialog implements ActionListener, FocusListener {
	private static final int WIDTH = 300;
	private static final int HEIGHT = 250;
	
	private static final String USERS_DATABASE = "aavso_live";
	private static final String USERS_TABLE = "aavso_live.users";
	private static final String PROFILE_TABLE = "aavso_live.profile_values";
	private static final String MEMBER_VIEW = "web_django.view_member_info";
	
	private PreparedStatement checkUnOnlyStatement;
	private PreparedStatement checkUnVsPwStatement;
	private PreparedStatement findObscodeStatement;

	private String usernameText = "Enter your AAVSO Username: ";
	private String passwordText = "Password: ";

	private JTextField usernameField = new JTextField();
	private JPasswordField passwordField = new JPasswordField();;
	
	private JButton okButton = new JButton();
	private JButton quitButton = new JButton();
	private JButton helpButton = new JButton();
	
	private Cursor waitCursor = new Cursor(Cursor.WAIT_CURSOR);
	private Cursor defaultCursor = new Cursor(Cursor.DEFAULT_CURSOR);
	
	private static Frame frame;
	private DBConnector db;
	private SunEntry se;
	private Container cp;
	
	/**
	* Two-parameter constructor for creating the Login GUI
	*
	* @param frame          JDialog frame
	* @param sunEntry			SunEntry
	*/
	
	public UserInfo(Frame frame, SunEntry sunEntry) {
		this(frame, sunEntry, "Sun-Entry - Login");
	}
	
	/**
	* A 3-parameter constructor for setting up the GUI. All of the buttons
	* and text field objects are created here.
	*
	* @param frame				JDialog frame
	* @param sunEntry			SunEntry
	* @param title				JDialog title
	**/
	
	public UserInfo(Frame frame, SunEntry sunEntry, String title) {
		super(frame, "Sun-Entry - Login", true);
		se = sunEntry;
		setSize(WIDTH, HEIGHT);
		setModal(true);
		Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
		setLocation((int) (dim.getWidth() / 3), (int) (dim.getHeight() / 3));

		cp = getContentPane();
		cp.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		cp.setLayout(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(0,10,0,10);
		JPanel usernamePane = new JPanel(new GridLayout(3, 1));
		JLabel usernameLabel = new JLabel(usernameText);
		usernameLabel.setHorizontalAlignment(0);
		usernameLabel.setVerticalAlignment(JLabel.BOTTOM);
		setupField(usernameField, 15, "Enter your AAVSO website username", true);
		usernameField.setHorizontalAlignment(0);
		usernameField.setText(se.getUn());
		usernamePane.add(usernameLabel);
		usernamePane.add(usernameField);
		c.gridx = 0;
		c.gridy = 0;
		c.gridheight = 1;
		c.weightx = .25;
		c.weighty = .25;
		cp.add(usernamePane, c);
		
		JPanel passwordPane = new JPanel(new GridLayout(3, 1));
		JLabel passwordLabel = new JLabel(passwordText);
		passwordLabel.setHorizontalAlignment(0);
		passwordLabel.setVerticalAlignment(JLabel.BOTTOM);
		if (!usernameField.getText().equals("")) {
			passwordField = new JPasswordField(15) {
				public void addNotify() {
					super.addNotify();
					requestFocusInWindow();
				}
			}; 
		} else passwordField = new JPasswordField(15);
		passwordField.setEditable( true );
		passwordField.setHorizontalAlignment(0);
		passwordPane.add(passwordLabel);
		passwordPane.add(passwordField);
		c.gridx = 0;
		c.gridy = 2;
		c.gridheight = 1;
		c.weightx = .25;
		c.weighty = .25;
		cp.add(passwordPane, c);

		JPanel buttonPane = new JPanel(new GridLayout(1,2));
		setupButton(okButton, "OK", true);
		setupButton(quitButton, "Quit", true);
		setupButton(helpButton, "Help" , true);
		getRootPane().setDefaultButton(okButton);
		buttonPane.add(helpButton);
		buttonPane.add(quitButton);
		buttonPane.add(okButton);
		c.gridx = 0;
		c.gridy = 4;
		c.gridheight = 1;
		c.weightx = .25;
		c.weighty = .25;
		cp.add(buttonPane, c);
		
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setVisible( true );
	}
	
	public JButton setupButton(JButton jb, String label, Boolean bool) {
		jb.addActionListener(this);
		jb.setMnemonic(KeyEvent.VK_ENTER);
		jb.setText(label);
		jb.setEnabled(bool);
		return jb;
	}
	
	public JTextField setupField(JTextField jtf, int size, String toolTipText, Boolean bool) {
		jtf.setColumns(size);
		jtf.setEditable(bool);
		jtf.setToolTipText(toolTipText);
		jtf.setBackground(Color.WHITE);
		jtf.addFocusListener(this);
		return jtf;
	}

	/**
	* The username and password are retrieved from the text boxes when
	* "OK" is clicked. 
	*
	* @param ae     Clicking of the OK or Quit buttons
	*/
	
	public void actionPerformed( ActionEvent ae ) {
		if (ae.getSource() == okButton) {
		    se.setUn(checkUN(usernameField.getText().trim(), false));
			char[] input = passwordField.getPassword();
		    String pw = checkPW(new String(input).trim(), false);
			checkUsernameVsPassword(pw);
			se.setObscode(getObscodeFromProfile());
			dispose();
		} if (ae.getSource() == helpButton) {
			JOptionPane.showMessageDialog(null, "You must login using your AAVSO website account username and password.\n"
				+ "If you do not have an account, you can set one up through the AAVSO website:\n"
				+ "http://www.aavso.org", "Login Help", JOptionPane.INFORMATION_MESSAGE);
		} if (ae.getSource() == quitButton) {
			System.exit(0);
		}
	}
	
	protected PreparedStatement createCheckUnVsPwStatement(Connection connect) throws SQLException {
		if (checkUnVsPwStatement == null) {
			checkUnVsPwStatement = connect.prepareStatement("SELECT name from " + USERS_TABLE 
				+ " WHERE name = ? AND pass = ?", ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_READ_ONLY);
		} return checkUnVsPwStatement;
	}
	
	protected PreparedStatement createCheckUnOnlyStatement(Connection connect) throws SQLException {
		if (checkUnOnlyStatement == null) {
			checkUnOnlyStatement = connect.prepareStatement("SELECT name from " + USERS_TABLE 
				+ " WHERE name = ?", ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_READ_ONLY);
		} return checkUnOnlyStatement;
	}
	
	protected PreparedStatement createFindObscodeStatement(Connection connect) throws SQLException {
		if (findObscodeStatement == null) {
			findObscodeStatement = connect.prepareStatement("SELECT obscode from " + MEMBER_VIEW 
				+ " WHERE id = (SELECT value from " + USERS_TABLE + " as u, " + PROFILE_TABLE 
				+ " as v WHERE v.uid = u.uid and v.fid = 19 and u.name = ?)", 
				ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_READ_ONLY);
		} return findObscodeStatement;
	}

	/**
	* This method checks the validity of the user's username
	* and password using the authentication table.
	*/

	public void checkUsernameVsPassword(String password) {
		PreparedStatement pstm;
		PreparedStatement pst;
		ResultSet rs;
		try {
			if (db == null) {
				db = new DBConnector(USERS_DATABASE);
			}
			pstm = createCheckUnVsPwStatement(db.getConn());
			pstm.setString(1, se.getUn());
			pstm.setString(2, encryptPassword(password));
			cp.setCursor(waitCursor);
			rs = db.query(pstm);
			cp.setCursor(defaultCursor);
			if (!rs.first()) {				//if either username or password is bad
				pst = createCheckUnOnlyStatement(db.getConn());
				pst.setString(1, se.getUn()); //check to see if username itself is OK
				cp.setCursor(waitCursor);
				rs = db.query(pst);
				cp.setCursor(defaultCursor);
				while (!rs.first()) {		//insists on real username
					se.setUn(checkUN(se.getUn(), true));
					pst.setString(1, se.getUn());
					cp.setCursor(waitCursor);
					rs = db.query(pst);
					cp.setCursor(defaultCursor);
				} 
				pstm.setString(1, se.getUn());
				pstm.setString(2, encryptPassword(password));
				cp.setCursor(waitCursor);
				rs = db.query(pstm);
				cp.setCursor(defaultCursor);
				while (!rs.first()) { 		//insists on password to match username
					password = checkPW(password, true);
					pstm.setString(2, encryptPassword(password));
					cp.setCursor(waitCursor);
					rs = db.query(pstm);
					cp.setCursor(defaultCursor);
				}
			} rs.last();
		} catch (SQLException sqlex) {
			JOptionPane.showMessageDialog(null, "SQLException: " + sqlex.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	* This method is used for encrypting passwords
	*
	* @param pw		the password to encrypt
	* @return		the encrypted password
	*/
	
	public String encryptPassword(String pw) {
		String passwd = null;
		try {
			MessageDigest md = MessageDigest.getInstance("MD5");
			byte[] defaultBytes = pw.getBytes();
			md.reset();
			md.update(pw.getBytes());
			byte messageDigest[] = md.digest();
			StringBuffer hexString = new StringBuffer();
			for (int i = 0; i < messageDigest.length; i++) {
				String hex = Integer.toHexString(0xFF & messageDigest[i]);
				if (hex.length() == 1) {
					hexString.append('0');
				} hexString.append(hex);
			} passwd = hexString.toString();
		} catch(NoSuchAlgorithmException e) {
			JOptionPane.showMessageDialog(null, "SystemUnavailableException: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
	    } return passwd;
	}

	/**
	* This method is used to check the username to see if it is:
	* 1. null or blank
	* 2. able to pass the validation test in validateUsername(un)
	* If the username passes these filters but failed the query
	* a window pops up asking user to re-enter the username.
	*
	* @param	un				String username
	* @param	queryFailed		Boolean indicating value is not in the 
	*							table queried
	* @return	un 				new value of username
	*/
	
	public String checkUN(String un, Boolean queryFailed) {
		while (un.equals("")) {
			un = JOptionPane.showInputDialog(frame,
					"Please enter a valid AAVSO web site username.",
					"Missing Username",
					JOptionPane.WARNING_MESSAGE);
			if (un == null) {
				System.exit(0);
			} 
		} while (validateEntry(un, 2, 60) == false) {
			un = JOptionPane.showInputDialog(frame,
					"Please enter a valid AAVSO web site username.",
					"Missing Username",
					JOptionPane.WARNING_MESSAGE);
			if (un == null) {
				System.exit(0);
			} 
		} if (queryFailed == true) {
			un = JOptionPane.showInputDialog(frame,
					"Please enter a valid AAVSO web site username.",
					"Missing Username",
					JOptionPane.WARNING_MESSAGE);
			if (un == null) {
				System.exit(0);
			} 
		} usernameField.setText(se.getUn()); 
		return un;
	}

	/**
	* This method is used to check the password to see if it is:
	* 1. null or blank
	* 2. able to pass the validation test in validatePassword(pw)
	* If the password passes these filters but failed the query
	* a window pops up asking user to re-enter the password.
	*
	* @param	un				String password
	* @param	queryFailed		Boolean indicating value is not in the 
	*							table queried
	* @return	un 				new value of password
	*/
	
	public String checkPW(String pw, Boolean queryFailed) {
		JPasswordField tempField = new JPasswordField(15);
		tempField.setEchoChar('*');
		while (pw.equals("")) {
		    int p = JOptionPane.showConfirmDialog(null, tempField,"Please enter a valid password!",
							JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
			if (p == JOptionPane.CANCEL_OPTION) {
				System.exit(0);
			} else {
				char[] chars = tempField.getPassword();
				pw = new String(chars);
			}
		} while (validateEntry(pw, 5, 32) == false) {
		    int p = JOptionPane.showConfirmDialog(null, tempField,"Please enter a valid password!",
							JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
			if (p == JOptionPane.CANCEL_OPTION) {
				System.exit(0);
			} else {
				char[] chars = tempField.getPassword();
				pw = new String(chars);
			}
		} if (queryFailed == true) {
		    int p = JOptionPane.showConfirmDialog(null, tempField,"Please enter a valid password!",
							JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
			if (p == JOptionPane.CANCEL_OPTION) {
				System.exit(0);
			} else {
				char[] chars = tempField.getPassword();
				pw = new String(chars);
			}
		} return pw;
	}

	/**
	* This method is used to validate the username checking
	* for certain characters and length
	*
	* @param 	un		the password to check
	* @return	true	if password is OK
	*/
	
	public boolean validateEntry(String entry, int minLength, int maxLength) {
		String charactersAllowed = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%&.*()_-+=?<>/ "; 
		if((entry.length() < minLength) & (entry.length() > maxLength))
			return false;
		char[] array = entry.toLowerCase().toCharArray();
		for(int i = 0; i < array.length; i++) {
			if(charactersAllowed.indexOf(array[i]) < 0)
				return false;
        } return true;
    }

	public String getObscodeFromProfile() {
		PreparedStatement obspst;
		ResultSet rs;
		try {
			if (db == null) {
				db = new DBConnector(USERS_DATABASE);
			}
			obspst = createFindObscodeStatement(db.getConn());
			obspst.setString(1, se.getUn());
			rs = db.query(obspst);
			if (!rs.first()) {
				JOptionPane.showMessageDialog(null, "Our records show that you do not have an AAVSO observer code (although\n"
				 	+ "you may already have a solar observer code). Please logon to the AAVSO\nwebsite to request" 
					+ "an Observer Code if you wish to use this tool.", "Invalid Observer Code", JOptionPane.INFORMATION_MESSAGE);
			} else return (rs.getString(1));
//					System.out.println("obscode = " + db.getEditorObscode());
		} catch (SQLException sqlex) {
			JOptionPane.showMessageDialog(null, "SQLException: " + sqlex.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
		} return "no AAVSO obscode";
	}
	
	/**
	* Helper method to close the "UserInfo" window after user hit's "OK"
	*/

	public void hideWindow() {
		setVisible( false );
	}
	
	public void focusGained(FocusEvent fe) {}
	public void focusLost(FocusEvent fe) {}
}