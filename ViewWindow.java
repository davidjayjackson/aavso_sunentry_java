package AAVSOtools;

/**
* ViewWindow.java creates a GUI which displays the results of a query
*
* @author Sara J. Beck
* @version 05/04/12
*/

import java.awt.*;
import java.awt.event.*;
import java.awt.font.*;
import java.sql.*;
import javax.swing.*;
import java.util.*;

public class ViewWindow extends JDialog implements ActionListener, FocusListener, KeyListener { 

	private static final int WIDTH = 950;
	private static final int HEIGHT = 650;

//	private static final String DATABASE = "solar";  //test
//	private static final String DATA_TABLE = "solar.sun_data";
	
	public JButton findButton = new JButton();
	private JButton closeButton = new JButton();

	private JTextField yearField;
	private JComboBox monthBox;
	
//	private String [] yearOptions = {"2014","2013","2012","2011","2010","2009","2008","2007","2006","2005","2004","2003","2002","2001","2000"};
	private String [] monthOptions = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
	
	private JTable viewTable = new JTable(4,14); //rows, cols
	private DataFileTableModel model;
	private Calendar today = Calendar.getInstance();
	
	private PreparedStatement findObsStatement;

	private SunEntry se;
	private DBConnector db;

	public ViewWindow (Frame frame, SunEntry sunEntry, DBConnector data) {
		super(frame, "View Archived Data", true);
		se = sunEntry;
		db = data;
		setSize(WIDTH, HEIGHT);
		Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
		setLocation((int) (dim.getWidth() / 3), (int) (dim.getHeight() / 3));

		Container cp = getContentPane();
		cp.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		cp.setLayout(new BorderLayout()); //this seems to be important!
		GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.BOTH;
		c.insets = new Insets(0,10,0,10);
		
		JPanel labelPanel = new JPanel(new GridBagLayout());
		labelPanel.add(new JLabel("Check the Solar database for your observations."), new GBC(0,0,1,5).setWeight(100,0));

		JPanel findPanel = new JPanel(new GridBagLayout());
		findPanel.add(new JLabel("Year:"), new GBC(0,1,1,1).setWeight(100,0).setInsets(0,0,0,1));
		yearField = new JTextField();
		findPanel.add(setupField(yearField, 5, today.get(today.YEAR)), new GBC(1,1,1,1).setWeight(100,0));
		findPanel.add(new JLabel("Month:"), new GBC(2,1,1,1).setWeight(100,0).setInsets(0,0,0,1));
		monthBox = new JComboBox(monthOptions);
		findPanel.add(setupComboBox(monthBox, getMonth(today.get(today.MONTH) + 1)), new GBC(3,1,1,1).setWeight(100,0));
		findPanel.add(setupButton(findButton, "Find my observations", true, true), new GBC(4,1,1,1).setWeight(100,0));

		JPanel reportPanel = new JPanel(new GridBagLayout());
		JScrollPane scrollPane = new JScrollPane(setupTable(viewTable));
		scrollPane.getViewport().setView(viewTable);
		reportPanel.add(scrollPane, new GBC(0,0,3,3).setWeight(100,0)
			.setInsets(5,3,5,3).setFill(GBC.BOTH));

		JPanel buttonPanel = new JPanel(new GridBagLayout());
		buttonPanel.add(setupButton(closeButton, "Close window", true, false), new GBC(0,0,1,5)
			.setWeight(100,0).setAnchor(GBC.EAST));

		JPanel windowPanel = new JPanel(new GridBagLayout());
		windowPanel.add(labelPanel, new GBC(0,0,1,1).setWeight(100,0)
			.setInsets(5,1,5,1).setAnchor(GBC.NORTH));
		windowPanel.add(findPanel, new GBC(0,4,1,1).setWeight(100,0)
			.setInsets(5,1,5,1));
		windowPanel.add(reportPanel, new GBC(0,5,10,3).setWeight(100,0)
			.setInsets(5,1,5,1).setFill(GBC.BOTH));
		windowPanel.add(buttonPanel, new GBC(0,8,1,1).setWeight(100,0)
			.setInsets(5,1,5,1));
		//Set tab order	
		Vector<Component> finderOrder = new Vector<Component>(3);
		finderOrder.add(findButton);
		finderOrder.add(monthBox);
		finderOrder.add(yearField);

		FocusPolicy newPolicy = new FocusPolicy(finderOrder);
		setFocusTraversalPolicy(newPolicy);
		cp.add(windowPanel);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setVisible(true);
	}
	
