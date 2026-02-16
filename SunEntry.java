package AAVSOtools;

//SunEntry.java

/**
* This program creates a user interface for creating and uploading monthly
* sunspot reports. It writes data to the solar database, sun_data and sun_header
* tables.
*
* @author Sara J. Beck
* @version 05/01/2012
*/

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.lang.Integer;
import java.net.*;
import java.sql.*;
import java.text.*;
import java.util.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;

public class SunEntry extends JPanel implements ActionListener, FocusListener, 
		ItemListener, KeyListener, WindowListener, MouseListener {

	private static final String DATABASE = "solar";  
	private static final String DATA_TABLE = "solar.sun_data";//test.sun_data
	private static final String HEADER_TABLE = "solar.sun_header";
	private static final String OBSERVER_TABLE = "solar.sun_obsconst";
	private static final String VERSION = " - Version 1.0 ";
	private static final String VERSION_DATE = " (last update: 18 November 2013)";
	private static final String USER_PREFERENCES_FILE = "sun_header.ini";
	private static final String DEFAULT_MAC_FOLDER = "Documents";
	private static final String DEFAULT_EDITOR_NAME = "";
	private static final String DEFAULT_PASSWORD = "";

	private JButton submitButton = new JButton();
	private JButton saveButton = new JButton();
	private JButton quitButton = new JButton();
	private JButton addButton = new JButton();
	private JButton clearButton = new JButton();
	private JButton clearRowsButton = new JButton();
	
	private JComboBox seeingBox;
	private JComboBox monthBox;
	
	private JMenuItem fileOpenItem;
	private JMenuItem fileSaveItem;
	private JMenuItem headerMenuItem;
	private JMenuItem sunEntryHelpItem;
	private JMenuItem observingHelpItem;
	private JMenuItem aboutItem; 
	private JMenuItem viewMenuItem; 
	private JMenuItem viewSummaryItem; 

	private JMenu headerMenu;
	private JMenu fileMenu;
	private JMenu helpMenu; 
	private JMenu sunEntryMenu; 
	private JMenu viewMenu; 

	private JTextArea reportArea = new JTextArea();

	private JTable reportTable = new JTable(10,14);
	private DataFileTableModel model;
	
	private JTextField yearField = new JTextField();
	private JTextField dayField = new JTextField();
	private JTextField hourField = new JTextField();
	private JTextField minuteField = new JTextField();
	private JTextField obscodeField = new JTextField();
	private JTextField groupsField = new JTextField();
	private JTextField spotsField = new JTextField();
	private JTextField wolfField = new JTextField();
	private JTextField remarksField = new JTextField();
	
	private JLabel observerLabel = new JLabel();
	private JLabel countLabel = new JLabel("Observation Count: ");

	private static JFrame frame;
	
	private int sidcSubmitter;
	private int errorCount;
	
	private String focallengthType;
	private String text = "text";
	private String logfile = "logfile";
	private String dataFilePath = null;
	private String obscode;
	private String obsName;
	private String add1;
	private String add2;
	private String city;
	private String state_prov;
	private String zip;
	private String country;
	private String phone;
	private String email;
	private String method;
	private String inst;
	private String aperture;
	private String resolution;
	private String focallength;
	private String eyepiece;
	private String magnification;
	private String filter;
	private String defaultDirectory;
	private String defaultFilename;
	private String un;
	private String message;
	
	private Boolean cgcs;
	private Boolean dataAdded = false;
	
	private String [] monthOptions = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
	private String [] seeingOptions = {"E", "G", "F", "P"};
	
	private PreparedStatement countObsStatement;
	private PreparedStatement selectObscodeStatement;
	private PreparedStatement preparedStatement;
	private PreparedStatement insertDataStatement;
	private PreparedStatement updateHeaderStatement;
	private PreparedStatement checkHeaderStatement;
	private PreparedStatement getDataStatement;
	private PreparedStatement checkForDupsStatement;
	private PreparedStatement addRevisedFlagStatement;
	
	private DecimalFormat dateFormat = new DecimalFormat("00");
	
	private JFileChooser fc = new JFileChooser();
	
	private Cursor waitCursor = new Cursor(Cursor.WAIT_CURSOR);
	private Cursor defaultCursor = new Cursor(Cursor.DEFAULT_CURSOR);

	Calendar today = Calendar.getInstance();
	MyVerifier verifier = new MyVerifier();

	private DBConnector db;

	/**
	* Sets up GUI
	*/

	public SunEntry() {
		super();
		Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
		setLocation(0, 0);
		setLayout(new BorderLayout());
		GridBagConstraints gbc = new GridBagConstraints();

		JMenuBar menuBar = new JMenuBar();
		sunEntryMenu = new JMenu("SunEntry");
		aboutItem = new JMenuItem("About...");
		aboutItem.addActionListener(this);
		sunEntryMenu.add(aboutItem);
		menuBar.add(sunEntryMenu);
		fileMenu = new JMenu("File");
		fileOpenItem = new JMenuItem("Open...");
		fileOpenItem.addActionListener(this);
		fileMenu.add(fileOpenItem);
		fileSaveItem = new JMenuItem("Save...");
		fileSaveItem.addActionListener(this);
		fileMenu.add(fileSaveItem);
		menuBar.add(fileMenu);
		headerMenu = new JMenu("Header");
		headerMenuItem = new JMenuItem("View/Update Header...");
		headerMenuItem.addActionListener(this);
		headerMenu.add(headerMenuItem);
		menuBar.add(headerMenu);
		viewMenu = new JMenu("View data");
		viewMenuItem = new JMenuItem("View Archived Data...");
		viewMenuItem.addActionListener(this);
		viewMenu.add(viewMenuItem);
		viewSummaryItem = new JMenuItem("View Data Summary...");
		viewSummaryItem.addActionListener(this);
		viewMenu.add(viewSummaryItem);
		menuBar.add(viewMenu);
		helpMenu = new JMenu("Help");
		sunEntryHelpItem = new JMenuItem("SunEntry Help");
		sunEntryHelpItem.addActionListener(this);
		sunEntryHelpItem.setEnabled(true);
		helpMenu.add(sunEntryHelpItem);
		observingHelpItem = new JMenuItem("Observing Help");
		observingHelpItem.addActionListener(this);
		observingHelpItem.setEnabled(true);
		helpMenu.add(observingHelpItem);

		menuBar.add(helpMenu);
		
		JPanel observerPanel = new JPanel(new GridBagLayout());
		observerPanel.add(observerLabel, new GBC(0,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		observerPanel.add(countLabel, new GBC(1,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
			
		JPanel timePanel = new JPanel(new GridBagLayout());
		yearField.setText("" + today.get(today.YEAR));
		timePanel.add(setupField(yearField, 3, null, true), new GBC(0,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		monthBox = new JComboBox(monthOptions);
		timePanel.add(setupComboBox(monthBox, monthBox.getItemAt(today.get(today.MONTH))), new GBC(1,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		timePanel.add(setupField(dayField, 2, null, true), new GBC(2,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		timePanel.add(setupField(hourField, 2, null, true), new GBC(3,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		timePanel.add(setupField(minuteField, 2, null, true), new GBC(4,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		timePanel.add(new JLabel("Year"), new GBC(0,1,1,1).setWeight(100,0)
			.setInsets(5,0,0,3));
		timePanel.add(new JLabel("Month"), new GBC(1,1,1,1).setWeight(100,0)
			.setInsets(5,0,0,3));
		timePanel.add(new JLabel("Day"), new GBC(2,1,1,1).setWeight(100,0)
			.setInsets(5,0,0,3));
		timePanel.add(new JLabel("Hour"), new GBC(3,1,1,1).setWeight(100,0)
			.setInsets(5,0,0,3));
		timePanel.add(new JLabel("Minute"), new GBC(4,1,1,1).setWeight(100,0)
			.setInsets(5,0,0,3));
		
		JPanel dataPanel = new JPanel(new GridBagLayout());
		seeingBox = new JComboBox(seeingOptions);
		dataPanel.add(setupComboBox(seeingBox, null), new GBC(0,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		dataPanel.add(setupField(groupsField, 3, null, true), new GBC(1,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		dataPanel.add(setupField(spotsField, 3, null, true), new GBC(2,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		dataPanel.add(setupField(wolfField, 3, null, false), new GBC(3,0,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		wolfField.setFocusable(false);
		dataPanel.add(setupField(remarksField, 20, null, true), new GBC(4,0,3,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(5,0,0,3));
		dataPanel.add(new JLabel("Seeing"), new GBC(0,1,1,1).setWeight(100,0)
			.setInsets(5,0,0,3));
		dataPanel.add(new JLabel("Groups"), new GBC(1,1,1,1).setWeight(100,0)
			.setInsets(5,0,0,3));
		dataPanel.add(new JLabel("Spots"), new GBC(2,1,1,1).setWeight(100,0)
			.setInsets(5,0,0,3));
		dataPanel.add(new JLabel("Wolf"), new GBC(3,1,1,1).setWeight(100,0)
			.setInsets(5,0,0,3));
		dataPanel.add(new JLabel("Remarks"), new GBC(4,1,1,1).setWeight(100,0)
			.setInsets(5,0,0,3));
		
		JPanel addButtonPanel = new JPanel(new GridBagLayout());
		addButtonPanel.add(setupButton(addButton, "Add", false), new GBC(0,0,1,1)
			.setWeight(100,0));

		JPanel buttonPanel = new JPanel(new GridBagLayout());
		buttonPanel.add(setupButton(submitButton, "Upload to database", false), new GBC(0,0,1,1)
			.setWeight(100,0));
		buttonPanel.add(setupButton(saveButton, "Save to text file", false), new GBC(1,0,1,1)
			.setWeight(100,0));
		buttonPanel.add(setupButton(clearRowsButton, "Remove selected row(s)", false), new GBC(2,0,1,1)
			.setWeight(100,0));
		buttonPanel.add(setupButton(clearButton, "Clear all", true), new GBC(3,0,1,1)
			.setWeight(100,0));
		buttonPanel.add(setupButton(quitButton, "Quit", true), new GBC(4,0,1,1)
			.setWeight(100,0));
	
		JPanel reportPanel = new JPanel(new GridBagLayout());
		JScrollPane scrollPane = new JScrollPane(setupTable(reportTable));
		scrollPane.getViewport().setView(reportTable);
		
		reportPanel.add(scrollPane, new GBC(0,1,1,1).setWeight(100,0)
			.setInsets(5,3,5,3).setFill(GBC.HORIZONTAL));

		JPanel wholePanel = new JPanel(new GridBagLayout());
		timePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED), "Date/Time (UT)"));
		dataPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED), "Solar Data"));
		reportPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED), "Report"));
		wholePanel.add(menuBar, new GBC(0,0,3,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setAnchor(GBC.NORTHWEST));
		wholePanel.add(observerPanel, new GBC(1,1,3,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL).setInsets(0,150,0,0));
		wholePanel.add(timePanel, new GBC(0,2,1,1).setWeight(100,0)
			.setFill(GBC.BOTH));
		wholePanel.add(dataPanel, new GBC(1,2,1,1).setWeight(100,0)
			.setFill(GBC.BOTH));
		wholePanel.add(addButtonPanel, new GBC(2,2,1,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL));
		wholePanel.add(reportPanel, new GBC(0,3,3,2).setWeight(100,0)
			.setFill(GBC.BOTH));
		wholePanel.add(buttonPanel, new GBC(0,5,3,1).setWeight(100,0)
			.setFill(GBC.HORIZONTAL));
		JScrollPane wholeScrollPane = new JScrollPane(wholePanel);
		wholeScrollPane.getViewport().setView(wholePanel);
		add(wholeScrollPane);
		validate();

		Set<AWTKeyStroke> forwardKeys = getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS);
		Set<AWTKeyStroke> newForwardKeys = new HashSet<AWTKeyStroke> (forwardKeys);
		newForwardKeys.add(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0));
		setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS,
		    newForwardKeys);

		int messageCount = 1;
		if (!getUserDefaults(USER_PREFERENCES_FILE) && messageCount == 1) {
			setUn("");
			getUserInfo();
			JOptionPane.showMessageDialog(null, "You must enter header information then click \"Submit update\" \nin the header window.", 
				"Header Needed", JOptionPane.INFORMATION_MESSAGE);
			HeaderWindow hw = new HeaderWindow(frame, this);
			messageCount = messageCount + 1;
		} else getUserInfo();
	}

	/**
	* Set up JTextArea
	*
	* @param	jta		JTextArea
	* @param	rows	int number of rows
	* @param	cols	int number of columns
	* @return	jta
	*/

	public JTextArea setupArea(JTextArea jta, int rows, int cols) {
		jta.setRows(rows);
		jta.setColumns(cols);
		jta.setLineWrap(true);
		jta.setWrapStyleWord(true);
		jta.setEditable(true);
		jta.setBackground(Color.WHITE);
		jta.addFocusListener(this);
		jta.addKeyListener(this);
		return jta;
	}

	/**
	* Set up JCheckBoxes
	*
	* @param	jcb		JCheckBox
	* @param	label	The checkbox label
	* @return	jcb
	*/
	
	public JCheckBox setupBox(JCheckBox jcb, String label) {
		jcb.addItemListener(this);
		jcb.setText(label);
		return jcb;
	}

	/**
	* Set up JButtons
	*
	* @param	jb		JButton
	* @param	label	The button label
	* @param	icon	The button icon
	* @return	jb
	*/

	public JButton setupButton(JButton jb, String label, Boolean bool) {
		jb.addActionListener(this);
		jb.setMnemonic(KeyEvent.VK_ENTER);
		jb.addFocusListener(this);
		jb.addKeyListener(this);
		jb.setText(label);
		jb.setEnabled(bool);
		return jb;
	}

	/**
	* Set up JComboBoxes
	*
	* @param	jc				JComboBox
	* @param	selectedItem	the selected item
	* @return	jc
	*/

	public JComboBox setupComboBox(JComboBox jc, Object selectedItem) {
		jc.addActionListener(this);
		jc.addFocusListener(this);
		jc.addItemListener(this);
		jc.addKeyListener(this);
		jc.setInputVerifier(verifier);
		jc.setSelectedItem(selectedItem);
		return jc;
	}

	/**
	* Set up JTextField
	*
	* @param	jtf		JTextField
	* @param	size	The text field size
	* @return	jtf
	*/

	public JTextField setupField(JTextField jtf, int size, String toolTipText, Boolean bool) {
		jtf.setColumns(size);
		jtf.setEditable(bool);
		jtf.setToolTipText(toolTipText);
		jtf.setBackground(Color.WHITE);
		jtf.addFocusListener(this);
		jtf.addKeyListener(this);
		jtf.setInputVerifier(verifier);
		jtf.addActionListener(verifier);
		return jtf;
	}
	
	public JTable setupTable(JTable table) {
		model = new DataFileTableModel(false);
		table.setModel(model);
		table.addMouseListener(this);
		table.addFocusListener(this);
		table.addKeyListener(this);
		table.setAutoCreateRowSorter(true);
		table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
		table.getColumnModel().getColumn(0).setPreferredWidth(30);
		table.getColumnModel().getColumn(1).setPreferredWidth(30);
		table.getColumnModel().getColumn(2).setPreferredWidth(60);
		table.getColumnModel().getColumn(3).setPreferredWidth(30);
		table.getColumnModel().getColumn(4).setPreferredWidth(30);
		table.getColumnModel().getColumn(5).setPreferredWidth(60);
		table.getColumnModel().getColumn(6).setPreferredWidth(30);
		table.getColumnModel().getColumn(7).setPreferredWidth(30);
		table.getColumnModel().getColumn(8).setPreferredWidth(30);
		table.getColumnModel().getColumn(9).setPreferredWidth(30);
		table.getColumnModel().getColumn(10).setPreferredWidth(30);
		table.getColumnModel().getColumn(11).setPreferredWidth(30);
		table.getColumnModel().getColumn(12).setPreferredWidth(60);
		table.getColumnModel().getColumn(13).setPreferredWidth(360);
		InputMap im = table.getInputMap(JTable.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
	    KeyStroke tab = KeyStroke.getKeyStroke(KeyEvent.VK_TAB,0);
	    Action tabAction = new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
				JTable t = (JTable)e.getSource();
				int column = t.getSelectedColumn();
				int row = t.getSelectedRow();
				do {
					if (row == -1) row = 0;//handle no selection
					if (column == -1) column = 0;//ditto
					else column++;
					if (column == t.getColumnCount()) {
						column = 0;
						row++;
						if (row == t.getRowCount()) row = 0;
					} if (column == 12) {
						column = 6;
						row++;
						if (row == t.getRowCount()) row = 0;
					}
				} while (t.isCellEditable(row,column) == false);
				t.changeSelection(row, column, false, false);
				t.editCellAt(row, column);
			}
		};
	    table.getActionMap().put(im.get(tab), tabAction);
		return table;
	} 

	 /**
	 * Opens a window asking the user for their editor initials and path to logfile
	 */
//NOTE: Change to the commented line if/when obscode is added to the sun_obsconst table
//These two methods are used to get first the AAVSO obscode, then check to see if the person has a Solar obscode.
//If they have only an AAVSO obscode then that will be used. 

	public void getUserInfo() {
		UserInfo info = new UserInfo(frame, this);
		if (getObscode().equals("no AAVSO obscode")) {
			System.exit(0);
		} else {
			setObscode(getSolarObscodeFromTable());
			observerLabel.setText("Observer: " + getObscode());
		}
	}
	
	public String getSolarObscodeFromTable() {
		ResultSet rs;
		try {
			if (db == null) {
				db = new DBConnector(DATABASE);
			} createSelectObscodeStatement(db.getConn());
			selectObscodeStatement.setString(1, getObscode());
			frame.setCursor(waitCursor);
			rs = db.query(selectObscodeStatement);
			frame.setCursor(defaultCursor);
			if (!rs.first()) {
				JOptionPane.showMessageDialog(null, "Our records show that you are not in "
					+ "the Solar Observer database.\n"
					+ "Please contact the Solar Section chairman (solar.aavso@gmail.com) "
					+ "and let them know you are submitting data."
					+ "Meanwhile, your data will be entered using your AAVSO observer code.",
					"Unregistered Solar Observer", JOptionPane.INFORMATION_MESSAGE);
				return getObscode();
			} else return rs.getString(1);
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Something is wrong with your SQL query.", 
				"Warning", JOptionPane.ERROR_MESSAGE);
			while (e != null) {
				JOptionPane.showMessageDialog(null, "IOException: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
				e = e.getNextException();
			} 
		} finally {
			frame.setCursor(defaultCursor);
		} return "no obscode";
	}
	
	protected PreparedStatement createSelectObscodeStatement(Connection connect) throws SQLException {
		if (selectObscodeStatement == null) {
			selectObscodeStatement = connect.prepareStatement("SELECT obs from " + OBSERVER_TABLE + " WHERE "
			+ "AAVSO_obscode = ?");
		} return selectObscodeStatement;
	}

	/**
	* This is where all the button actions are defined
	*
	* @param ae     ActionEvent triggered by clicking a button
	*/

	public void actionPerformed( ActionEvent ae ) {
		if (ae.getSource() == addButton) {
			if (checkRecord()) {
				if (!checkForTableDup(dayField.getText())) {
					addLineToReport(new Object[] {dayField.getText(), seeingBox.getSelectedItem(),
						hourField.getText() + minuteField.getText(), groupsField.getText(), spotsField.getText(),
						wolfField.getText(), "", "", "", "", "", "", getObscode(), remarksField.getText()});
					clearFields();
					addButton.setSelected(false);
					saveButton.setEnabled(true);
					clearButton.setEnabled(true);
					clearRowsButton.setEnabled(true);
					submitButton.setEnabled(true);
					yearField.setEnabled(false);
					monthBox.setEnabled(false);
					dayField.requestFocusInWindow(); 
					setDataAdded(true);
					setCountLabel(reportTable.getRowCount());
				}
			}
		} if (ae.getSource() == saveButton || ae.getSource() == fileSaveItem) {
			if (checkData()) {
				saveFile();
			}
		} if (ae.getSource() == submitButton) {
			if (checkData()) {
				checkForDupsAndSubmitData();
			}
		} if (ae.getSource() == clearRowsButton) {
			clearSelectedData();
			setCountLabel(reportTable.getRowCount());
		} if (ae.getSource() == clearButton) {
			clearAllData();
			setCountLabel(reportTable.getRowCount());
		} if (ae.getSource() == quitButton) {
			windowClosingCheck();
		} if (ae.getSource() == fileOpenItem) {
			if (getDefaultFilename() != null && !getDefaultFilename().equals("")) {
				fc.setSelectedFile(new File(getDefaultFilename()));
			} else {
				String fn = (getObscode() + yearField.getText().substring(2) + addLeadingZero("" + (monthBox.getSelectedIndex() + 1)) + ".txt");
				fc.setSelectedFile(new File(fn));
			} if (getDefaultDirectory() != null && !getDefaultDirectory().equals("")) {
				fc.setCurrentDirectory(new File(getDefaultDirectory()));
			} 
			int choice = fc.showOpenDialog(frame);
			if (choice == JFileChooser.APPROVE_OPTION) {
				setDefaultFilename(fc.getSelectedFile() + "");
				setDefaultDirectory(fc.getCurrentDirectory() + "");
				saveButton.setEnabled(true);
				clearRowsButton.setEnabled(true);
				clearButton.setEnabled(true);
				submitButton.setEnabled(true);
				writeFileToTable(new File(getDefaultFilename()));
				yearField.setEnabled(false);
				monthBox.setEnabled(false);
			} dayField.requestFocusInWindow();
			setCountLabel(reportTable.getRowCount());
		} if (ae.getSource() == headerMenuItem) {
			HeaderWindow hw = new HeaderWindow(frame, this);
		} if (ae.getSource() == sunEntryHelpItem) {
				try {
					String url = "http://www.aavso.org/files/solar/sun-entry/SunEntry-help.shtml";
					Hyperlink link = new Hyperlink(url, "Sunspot Reporting Help");
				} catch (MalformedURLException e) {     // new URL() failed
				} catch (IOException e) {               // openConnection() failed
				} catch (Exception e) {}              	// openConnection() failed
		} if (ae.getSource() == observingHelpItem) {
				try {
					String url = "http://www.aavso.org/files/solar/sun-entry/sunspot_observing-help.shtml";
					Hyperlink link = new Hyperlink(url, "Sunspot Observing Help");
				} catch (MalformedURLException e) {     // new URL() failed
				} catch (IOException e) {               // openConnection() failed
				} catch (Exception e) {}              	// openConnection() failed
		} if (ae.getSource() == viewMenuItem) {
			ViewWindow vw = new ViewWindow(frame, this, db);
		} if (ae.getSource() == viewSummaryItem) {
			ViewSummaryReportWindow srw = new ViewSummaryReportWindow(frame, this, db);	
		} if (ae.getSource() == aboutItem) {
			 JOptionPane.showMessageDialog(null, "SunEntry Version " 
					+ VERSION + "\n" + VERSION_DATE
					+ "\n\nAuthor: Sara J. Beck, AAVSO Technical Staff"
					+ "\nwith help from Rodney Howe."
					+ "\n\nFor program questions or to report bugs contact:\n   sara@aavso.org or aavso@aavso.org"
					+ "\nFor solar observing questions write to:\n   solar.aavso@gmail.com", 
					"About SunEntry...", JOptionPane.PLAIN_MESSAGE);
		} 
	}

	/**
	* This is where all the focus events are defined
	*
	* @param fe     FocusEvent triggered by clicking in a text box or text area
	*/

	public void focusGained(FocusEvent fe) {
		if (fe.getSource() == addButton) {
			addButton.setSelected(true);
		} if (fe.getSource() == seeingBox) {
			seeingBox.addKeyListener(new MyKeyListener());
		}
	}

	public void focusLost(FocusEvent fe) {
		if (fe.getSource() == seeingBox) {
			seeingBox.removeKeyListener(new MyKeyListener());
		}
	}

	/**
	* This is where all the checkbox actions are defined
	*
	* @param e     ItemEvent triggered by clicking a checkbox
	*/

	public void itemStateChanged(ItemEvent e) {}

	/**
	* This is where all the key pressed actions are defined
	*
	* @param ke     KeyEvent triggered by certain key strokes (i.e. typing a carriage return)
	*/
	
	public void keyPressed(KeyEvent ke) {
		if (ke.getKeyCode() == KeyEvent.VK_ENTER && addButton.isSelected()) {
			addButton.doClick();
		}
	}

	public void keyTyped(KeyEvent ke) {}
	public void keyReleased(KeyEvent ke) {}

	/**
	* This is where all the window closing events are defined
	*
	* @param e     WindowEvent triggered by closing the window
	*/

	public void windowClosingCheck() {
		if (model.getRowCount() > 0 && getDataAdded() == true) {
			Object[] options = { "Quit", "Save File" };
			int choice = JOptionPane.showOptionDialog(null, "If you close this program now, any un-saved observations will be lost!\n"
				+ "What would you like to do?",
				"Warning", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
				null, options, options[1]);
			if (choice == 0) {
				System.exit(0);
			} else saveFile();
		} else {
			System.exit(0);
		}
	}

	public void windowClosing(WindowEvent e) {
		setUserDefaults();
		windowClosingCheck();
	}

	//not used but required
	public void windowActivated(WindowEvent e) {}
	public void windowDeactivated(WindowEvent e) {}
	public void windowIconified(WindowEvent e) {}
	public void windowDeiconified(WindowEvent e) {}
	public void windowClosed(WindowEvent e) {}
	public void windowOpened(WindowEvent e) {}
	
	public void mouseClicked(MouseEvent e) {}
	public void mouseEntered(MouseEvent e) {}
	public void mouseExited(MouseEvent e) {}
	public void mousePressed(MouseEvent e) {}
	public void mouseReleased(MouseEvent e) {}

	public void addLineToReport(Object[] rowData) {
		model.insertRow(model.getRowCount(), rowData);
		model.fireTableDataChanged();
	}

	public void saveFile() {
		File fileToSave = null;
		int choice = 0;
		int rename = 2;
		if (getDefaultFilename() != null && !getDefaultFilename().equals("")) {
			fc.setSelectedFile(new File(getDefaultFilename()));
		} else {
			String fn = (getObscode() + yearField.getText().substring(2) + addLeadingZero("" + (monthBox.getSelectedIndex() + 1)) + ".txt");
			fc.setSelectedFile(new File(fn));
		} if (getDefaultDirectory() != null && !getDefaultDirectory().equals("")) {
			fc.setCurrentDirectory(new File(getDefaultDirectory()));
		} 
		while ((fileToSave == null || (fileToSave.exists() && rename == 2)) && choice != JFileChooser.CANCEL_OPTION) {
//first time thru and rename selection...
			choice = fc.showSaveDialog(frame);
			if (choice == JFileChooser.APPROVE_OPTION) {
//not cancelled
				setDefaultFilename(fc.getSelectedFile() + "");
				setDefaultDirectory(fc.getCurrentDirectory() + "");
				setUserDefaults();
				fileToSave = fc.getSelectedFile();
			 	if (fileToSave.exists()) {
//file already exists...				
					Object[] options = { "Overwrite file", "Append file", "Rename file" };
					rename = JOptionPane.showOptionDialog(null, "This file already exists!\n"
						+ "What would you like to do?",
						"Warning", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
						null, options, options[0]);
//overwrite file...
					if (rename == 0) {
						writeTableToFile(fileToSave);
					} 
//append file...
					if (rename == 1) {
						if (appendFile(fileToSave)) {
						}
					}
//file doesn't yet exist...
				} else {
					rename = 0;
					writeTableToFile(fileToSave);
				} 
			}
		} setDataAdded(false);
	}

	public void clearSelectedData() {
		int [] rowToDelete = new int[reportTable.getSelectedRowCount()];
		rowToDelete = reportTable.getSelectedRows();
		int numrows = rowToDelete.length;
		for (int i = 0; i < rowToDelete.length; i++) {
			model.removeRow(rowToDelete[i] - i);
		} model.fireTableDataChanged();
		if (reportTable.getRowCount() == 0) {
			yearField.setEnabled(true);
			monthBox.setEnabled(true);
		}
	}
	
	public void clearAllData() {
		while (model.getRowCount() > 0) {
			model.removeRow(model.getRowCount() - 1);
		} model.fireTableDataChanged();
		yearField.setEnabled(true);
		monthBox.setEnabled(true);
		clearFields();
	}
	
	/**
	* This helper method is used to clear a bunch of fields and checkbox selections
	*/
	
	public void clearFields() {
		dayField.setText("");
		hourField.setText("");
		minuteField.setText("");
		spotsField.setText("");
		groupsField.setText("");
		wolfField.setText("");
		seeingBox.setSelectedItem(null);
		remarksField.setText("");
		dayField.requestFocusInWindow();
	}
	
	public String createHeader() {
		String address1, address2, city, state, zip, country, phone, email;
		if (getAdd1() != null && !getAdd1().equals("")) {
			address1 = "\n" + getAdd1();
		} else address1 = "";
		if (getAdd2() != null && !getAdd2().equals("")) {
			address2 = "\n" + getAdd2();
		} else address2 = "";
		if (getCity() != null && !getCity().equals("")) {
			city = "\n" + getCity();
		} else city = "";
		if (getState_prov() != null && !getState_prov().equals("")) {
			state =  ", " + getState_prov();
		} else state = "";
		if (getZip() != null && !getZip().equals("")) {
			zip = " " + getZip();
		} else zip = "";
		if (getCountry() != null && !getCountry().equals("")) {
			country = ", " + getCountry();
		} else country = "";
		if (getPhone() != null && !getPhone().equals("")) {
			phone = "\n" + getPhone();
		} else phone = "";
		if (getEmail() != null && !getEmail().equals("")) {
			email = "\n" + getEmail();
		} else email = "";
		return ("Solar data from: " + getObscode() + "\n" + getObsName() + address1 + address2 + city + state + zip + country
			+ phone + email + "\nFor the month of: " + monthBox.getSelectedItem() + " " + yearField.getText() + "\n"
			+ "Instrument: " + getInst() + "  Method: " + getMethod() + "  Filter: " + getFilter() + "\n" 
			+ "Resolution: " + getResolution() + "Aperture: " + getAperture() + "  Focal length: " 
			+ getFocallength() + " " + getFocallengthType() + "  Eyepiece: " + getEyepiece() 
			+ "  Magnification: " + getMagnification());
	}

	public void writeTableToFile(File filename) {
		Calendar now = Calendar.getInstance();
		PrintWriter pw = null;
		String str = "";
		String am_pm;
		String head_hr;
		int row = 0;
		try {
			pw = new PrintWriter(new BufferedWriter(new FileWriter(filename, false)));
			if (now.get(now.AM_PM) == 1) {
				am_pm = "PM";
			} else am_pm = "AM";
			if (now.get(now.HOUR) == 0) {
				head_hr = "12";
			} else head_hr = ("" + now.get(now.HOUR));
			
			pw.println("********* SunEntry " + (now.get(now.MONTH) + 1) + "/" + now.get(now.DATE) + "/" + now.get(now.YEAR) 
				+ "  " + addLeadingZero(head_hr) + ":" + addLeadingZero("" + now.get(now.MINUTE)) + ":" 
//				+ "  " + addLeadingZero("" + now.get(now.HOUR)) + ":" + addLeadingZero("" + now.get(now.MINUTE)) + ":" 
				+ addLeadingZero("" + now.get(now.SECOND)) + " " + am_pm);
			pw.println(createHeader());
			pw.println("| Day | see |  UT  |  g  |  s  |  W  |  ng |  sg |  ns |  ss |  cg |  cs | Obs. | Remarks");
			for (row = 0; row < reportTable.getRowCount(); row++) {
				str = formatRecordForPrinting(row);
				pw.println(str);
			} setDataAdded(false);
		} catch(IOException e) { JOptionPane.showMessageDialog(null, "IOException: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
		} catch (Exception e) { JOptionPane.showMessageDialog(null, "Exception: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
		} finally {
			if (pw != null) {
				pw.flush();
				pw.close();
			}
		} reportTable.revalidate();
	}

	public Boolean appendFile(File filename) {
		PrintWriter pw = null;
		String str = "";
		int row = 0;
		try {
			if (checkForSameMonth(filename)) {
				pw = new PrintWriter(new BufferedWriter(new FileWriter(filename, true))); //boolean specifies whether file can be appended or not
				for (row = 0; row < reportTable.getRowCount(); row++) {
					str = formatRecordForPrinting(row);
					pw.println(str);
				} JOptionPane.showMessageDialog(null, "The observation(s) have been added to your file.", "Saved", JOptionPane.INFORMATION_MESSAGE);
				return true;
			} 
		} catch(IOException e) { JOptionPane.showMessageDialog(null, "IOException: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
		} catch (Exception e) { JOptionPane.showMessageDialog(null, "Exception: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
		} finally {
			if (pw != null) {
				pw.flush();
				pw.close();
			}
		}
		reportTable.revalidate();
		return false;
	}

	
	public String formatRecordForPrinting(int row) {
		return (String.format("  %2s", reportTable.getValueAt(row, 0).toString()) //Day
			+ String.format("    %1s", reportTable.getValueAt(row, 1).toString()) //see
			+ String.format("     %4s", reportTable.getValueAt(row, 2).toString()) //UT
			+ String.format("   %-3s", reportTable.getValueAt(row, 3).toString()) //g
			+ String.format("   %-3s", reportTable.getValueAt(row, 4).toString()) //s
			+ String.format("   %-3s", reportTable.getValueAt(row, 5).toString()) //W
			+ String.format("    %-3s", reportTable.getValueAt(row, 6).toString()) //ng
			+ String.format("   %-3s", reportTable.getValueAt(row, 7).toString()) //sg
			+ String.format("   %-3s", reportTable.getValueAt(row, 8).toString()) //ns
			+ String.format("   %-3s", reportTable.getValueAt(row, 9).toString()) //ss
			+ String.format("   %-3s", reportTable.getValueAt(row, 10).toString()) //cg
			+ String.format("   %-3s", reportTable.getValueAt(row, 11).toString()) //cs
			+ String.format("  %-3s", reportTable.getValueAt(row, 12).toString()) //Obs //was 3
			+ String.format("   %-20s", reportTable.getValueAt(row, 13).toString())); //Rem
	}
	
	public void writeFileToTable(File datafile) {
		String aLine = new String();
		String header;
		int row = 0;
		int l = 0;
		int i = 0;
		BufferedReader br;
		Boolean unreadable = false;
        try {
			if (datafile.exists() && datafile.canRead()) {
				br = new BufferedReader(new FileReader(datafile));
				do {
					header = br.readLine();
					if (header.contains("For the month of:")) {
						l = header.length();
						if (reportTable.getRowCount() != 0 && !yearField.getText().equals(header.substring(l-4, l))) {
							JOptionPane.showMessageDialog(null, "You are trying to load data for " 
								+ header.substring(l-4, l) + "\ninto a table that contains data for " + yearField.getText() + "!\n"
								+ "You cannot load data for more than one month and year at a time into the table.\n"
								+ "Save or submit the observations in the table before you load data for another month.", 
								"Warning", JOptionPane.ERROR_MESSAGE);
							unreadable = true;
						} else yearField.setText(header.substring(l-4, l));
						i = header.indexOf(":");
						if (reportTable.getRowCount() != 0 && !monthBox.getSelectedItem().equals(header.substring(i + 2, i + 5))) {
							if (unreadable == false) {
								JOptionPane.showMessageDialog(null, "You are trying to load data for " 
									+ header.substring(i + 2, i + 5) + " " + header.substring(l-4, l) 
									+ "\ninto a table that contains data for " + monthBox.getSelectedItem() + " " 
									+ yearField.getText() + "!\n"
									+ "You cannot load data for more than one month and year at a time into the table.\n"
									+ "Save or submit the observations in the table before you load data for another month.", 
									"Warning", JOptionPane.ERROR_MESSAGE);
								unreadable = true;
							}
						} else monthBox.setSelectedItem(header.substring(i + 2, i + 5));
					} if (header.contains("|  cg") || header.contains("|  cs")) {
						setCgcsUsed(true);
					} else setCgcsUsed(false);
				} while (!header.contains("|"));
				if (unreadable == false && l == 0) {
					JOptionPane.showMessageDialog(null, "Please check that the year and month for this file are correct!", 
						"Warning", JOptionPane.ERROR_MESSAGE);
				} if (unreadable == false) {
					aLine = br.readLine();
//					System.out.println(aLine);
					while (aLine != null) {
						while (aLine.length() < 68) {
							aLine = aLine + " ";
						}
						Vector<String> data = new Vector<String>();
						aLine = aLine.replace("-", " ");
						aLine = aLine.replace("|", " ");
						aLine = aLine.replace("FAIR", "F   ");
						aLine = aLine.replace("POOR", "P   ");
						aLine = aLine.replace("GOOD", "G   ");
						aLine = aLine.replace("BAD", "P   ");
						data.addElement(aLine.substring(0,6).trim());   //Day 
						data.addElement(aLine.substring(7,13).trim().toUpperCase());  //see
						data.addElement(aLine.substring(14,20).trim()); //UT
						data.addElement(aLine.substring(21,26).trim()); //g
						data.addElement(aLine.substring(27,32).trim()); //s
						data.addElement(aLine.substring(33,38).trim()); //W
						data.addElement(aLine.substring(39,44).trim()); //ng
						data.addElement(aLine.substring(45,50).trim()); //sg
						data.addElement(aLine.substring(51,56).trim()); //ns
						data.addElement(aLine.substring(57,62).trim()); //ss
						if (getCgcsUsed()) {
							data.addElement(aLine.substring(63,68).trim()); //cg - dummy until this is added to report
							data.addElement(aLine.substring(69,74).trim()); //cs - dummy until this is added to report
							data.addElement(aLine.substring(75,79).trim().toUpperCase()); //Obs
							if (aLine.length() > 79) {
								data.addElement(aLine.substring(80).trim());	//Remarks
							}
						} else {
							data.addElement(""); //cg - dummy until this is added to report
							data.addElement(""); //cs - dummy until this is added to report
							data.addElement(aLine.substring(63,67).trim().toUpperCase()); //Obs
							if (aLine.length() > 67) {
								data.addElement(aLine.substring(68).trim());	//Remarks
							}
						}
						model.insertRow(row,data);
						row = row + 1;
						aLine = br.readLine();
					} br.close();
					model.fireTableDataChanged();
				}
			} 
		} catch (Exception e) {
			e.printStackTrace(); 
		}
	}
	
	public Boolean checkForSameMonth(File datafile) {
		String header;
		int l = 0;
		int i = 0;
		BufferedReader br;
		Boolean unreadable = false;
        try {
			if (datafile.exists() && datafile.canRead()) {
				br = new BufferedReader(new FileReader(datafile));
				do {
					header = br.readLine();
					if (header.contains("For the month of:")) {
						l = header.length();
						if (reportTable.getRowCount() != 0 && !yearField.getText().equals(header.substring(l-4, l))) {
							JOptionPane.showMessageDialog(null, "You are trying to load data for " 
								+ yearField.getText() + "\ninto a file that contains data for " + header.substring(l-4, l) + "!\n"
								+ "You cannot load data for more than one month and year at a time into the same file.\n"
								+ "Please rename your file or add it to one for the correct month.", 
								"Warning", JOptionPane.ERROR_MESSAGE);
							return false;
						} i = header.indexOf(":");
						if (reportTable.getRowCount() != 0 && !monthBox.getSelectedItem().equals(header.substring(i + 2, i + 5))) {
							JOptionPane.showMessageDialog(null, "You are trying to load data for " 
								+ monthBox.getSelectedItem() + " " + yearField.getText()
								+ "\ninto a file that contains data for " 
								+ header.substring(i + 2, i + 5) + " " + header.substring(l-4, l) + "!\n"
								+ "You cannot load data for more than one month and year at a time into the same file.\n"
								+ "Please rename your file or add it to one for the correct month.", 
									"Warning", JOptionPane.ERROR_MESSAGE);
							return false;
						} 
					} 
				} while (!header.contains("|"));
				br.close();
				if (l == 0) {
					JOptionPane.showMessageDialog(null, "Please check that the year and month for this file are correct!", 
						"Warning", JOptionPane.ERROR_MESSAGE);
					return false;
				}
			} else {
				JOptionPane.showMessageDialog(null, "The file you are trying to write to is unreadable!", 
					"Warning", JOptionPane.ERROR_MESSAGE);
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace(); 
		} return true;
	}

//checks that you haven't already added an observation for this date into the table. Returns true if dups

	public Boolean checkForTableDup(String date) {
		if (model.getRowCount() > 0) {
			for (int i = 0; i < model.getRowCount(); i++) {
				if (date.equals(model.getValueAt(i, 0).toString())) {
					Object[] options = { "Enter it anyway", "Go back and fix it" };
					int choice = JOptionPane.showOptionDialog(null, "There is already an observation for this date in the table!\n"
						+ "What would you like to do?",
						"Warning", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
						null, options, options[1]);
					if (choice == 1) {
						dayField.requestFocusInWindow();
						return true;
					} 
				}
			} 
		} return false;
	}
	
	public void checkForDupsAndSubmitData() {
		ResultSet rs;
		int dupCount = 0;
		int submitCount = 0;
		int updateCount = 0;
		int jd = 0;
		String dupList = "";
		try {
			if (db == null) {
				db = new DBConnector(DATABASE);
			} createCheckForDupsStatement(db.getConn());  
			frame.setCursor(waitCursor);
			errorCount = 0;
			for (int i = 0; i < model.getRowCount(); i++) {
				jd = calendarToJD(Integer.parseInt(yearField.getText()), monthBox.getSelectedIndex() + 1, 
					Integer.parseInt("" + model.getValueAt(i, 0)), "" + model.getValueAt(i, 2));
//For each record in the table, check for matching obs, month and day
				checkForDupsStatement.setObject(1, model.getValueAt(i, 12)); //obs
				checkForDupsStatement.setObject(2, jd); //date
				rs = db.query(checkForDupsStatement);
				rs.last();
				int count = rs.getRow();
				if (rs.first()) { 
//One or more possible dups are found
					rs.beforeFirst();
					while (rs.next()) {
						int tableUT = Integer.parseInt("" + model.getValueAt(i,2));
						int databaseUT = Integer.parseInt(rs.getString(6));
//If the time difference is < 12 hours it is a possible dup
						if (Math.abs(tableUT - databaseUT) < 1200) {
//Test to see if it is an exact duplicate or an update
							if (tableUT == databaseUT && rs.getString(7).equals("" + model.getValueAt(i,3))
								&& rs.getString(8).equals("" + model.getValueAt(i,4))
								&& rs.getString(10).equals("" + model.getValueAt(i,6))
								&& rs.getString(11).equals("" + model.getValueAt(i,7))
								&& rs.getString(12).equals("" + model.getValueAt(i,8))
								&& rs.getString(13).equals("" + model.getValueAt(i,9))
								&& rs.getString(14).equals("" + model.getValueAt(i,10))
								&& rs.getString(15).equals("" + model.getValueAt(i,11))
								&& rs.getString(17).equals("" + model.getValueAt(i,13))) {
//This is an exact duplicate
								dupList = dupList + addLeadingZero(rs.getString(4)) + " " + rs.getString(3) + " at " 
									+ rs.getString(6) + " UT: see = " + rs.getString(5) + ", g = " + rs.getString(7) 
									+ ", s = " + rs.getString(8) + ", W = " + rs.getString(9) + "\n";
								dupCount = dupCount + 1;
								rs.afterLast();
							} else {
//This is an update. Pop-up asks if you want to update your observation(s)
								frame.setCursor(defaultCursor);
								Object[] options = { "Update", "Ignore" };
								int choice = JOptionPane.showOptionDialog(null, "There is already an observation for\n"
									+ addLeadingZero(rs.getString(4)) + " " + rs.getString(3) + " at " 
									+ rs.getString(6) + " UT: see = " + rs.getString(5) + ", g = " + rs.getString(7) 
									+ ", s = " + rs.getString(8) + ", W = " + rs.getString(9) 
									+ " (JD " + rs.getString(2) + ")\n"
									+ "in the database!\nWould you like to update the database with new data for this day:\n"
									+ addLeadingZero("" + model.getValueAt(i,0)) + " " + monthBox.getSelectedItem() 
									+ " " + yearField.getText() + " at " + ("" + model.getValueAt(i,2)) + " UT: see = "
									+ ("" + model.getValueAt(i,1)) + ", g = " + ("" + model.getValueAt(i,3)) 
									+ ", s = " + ("" + model.getValueAt(i,4)) + ", W = " + ("" + model.getValueAt(i,5))
									+ " (JD " + jd + ")\nor ignore it as a duplicate?", "Warning", 
									JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);
								if (choice == 0) {
									frame.setCursor(waitCursor);
//update the database
//first mark old observation with revised = 1
									createAddRevisedFlagStatement(db.getConn());
									addRevisedFlagStatement.setString(1, rs.getString(1));
									db.update(addRevisedFlagStatement);
									if (submitTableData(i)) {
										updateCount = updateCount + 1;
									}
								} else {
									frame.setCursor(waitCursor);
//treat it like a duplicate
									dupList = dupList + addLeadingZero(rs.getString(4)) + " " + rs.getString(3) + " at " 
										+ rs.getString(6) + " UT: see = " + rs.getString(5) + ", g = " + rs.getString(7) 
										+ ", s = " + rs.getString(8) + ", W = " + rs.getString(9) + "\n";
									dupCount = dupCount + 1;
								}
							}
//If the time difference is greater than 12 hours it isn't really a duplicate
						} else if (count == rs.getRow()){
							if (submitTableData(i)) {
								submitCount = submitCount + 1;
							} 
						}
					}
//This is for non-dups
				} else {
					if (submitTableData(i)) {
						submitCount = submitCount + 1;
					}
				} 
//Summary report - dups and non-dups and total after everything in the table has been checked.
			} String monyr = getFormattedMonYear(monthBox.getSelectedItem(), yearField.getText());
			createCountObsStatement(db.getConn());
			countObsStatement.setString(1, getObscode()); //obs
			countObsStatement.setString(2, monyr); //monthyr
			rs = db.query(countObsStatement);
			rs.first();
			int monthyr_total = rs.getInt(1);
			frame.setCursor(defaultCursor);
			if (submitCount > 0 || dupCount > 0 || updateCount > 0) {
				String updateSentence = "";
				if (updateCount > 0) {
					updateSentence = "Records updated:\t" + updateCount + "\n";
				}
				String dupSentence = "";
				if (dupCount > 0) {
					dupSentence = ("Duplicates found (not submitted):\t" + dupCount + "\n\n"
						+ "Duplicate record(s):\n" + dupList);
				} 
//Fix this on May 1!				
				JOptionPane.showMessageDialog(null, "TOTAL observations in database for " + monyr + ": " + monthyr_total + "\n\n"
					+ "For this session...\n"
					+ "New records submitted:\t" + submitCount + "\n"
					+ updateSentence + dupSentence, "Upload Summary", JOptionPane.INFORMATION_MESSAGE);
			}
		} catch (SQLException e) {
			while (e != null) {
				JOptionPane.showMessageDialog(null, "SQLException: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
				e = e.getNextException();
			} 
		} finally {
			frame.setCursor(defaultCursor);
		}
	}


	public Boolean submitTableData(int row) {
		int jd = 0;
		try {
			if (db == null) {
				db = new DBConnector(DATABASE);
			} createCheckHeaderStatement(db.getConn());
			checkHeaderStatement.setObject(1, model.getValueAt(row, 12));//Obs
			ResultSet r = db.query(checkHeaderStatement);
			if (r.first()) { //header info is found
				createInsertDataStatement(db.getConn());
				jd = calendarToJD(Integer.parseInt(yearField.getText()), monthBox.getSelectedIndex() + 1, 
					Integer.parseInt("" + model.getValueAt(row, 0)), "" + model.getValueAt(row, 2));
				insertDataStatement.setObject(1, jd);
				insertDataStatement.setObject(2, getFormattedMonYear(monthBox.getSelectedItem(), yearField.getText())); //month year
				insertDataStatement.setObject(3, model.getValueAt(row, 0)); //day
				insertDataStatement.setObject(4, model.getValueAt(row, 1)); //see
				insertDataStatement.setObject(5, model.getValueAt(row, 2)); //UT
				insertDataStatement.setObject(6, model.getValueAt(row, 3)); //g
				insertDataStatement.setObject(7, model.getValueAt(row, 4)); //s
				insertDataStatement.setObject(8, model.getValueAt(row, 5)); //W
				insertDataStatement.setObject(9, model.getValueAt(row, 6)); //ng
				insertDataStatement.setObject(10, model.getValueAt(row, 7));//sg
				insertDataStatement.setObject(11, model.getValueAt(row, 8));//ns
				insertDataStatement.setObject(12, model.getValueAt(row, 9));//ss
				insertDataStatement.setObject(13, model.getValueAt(row, 10));//cg
				insertDataStatement.setObject(14, model.getValueAt(row, 11));//cs
				insertDataStatement.setObject(15, model.getValueAt(row, 12));//Obs
				insertDataStatement.setObject(16, model.getValueAt(row, 13));//Remarks
				insertDataStatement.setInt(17, getExcludeDataValue());//exclude_from_data
				insertDataStatement.setObject(18, model.getValueAt(row, 12));//Obs
				db.update(insertDataStatement);
				return true;
			} else {
				if (errorCount == 0) {
					JOptionPane.showMessageDialog(null, "You must update your header information before you can submit data.\n"
						+ "Please select the \"Header > View/Update Header...\" menu item, enter the required information,\n"
						+ "then click the \"Submit update\" button at the bottom of the window.", 
						"Warning", JOptionPane.ERROR_MESSAGE);
					errorCount = errorCount + 1;
				} return false;
			}
		} catch (SQLException e) {
			while (e != null) {
				JOptionPane.showMessageDialog(null, "SQLException: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
				e = e.getNextException();
			} return false;
		} 
	} 

	protected PreparedStatement createCheckForDupsStatement(Connection connect) throws SQLException {
		if (checkForDupsStatement == null) {
			checkForDupsStatement = connect.prepareStatement("SELECT * from " + DATA_TABLE + " where"
				+ " Obs = ? and date = ? and revised = 0");// and UT = ?");
		} return checkForDupsStatement;
	}
	
	protected PreparedStatement createAddRevisedFlagStatement(Connection connect) throws SQLException {
		if (addRevisedFlagStatement == null) {
			addRevisedFlagStatement = connect.prepareStatement("UPDATE " + DATA_TABLE 
				+ " set revised = 1 where uid = ?");
		} return addRevisedFlagStatement;
	}

	protected PreparedStatement createInsertDataStatement(Connection connect) throws SQLException {
		if (insertDataStatement == null) {
			insertDataStatement = connect.prepareStatement("INSERT into " + DATA_TABLE + " SET date = ?,"
				+ " monthyr = ?, day = ?, see = ?, UT = ?, g = ?, s = ?, W = ?, ng = ?, sg = ?,"              
				+ " ns = ?, ss = ?, cg = ?, cs = ?, Obs = ?, Remarks = ?, revised = 0, exclude_from_index = ?,"
				+ " header_id = (SELECT id FROM sun_header WHERE obs = ? ORDER BY updated DESC LIMIT 1)"); 
		} return insertDataStatement;
	}
	
	protected PreparedStatement createCheckHeaderStatement(Connection connect) throws SQLException {
		if (checkHeaderStatement == null) {
			checkHeaderStatement = connect.prepareStatement("SELECT id FROM " + HEADER_TABLE + " WHERE obs = ?"); 
		} return checkHeaderStatement;
	}
	
	protected PreparedStatement createCountObsStatement(Connection connect) throws SQLException {
		if (countObsStatement == null) {
			countObsStatement = connect.prepareStatement("SELECT count(*) FROM " + DATA_TABLE + " WHERE obs = ?"
				+ " and monthyr = ? and revised = 0"); 
		} return countObsStatement;
	}

	public void updateHeader() {
		try {
			if (db == null) {
				db = new DBConnector(DATABASE);
			} createUpdateHeaderStatement(db.getConn());
			updateHeaderStatement.setObject(1, getFormattedMonYear(monthBox.getSelectedItem(), yearField.getText())); //month year
			updateHeaderStatement.setString(2, getObscode());
			updateHeaderStatement.setString(3, getObsName());
			updateHeaderStatement.setString(4, getAdd1());
			updateHeaderStatement.setString(5, getAdd2());
			updateHeaderStatement.setString(6, getCity());
			updateHeaderStatement.setString(7, getState_prov());
			updateHeaderStatement.setString(8, getZip());
			updateHeaderStatement.setString(9, getCountry());
			updateHeaderStatement.setString(10, getPhone());
			updateHeaderStatement.setString(11, getEmail());
			updateHeaderStatement.setString(12, getMethod());
			updateHeaderStatement.setString(13, getInst());
			updateHeaderStatement.setString(14, getAperture());
			updateHeaderStatement.setString(15, getFocallength());
			updateHeaderStatement.setString(16, getFocallengthType());
			updateHeaderStatement.setString(17, getEyepiece());
			updateHeaderStatement.setString(18, getMagnification());
			updateHeaderStatement.setString(19, getFilter());
			updateHeaderStatement.setString(20, getResolution());
			frame.setCursor(waitCursor);
			db.update(updateHeaderStatement);
			PreparedStatement ps = db.getConn().prepareStatement("UPDATE " + OBSERVER_TABLE + " SET SIDC_submitter = " 
				+ getSIDCsubmitter() + " where obs = ?");
			ps.setString(1, getObscode());
			db.update(ps);
			frame.setCursor(defaultCursor);
		} catch (SQLException e) {
			while (e != null) {
				JOptionPane.showMessageDialog(null, "SQLException: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
				e = e.getNextException();
			} 
		} finally {
			frame.setCursor(defaultCursor);
		}
	}

	protected PreparedStatement createUpdateHeaderStatement(Connection connect) throws SQLException {
		if (updateHeaderStatement == null) {
			updateHeaderStatement = connect.prepareStatement("INSERT into " + HEADER_TABLE + " SET "
				+ " monthyr = ?, Obs = ?, name = ?, add1 = ?, add2 = ?, city = ?, state_prov = ?, zip = ?, country = ?,"              
				+ " phone = ?, email = ?, method = ?, inst = ?, Aperture = ?, focal_length = ?, focal_length_type = ?,"
				+ " eyepiece = ?, magnification = ?, filter = ?, resolution = ?"); 
		} return updateHeaderStatement;
	}
	
	/**
	* This method checks to see if the observer used a CCD for their measurements and if so the observations
	* will be excluded from the Ra number calculation.
	**/
	
	public int getExcludeDataValue() {
		if (getInst().equals("SDO-HMI") || getMethod().equals("CCD")) {
			return 1;
		} else return 0;
	}
	
	public String getFormattedDate(String year, int monthIndex, Object day) {
		return (year + "-" + (monthIndex + 1) + "-" + day);
	}
	
	public String getFormattedMonYear(Object monthItem, String year) {
		return (monthItem + " " + year);
	}
	
	public String addLeadingZero(String num) {
		if (num.length() == 1) {
			return ("0" + num);
		} return num;
	}
	
//this method error checks the data entry after the Add button is clicked before it is added to the table.	
	public Boolean checkRecord() {
		if (!isInteger(yearField.getText())) {
			JOptionPane.showMessageDialog(null, "You must enter a year (eg: 2012)", "Warning", JOptionPane.ERROR_MESSAGE);
			yearField.requestFocusInWindow();
			return false;
		} else if (!isInteger(dayField.getText())) {
			JOptionPane.showMessageDialog(null, "You must enter a day of the month (1-31)", "Warning", JOptionPane.ERROR_MESSAGE);
			dayField.requestFocusInWindow();
			return false;
		} else if (!isInteger(hourField.getText())) {
			JOptionPane.showMessageDialog(null, "You must enter the hour of the day hour (00-23).", "Warning", JOptionPane.ERROR_MESSAGE);
			hourField.requestFocusInWindow();
			return false;
		} else if (!isInteger(minuteField.getText())) {
			JOptionPane.showMessageDialog(null, "You must enter the minutes (00-59).", "Warning", JOptionPane.ERROR_MESSAGE);
			minuteField.requestFocusInWindow();
			return false;
		} else if (seeingBox.getSelectedItem() == null ) {
			JOptionPane.showMessageDialog(null, "You must enter a value for seeing \n(E = excellent, G = good, F = fair, P = poor).",
			 	"Warning", JOptionPane.ERROR_MESSAGE);
			seeingBox.requestFocusInWindow();
			return false;
		} else if (!isInteger(groupsField.getText())) {
			JOptionPane.showMessageDialog(null, "You must enter the number of sunspot groups.", "Warning", JOptionPane.ERROR_MESSAGE);
			groupsField.requestFocusInWindow();
			return false;
		} else if (!isInteger(spotsField.getText())) {
			JOptionPane.showMessageDialog(null, "You must enter the number of sunspots.", "Warning", JOptionPane.ERROR_MESSAGE);
			spotsField.requestFocusInWindow();
			return false;
		} else return true;
	}

//This helper method tests to see if an input String value is an integer or notb (true = integer)
	
	public boolean isInteger(String input) {  
		try {  
			Integer.parseInt(input);  
			return true;  
		} catch( Exception e) {  
			return false;  
		}  
	}

// This method checks to see if the n and s groups & spots adds up to the total before it is submitted or saved	
// It also checks for blank fields and checks to be sure the day is reasonable.

	public Boolean checkData() {
		if (reportTable.getRowCount() == 0) {
			JOptionPane.showMessageDialog(null, "You have no observations in the table!",
		 		"No observatons!", JOptionPane.INFORMATION_MESSAGE);
			return false;
		} else {
			int row, col, ng, ns, sg, ss, cg, cs, g, s, w, wolfNumber;
			for (row = 0; row < reportTable.getRowCount(); row++) {
				for (col = 0; col < 6; col++) {
					if (checkForBlanks(row, col)) {
					} else return false;
					if (col != 1) {   //checks that everything but seeing is an integer
						if (!checkIfInteger(model.getValueAt(row, col).toString(), row, col)) {
							return false;
						}
					} if (col == 0) {  //checks for valid day
						if (!verifier.checkDayField(model.getValueAt(row, 0).toString(), monthBox.getSelectedItem() 
								+ "", yearField.getText())) {
						 	message += "\nPlease fix row " + (row + 1) + " and try uploading again.";
						 	JOptionPane.showMessageDialog(null, message, "Invalid Value - upload prevented", 
						 	                              JOptionPane.WARNING_MESSAGE);
							return false;
						}
					}
				}
				g = Integer.parseInt(model.getValueAt(row, 3).toString());
				s = Integer.parseInt(model.getValueAt(row, 4).toString());
				w = Integer.parseInt(model.getValueAt(row, 5).toString());
				wolfNumber = (10 * g) + s;
				if (wolfNumber != w) {
					model.setValueAt(wolfNumber, row, 5);
				}
				//these will first change blanks to zero then check for integers before the values are set
				if (model.getValueAt(row, 6).toString().equals("")) {
					ng = 0;
				} else {
					if (!checkIfInteger(model.getValueAt(row, 6).toString(), row, 6)) {
						return false;
					} ng = Integer.parseInt(model.getValueAt(row, 6).toString());
				} if (model.getValueAt(row, 7).toString().equals("")) {
					sg = 0;
				} else {
					if (!checkIfInteger(model.getValueAt(row, 7).toString(), row, 7)) {
						return false;
					} sg = Integer.parseInt(model.getValueAt(row, 7).toString());
				} if (model.getValueAt(row, 8).toString().equals("")) {
					ns = 0;
				} else {
					if (!checkIfInteger(model.getValueAt(row, 8).toString(), row, 8)) {
						return false;
					} ns = Integer.parseInt(model.getValueAt(row, 8).toString());
				} if (model.getValueAt(row, 9).toString().equals("")) {
					ss = 0;
				} else {
					if (!checkIfInteger(model.getValueAt(row, 9).toString(), row, 9)) {
						return false;
					} ss = Integer.parseInt(model.getValueAt(row, 9).toString());
				} if (model.getValueAt(row, 10).toString().equals("")) {
					cg = 0;
				} else {
					if (!checkIfInteger(model.getValueAt(row, 10).toString(), row, 10)) {
						return false;
					} cg = Integer.parseInt(model.getValueAt(row, 10).toString());
				} if (model.getValueAt(row, 11).toString().equals("")) {
					cs = 0;
				} else {
					if (!checkIfInteger(model.getValueAt(row, 11).toString(), row, 11)) {
						return false;
					} cs = Integer.parseInt(model.getValueAt(row, 11).toString());
				} if (g > s) {
					JOptionPane.showMessageDialog(null, "The number you entered for \"g\" in row " + (row + 1) 
					+ " cannot be larger than \"s\".\nPlease fix it.", "Warning", JOptionPane.ERROR_MESSAGE);
					reportTable.editCellAt(row, 3);
					return false;
				} if (cg > g) {
					JOptionPane.showMessageDialog(null, "The number you entered for \"cg\" in row " + (row + 1) 
						+ " cannot be larger than \"g\".\nPlease fix it.", "Warning", JOptionPane.ERROR_MESSAGE);
					reportTable.editCellAt(row, 10);
					return false;
				} if (cs > s) {
					JOptionPane.showMessageDialog(null, "The number you entered for \"cs\" in row " + (row + 1) 
						+ " cannot be larger than \"s\".\nPlease fix it.", "Warning", JOptionPane.ERROR_MESSAGE);
						reportTable.editCellAt(row, 11);
					return false;
				} if (g == 0 && s > 0) {
					JOptionPane.showMessageDialog(null, "The number you entered for \"g\" in row " + (row + 1) 
					+ "\ncannot be zero if there are some spots visible.\nPlease fix it.", "Warning", JOptionPane.ERROR_MESSAGE);
					reportTable.editCellAt(row, 3);
					return false;
				} if (ng == 0 && ns > 0) {
					JOptionPane.showMessageDialog(null, "The number you entered for \"ng\" in row " + (row + 1) 
					+ "\ncannot be zero if there are some spots visible in the same hemisphere.\nPlease fix it.", "Warning", JOptionPane.ERROR_MESSAGE);
					reportTable.editCellAt(row, 6);
					return false;
				} if (sg == 0 && ss > 0) {
					JOptionPane.showMessageDialog(null, "The number you entered for \"sg\" in row " + (row + 1) 
					+ "\ncannot be zero if there are some spots visible in the same hemisphere.\nPlease fix it.", "Warning", JOptionPane.ERROR_MESSAGE);
					reportTable.editCellAt(row, 7);
					return false;
				} if (cg == 0 && cs > 0) {
					JOptionPane.showMessageDialog(null, "The number you entered for \"cg\" in row " + (row + 1) 
					+ "\ncannot be zero if there are some spots visible in the central area.\nPlease fix it.", "Warning", JOptionPane.ERROR_MESSAGE);
					reportTable.editCellAt(row, 10);
					return false;
				} if ((ng + sg) != g && (ng + sg) != 0) {
					JOptionPane.showMessageDialog(null, "The numbers you entered for \"ng\" and \"sg\" in row " + (row + 1) 
						+ " do not add up to \"g\".\nPlease fix them.", "Warning", JOptionPane.ERROR_MESSAGE);
					reportTable.editCellAt(row, 6);
					return false;
				} else if ((ns + ss) != s && (ns + ss) != 0) {
					JOptionPane.showMessageDialog(null, "The numbers you entered for \"ns\"  and \"ss\" in row " + (row + 1) 
						+ " do not add up to \"s\".\nPlease fix them.", "Warning", JOptionPane.ERROR_MESSAGE);
					reportTable.editCellAt(row, 8);
					return false;
				}
			} return true;
		}
	}
	
	public Boolean checkIfInteger(String entry, int row, int col) {
		if (!isInteger(model.getValueAt(row, col).toString())) {
			JOptionPane.showMessageDialog(null, "The value you entered for \"" + model.getColumnName(col) 
				+ "\" in row " + (row + 1) + " is not an integer!\nPlease fix it.",
			 	"Warning", JOptionPane.ERROR_MESSAGE);
			return false;
		} else return true;
	}
	
	
	public Boolean validateEntry(String entry, int minLength, int maxLength, String allowed) {
		String charactersAllowed;
		if (allowed.equals("numsOnly")) {
			charactersAllowed = "0123456789";
		} else if (allowed.equals("numsPlus")) {
			charactersAllowed = "0123456789.-()+ ";
		} else if (allowed.equals("lettersOnly")){
			charactersAllowed = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-.&' "; 
		} else if (allowed.equals("numsAndLetters")){
			charactersAllowed = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-.&' ";
		} else charactersAllowed = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%&.,*()_-+=?<>/ "; 
		if ((entry.length() < minLength) || (entry.length() > maxLength))
			return false;
		char[] array = entry.toLowerCase().toCharArray();
		for(int i = 0; i < array.length; i++) {
			if(charactersAllowed.indexOf(array[i]) < 0)
				return false;
        } return true;
    }

	
	public Boolean checkForBlanks(int row, int col) {
		if (model.getValueAt(row, col).toString().equals("")) {
			JOptionPane.showMessageDialog(null, "You must enter a value for \"" + model.getColumnName(col) + "\" in row " + (row + 1),
			 	"Warning", JOptionPane.ERROR_MESSAGE);
			return false;
		} return true;
	}

	/**
	* This utility class contains the formula for converting the integer
	* part of a Julian Date into a calendar date. The formula comes from
	* Allen's Astrophysical Quantities, 4th ed. Page 668.
	**/
	
	public int calendarToJD (int y, int m, int d, String ut) {
//		System.out.println("y = " + y + ", m = " + m + ", d = " + d + ", ut = " + ut);
		int jdInt = (1461 * (y + 4800 + (m - 14)/12))/4 + (367 * (m - 2 - 12 * ((m - 14)/12)))/12 
			- (3 * ((y + 4900 + (m - 14)/12)/100))/4 + d - 32075;
		int mins = Integer.parseInt(ut.substring(2,4));
		int hrs = Integer.parseInt(ut.substring(0,2));
		double fractionOfDay = (mins/60.0 + hrs)/24.0;
		double wholeJD = (jdInt + fractionOfDay);
		//Subtract 0.5 days because JD starts at noon.
		wholeJD = wholeJD - 0.5;
//		System.out.println("hrs = " + hrs + ", mins = " + mins + ", fractionOfDay = " + fractionOfDay + ", wholeJD = " + wholeJD);
		int jd = (int) Math.round(wholeJD);
		return jd;
	}

	public void printExportList(String list) {
		PrintWriter pw = null;
		try {
			pw = new PrintWriter(new FileOutputStream(getDefaultPath() + "output.txt"));
			pw.println(list);
		} catch(FileNotFoundException e) {
		} catch(IOException e) {
		} finally {
			if (pw != null) {
				pw.flush();
				pw.close();
			}
		} JOptionPane.showMessageDialog(null, "The exported list is in " + getDefaultPath() + "output.txt", 
			"List Exported", JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	* Returns the default path to the logfile. For a Mac
	* this would be /user/Documents/ and for a Pc it will
	* be C:\Windows\
	*
	* @param 	filename	the name of the logfile
	* @return	the path and filename to the logfile
	*/
	
	public String getDefaultPath() {
		String os = System.getProperty("os.name");
		if (os.substring(0,3).equals("Mac")) {
			return (System.getProperty("user.home") + File.separatorChar + DEFAULT_MAC_FOLDER + File.separatorChar);	//for a Mac
		} else return (System.getProperty("user.home") + File.separatorChar);	//for everything else
	}
	/**
	* Gets user preferences from the .ini file and stores the values
	*/

	public Boolean getUserDefaults(String file) {
		String fileName = (getDefaultPath() + file);
		try {
			File fileObject = new File(fileName);
			if (fileObject.exists() && fileObject.canRead()) {
				BufferedReader br = new BufferedReader(new FileReader(fileName));
				setObsName(br.readLine());
				setAdd1(br.readLine());
				setAdd2(br.readLine());
				setCity(br.readLine());
				setState_prov(br.readLine());
				setZip(br.readLine());
				setCountry(br.readLine());
				setPhone(br.readLine());
				setEmail(br.readLine());
				setMethod(br.readLine());
				setInst(br.readLine());
				setAperture(br.readLine());
				setFocallength(br.readLine());
				setEyepiece(br.readLine());
				setMagnification(br.readLine());
				setFilter(br.readLine());
				setFocallengthType(br.readLine());
				setSIDCsubmitter(Integer.parseInt(br.readLine()));
				setDefaultDirectory(br.readLine());
				setUn(br.readLine());
				setDefaultFilename(br.readLine());
				setResolution(br.readLine());
				br.close();
				return true;
			} else {
				return false;
			}
		} catch (FileNotFoundException e) {
		} catch (IOException e) {
		} catch (Exception e) {
		} return false;
	}

	/**
	* Sets user preferences
	*/

	public void setUserDefaults() {
		PrintWriter pw = null;
		try {
			pw = new PrintWriter(new FileOutputStream(getDefaultPath() + USER_PREFERENCES_FILE));
			pw.println(getObsName());
			pw.println(getAdd1());
			pw.println(getAdd2());
			pw.println(getCity());
			pw.println(getState_prov());
			pw.println(getZip());
			pw.println(getCountry());
			pw.println(getPhone());
			pw.println(getEmail());
			pw.println(getMethod());
			pw.println(getInst());
			pw.println(getAperture());
			pw.println(getFocallength());
			pw.println(getEyepiece());
			pw.println(getMagnification());
			pw.println(getFilter());
			pw.println(getFocallengthType());
			pw.println(getSIDCsubmitter());
			pw.println(getDefaultDirectory());
			pw.println(getUn());
			pw.println(getDefaultFilename());
			pw.println(getResolution());
		} catch(FileNotFoundException e) {
		} catch(IOException e) {
		} finally {
			if (pw != null) {
				pw.flush();
				pw.close();
			}
		}
	}
	
	public void setCountLabel(int count) {
		String countString = "";
		if (count == 0) {
			countString = "";
		} else countString = count + "";
		countLabel.setText("Observation count: " + countString);
	}

//Setters and Getters go here...

	public void setLogfile(String newLogfile) { logfile = newLogfile; }
	public void setObscode(String newObscode) { obscode = newObscode; }
	public void setObsName(String newObsName) { obsName = newObsName; }
	public void setAdd1(String newAdd1) { add1 = newAdd1; }
	public void setAdd2(String newAdd2) { add2 = newAdd2; }
	public void setCity(String newCity) { city = newCity; }
	public void setState_prov(String newState_prov) { state_prov = newState_prov;}
	public void setZip(String newZip) { zip = newZip; }
	public void setCountry(String newCountry) { country = newCountry; }
	public void setPhone(String newPhone) { phone = newPhone; }
	public void setEmail(String newEmail) { email = newEmail; }
	public void setSIDCsubmitter(int newSIDCsubmitter) { sidcSubmitter = newSIDCsubmitter; }
	public void setMethod(String newMethod) { method = newMethod; }
	public void setInst(String newInst) { inst = newInst; }
	public void setAperture(String newAperture) { aperture = newAperture; }
	public void setResolution(String newResolution) { resolution = newResolution; }
	public void setFocallength(String newFocallength) { focallength = newFocallength; }
	public void setFocallengthType(String newFocallengthType) { focallengthType = newFocallengthType; }
	public void setEyepiece(String newEyepiece) { eyepiece = newEyepiece; }
	public void setMagnification(String newMagnification) { magnification = newMagnification; }
	public void setFilter(String newFilter) { filter = newFilter; }
	public void setCgcsUsed(Boolean newCgcs) { cgcs = newCgcs; }
	public void setDefaultDirectory(String newDefaultDirectory) { defaultDirectory = newDefaultDirectory; }
	public void setUn(String newUn) { un = newUn; }
	public void setDataAdded(Boolean newDataAdded) { dataAdded = newDataAdded; }
	public void setDefaultFilename(String newDefaultFilename) { defaultFilename = newDefaultFilename; }


	public String getLogfile() { return logfile; }
	public String getObscode() { return obscode; }
	public String getObsName() { return obsName; }
	public String getAdd1() { return add1; }
	public String getAdd2() { return add2; }
	public String getCity() { return city; }
	public String getState_prov() { return state_prov;}
	public String getZip() { return zip; }
	public String getCountry() { return country; }
	public String getPhone() { return phone; }
	public String getEmail() { return email; }
	public int getSIDCsubmitter() { return sidcSubmitter; }
	public String getInst() { return inst; }
	public String getMethod() { return method; }
	public String getAperture() { return aperture; }
	public String getResolution() { return resolution; }
	public String getFocallength() { return focallength; }
	public String getFocallengthType() { return focallengthType; }
	public String getEyepiece() { return eyepiece; }
	public String getMagnification() { return magnification; }
	public String getFilter() { return filter; }
	public Boolean getCgcsUsed() { return cgcs; }
	public String getDefaultDirectory() { return defaultDirectory; }
	public String getUn() { return un; }
	public Boolean getDataAdded() { return dataAdded; }
	public String getDefaultFilename() { return defaultFilename; }
	public String getDataTable() { return DATA_TABLE; }
	public String getDatabase() { return DATABASE; }
                                                       
	/**
	* Creates various GUIs
	*/
	
	private static void createAndShowGUI() {
		frame = new JFrame("SunEntry - Data Entry Program for Sunspots " + VERSION + VERSION_DATE);
		frame.getContentPane().setLayout(new BorderLayout());
		frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		SunEntry mainGUI = new SunEntry();
		mainGUI.setOpaque(true); 
		frame.setContentPane(mainGUI);
		frame.addWindowListener(mainGUI);
		frame.pack();
		mainGUI.dayField.requestFocusInWindow();
		frame.setVisible(true);
	}

	/**
	* The main method!
	*/
	
	public static void main(String[] args) {
		javax.swing.SwingUtilities.invokeLater(new Runnable() {
    		public void run() {
        		createAndShowGUI(); 
    		}
		});
	}
	
//This class verifies data as it is entered and the tab button is used to get to the next field.	
	
	class MyVerifier extends InputVerifier implements ActionListener {
		Calendar today = Calendar.getInstance();

		public boolean shouldYieldFocus(JComponent input) {
			boolean inputOK = verify(input);
			if (inputOK) {
				return true;
			} 
		 	message += "\nPlease try again.";
		 	JOptionPane.showMessageDialog(null, message, "Invalid Value", 
		 	                              JOptionPane.WARNING_MESSAGE);
		 	input.setInputVerifier(this); //Reinstall the input verifier.
		 	return false;
		}
        //This method checks input, but should cause no side effects.
        public boolean verify(JComponent input) {
            return checkField(input);
        }

		protected boolean checkField(JComponent input) {
			if (input == yearField) {
				return checkYearField(yearField.getText());
			} else if (input == monthBox) {
				return checkMonthBox(monthBox.getSelectedIndex(), monthBox.getSelectedItem() + "", yearField.getText());
			} else if (input == dayField) {
				return checkDayField(dayField.getText(), monthBox.getSelectedItem() + "", yearField.getText());
			} else if (input == hourField) {
				return checkHourField(hourField.getText());
			} else if (input == minuteField) {
				return checkMinuteField(minuteField.getText());
			} else if (input == groupsField) {
				return checkGroupsField(groupsField.getText(), spotsField.getText());
			} else if (input == spotsField) {
				return checkSpotsField(groupsField.getText(), spotsField.getText());
			} else {
				return true; //shouldn't happen
			}
		}
    
		protected boolean checkYearField(String year) {
			boolean wasValid = true;
			if (!validateEntry(year, 4, 4, "numsOnly") && !year.equals("")) {
				message = "Use a four-digit year (e.g. 2011)";
				wasValid = false;
			} else if (!year.equals("")) {
				if (Integer.parseInt(year) > today.get(today.YEAR)) {
					message = "The year you entered is in the future!";
					wasValid = false;
				}
			} return wasValid;
		}

		protected boolean checkMonthBox(int monthInt, String monthStr, String year) {
			boolean wasValid = true;
			if (monthInt > today.get(today.MONTH) && Integer.parseInt(year) == today.get(today.YEAR)) {
				message = (monthStr + " " + year + " is in the future!\n"
					+ "If you are trying to enter data from the past,\n"
					+ "select the year first, then the month.");
				yearField.requestFocusInWindow();
				wasValid = false;
			} return wasValid;
		}

		protected boolean checkDayField(String day, String month, String year) {
			boolean wasValid = true;
			if (!validateEntry(day, 1, 2, "numsOnly") && !day.equals("")) {
				message = "Enter a 2-digit date (00-31).";
				wasValid = false;
			} else if (!day.equals("")) {
				if (Integer.parseInt(day) > 30 
					&& (month.equals("Apr") 
					|| month.equals("Jun") 
					|| month.equals("Sep") 
					|| month.equals("Nov"))) {
					message = "There are only 30 days in this month!";
					wasValid = false;
				} else if (Integer.parseInt(day) > 29 && month.equals("February")) {
					message = "February only has 28 days (unless it is a leap year)!";
					wasValid = false;
				} else if (Integer.parseInt(day) > 31) {
					message = "There are only 31 days in this month!";
					wasValid = false;
				} else if (Integer.parseInt(day) > (today.get(today.DAY_OF_MONTH) + 1) 
						&& monthBox.getSelectedIndex() == today.get(today.MONTH)
						&& Integer.parseInt(year) == today.get(today.YEAR)) {
					message = (year + " " + month + " " + day + " is in the future!");
					wasValid = false;
				} 
			} dayField.setText(addLeadingZero(day));
			return wasValid;
		}
    
		protected boolean checkHourField(String hour) {
			boolean wasValid = true;
			if (!validateEntry(hour, 1, 2, "numsOnly") && !hour.equals("")) {
				message = "Enter a 2-digit hour (00-23 U.T.).";
				wasValid = false;
			} else if (!hour.equals("")) {
				if (Integer.parseInt(hour) > 23) {
					message = "Recheck the hour (should be 00-23 U.T.)";
					wasValid = false;
				}
			} hourField.setText(addLeadingZero(hour)); 
			return wasValid;
		}
   
		protected boolean checkMinuteField(String minutes) {
			boolean wasValid = true;
			if (!validateEntry(minutes, 1, 2, "numsOnly") && !minutes.equals("")) {
				message = "Enter a 2-digit minute (00-59).";
				wasValid = false;
			} else if (!minutes.equals("")) {
				if (Integer.parseInt(minutes) > 59) {
					message = "Recheck the minutes (should be 00-59)";
					wasValid = false;
				}
			} minuteField.setText(addLeadingZero(minuteField.getText()));
			return wasValid;
		}

		protected boolean checkGroupsField(String groups, String spots) {
			boolean wasValid = true;
			if (!validateEntry(groups, 1, 2, "numsOnly") && !groups.equals("")) {
				wasValid = false;
				message = "The number of groups must be an integer less than 100!";
				return wasValid;
			} if (!groups.equals("")) {
				if (Integer.parseInt(groups) > 20) {
					int n = JOptionPane.showConfirmDialog(null, groups + " seems like too many groups!\n"
						+ "Are you sure that this is what you want to report?",
			 			"Warning!", JOptionPane.YES_NO_OPTION);
					if (n == JOptionPane.NO_OPTION) {
						wasValid = false;
						message = "";
					} else {
						wasValid = true;
						message = "";
					} 
				} return wasValid;
			} if (!spots.equals("") && !groups.equals("")) {
				int s = Integer.parseInt(spots);
				int g = Integer.parseInt(groups);
				int w = (10 * g) + s;
				wolfField.setText(w + "");
				addButton.setEnabled(true);
				wasValid = true;
			} return wasValid;
		}
		
		protected boolean checkSpotsField(String groups, String spots) {
			boolean wasValid = true;
			if (!validateEntry(spots, 1, 3, "numsOnly") && !spots.equals("")) {
				wasValid = false;
				message = "The number of sunspots must be an integer less than 1000!";	
				return wasValid;
			} else if (!spots.equals("") && !groups.equals("")) {
				int s = Integer.parseInt(spots);
				int g = Integer.parseInt(groups);
				if (s < g) {
					wasValid = false;
					message = "You can't have more groups than spots!";
					return wasValid;
				} if (g == 0 && s > 0) {
					wasValid = false;
					message = "You must have at least one group if there are some spots!";
					groupsField.requestFocusInWindow();
					return wasValid;
				} else {
					int w = (10 * g) + s;
					wolfField.setText(w + "");
					addButton.setEnabled(true);
					wasValid = true;
				} return wasValid;
			} return wasValid;
		}

		public void actionPerformed(ActionEvent e) {
			JTextField source = (JTextField)e.getSource();
			shouldYieldFocus(source); //ignore return value
			source.selectAll();
		}
	}

	class MyKeyListener extends KeyAdapter {
		public void keyPressed(KeyEvent evt) {
			if (evt.getKeyChar() == '1') {
				seeingBox.setSelectedItem("P");
			} if (evt.getKeyChar() == '2') {
				seeingBox.setSelectedItem("P");
			} if (evt.getKeyChar() == '3') {
				seeingBox.setSelectedItem("F");
			} if (evt.getKeyChar() == '4') {
				seeingBox.setSelectedItem("G");
			} if (evt.getKeyChar() == '5') {
				seeingBox.setSelectedItem("E");
			}
		}
	}
}	