	/**
	* Set up JButtons
	*
	* @param	jb		JButton
	* @param	label	The button label
	* @param	icon	The button icon
	* @return	jb
	*/

	public JButton setupButton(JButton jb, String label, Boolean bool, Boolean sel) {
		jb.addActionListener(this);
		jb.setMnemonic(KeyEvent.VK_ENTER);
		jb.addFocusListener(this);
		jb.addKeyListener(this);
		jb.setText(label);
		jb.setEnabled(bool);
		jb.setSelected(sel);
		return jb;
	}

	/**
	* Set up JTextField
	*
	* @param	jtf		JTextField
	* @param	size	The text field size
	* @return	jtf
	*/

	public JTextField setupField(JTextField jtf, int size, int yr) {
		jtf.setColumns(size);
		jtf.setText(yr + "");
		jtf.setBackground(Color.WHITE);
		jtf.addFocusListener(this);
		jtf.addKeyListener(this);
		return jtf;
	}

	/**
	* Set up JComboBoxes
	*
	* @param	jc				JComboBox
	* @param	selectedItem	the selected item
	* @return	jc
	*/

	public JComboBox setupComboBox(JComboBox jc, String selectedItem) {
		jc.addActionListener(this);
		jc.addFocusListener(this);
		jc.setSelectedItem(selectedItem);
		return jc;
	}
	
	public String getMonth(int month) {
		String monthString;
		switch (month) {
			case 1:  monthString = "Jan"; break;
			case 2:  monthString = "Feb"; break;
			case 3:  monthString = "Mar"; break;
			case 4:  monthString = "Apr"; break;
			case 5:  monthString = "May"; break;
			case 6:  monthString = "Jun"; break;
			case 7:  monthString = "Jul"; break;
			case 8:  monthString = "Aug"; break;
			case 9:  monthString = "Sep"; break;
			case 10: monthString = "Oct"; break;
			case 11: monthString = "Nov"; break;
			case 12: monthString = "Dec"; break;
			default: monthString = "Invalid month"; break;
		} return monthString;
	}

	public JTable setupTable(JTable table) {
		model = new DataFileTableModel(true) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false; //every cell non-editable
			}
		};
		table.setModel(model);
		table.setAutoCreateRowSorter(true);
		table.getColumnModel().getColumn(0).setPreferredWidth(60);    //monthyr
		table.getColumnModel().getColumn(1).setPreferredWidth(30);    //day
		table.getColumnModel().getColumn(2).setPreferredWidth(30);   //see
		table.getColumnModel().getColumn(3).setPreferredWidth(40);   //UT
		table.getColumnModel().getColumn(4).setPreferredWidth(30);   //g
		table.getColumnModel().getColumn(5).setPreferredWidth(30);   //s
		table.getColumnModel().getColumn(6).setPreferredWidth(40);   //W
		table.getColumnModel().getColumn(7).setPreferredWidth(30);   //ng
		table.getColumnModel().getColumn(8).setPreferredWidth(30);   //sg
		table.getColumnModel().getColumn(9).setPreferredWidth(30);    //ns
		table.getColumnModel().getColumn(10).setPreferredWidth(30);   //ss
		table.getColumnModel().getColumn(11).setPreferredWidth(30);   //cg
		table.getColumnModel().getColumn(12).setPreferredWidth(30);   //cs
		table.getColumnModel().getColumn(13).setPreferredWidth(40);   //Obs
		table.getColumnModel().getColumn(14).setPreferredWidth(200); //Remarks
		table.getColumnModel().getColumn(15).setPreferredWidth(150); //submitted
		return table;
	}

	public void actionPerformed( ActionEvent ae ) {
		if (ae.getSource() == closeButton) {
			dispose();
		} else if (ae.getSource() == findButton) {
			clearAllData();
			findObservations();
		}
	}
	
	public void findObservations() {
		String monyr = se.getFormattedMonYear(monthBox.getSelectedItem() + "", yearField.getText());
		ResultSet rs;
		try {
			if (db == null) {
				db = new DBConnector(se.getDatabase());
			} createFindObsStatement(db.getConn());
			findObsStatement.setString(1, se.getObscode()); //obs
			findObsStatement.setString(2, monyr); //monthyr
			rs = db.query(findObsStatement);
			if (!rs.first()) {
				JOptionPane.showMessageDialog(null, "Our records show that you do not "
					+ "have any\nobservations in the database for " + monyr + ".\nIf you think "
					+ "there is a problem, please contact\nthe Solar Section chairman (solar.aavso@gmail.com)\nor Sara "
					+ "(sara@aavso.org) and let us know\nwhich of your observations are missing.", "No data found", 
					JOptionPane.INFORMATION_MESSAGE);
			} else {
				rs.beforeFirst();
				int row = 0;
				while (rs.next()) {
					Vector<String> viewdata = new Vector<String>();
					viewdata.addElement(rs.getString(1));  //monthyr
					viewdata.addElement(rs.getString(2));  //day
					viewdata.addElement(rs.getString(3)); //see
					viewdata.addElement(rs.getString(4)); //UT
					viewdata.addElement(rs.getString(5)); //g
					viewdata.addElement(rs.getString(6)); //s
					viewdata.addElement(rs.getString(7)); //W
					viewdata.addElement(rs.getString(8)); //ng
					viewdata.addElement(rs.getString(9)); //sg
					viewdata.addElement(rs.getString(10)); //ns
					viewdata.addElement(rs.getString(11)); //ss
					viewdata.addElement(rs.getString(12)); //cg
					viewdata.addElement(rs.getString(13)); //cs
					viewdata.addElement(rs.getString(14)); //Obs
					viewdata.addElement(rs.getString(15));//Remarks
					viewdata.addElement(rs.getString(16));//submitted
					model.insertRow(row,viewdata);
					row = row + 1;
				} model.fireTableDataChanged();
			}
		} catch (SQLException e) {
			while (e != null) {
				JOptionPane.showMessageDialog(null, "SQLException: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
				e = e.getNextException();
			} 
		} finally {
		}
	}
	
	protected PreparedStatement createFindObsStatement(Connection connect) throws SQLException {
		if (findObsStatement == null) {
			findObsStatement = connect.prepareStatement("SELECT monthyr, day, see, UT, g, s, W, ng, sg, ns, ss, cg, cs, Obs, Remarks, "
				+ "submitted FROM " + se.getDataTable() + " WHERE obs = ? and monthyr = ? and revised = 0 order by day"); 
		} return findObsStatement;
	}
	
	public void clearAllData() {
		while (model.getRowCount() > 0) {
			model.removeRow(model.getRowCount() - 1);
		} model.fireTableDataChanged();
	}
	

	public void focusGained(FocusEvent fe) {}
	public void focusLost(FocusEvent fe) {}
	
	/**
	* This is where all the key pressed actions are defined
	*
	* @param ke     KeyEvent triggered by certain key strokes (i.e. typing a carriage return)
	*/
	
	public void keyPressed(KeyEvent ke) {
		if (ke.getKeyCode() == KeyEvent.VK_ENTER && findButton.isSelected()) {
			findButton.doClick();
		}
	}

	public void keyTyped(KeyEvent ke) {}
	public void keyReleased(KeyEvent ke) {}
}