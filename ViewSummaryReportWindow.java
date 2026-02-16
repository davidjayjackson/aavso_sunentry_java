package AAVSOtools;

/**
* ViewSummaryReportWindow.java creates a GUI which displays the results of a query
*
* @author Sara J. Beck
* @version 11/15/13
*/

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import java.util.*;

public class ViewSummaryReportWindow extends JDialog implements ActionListener, FocusListener, KeyListener { 

	private static final int WIDTH = 570;
	private static final int HEIGHT = 570;

	public JButton findButton = new JButton();
	private JButton closeButton = new JButton();
	public JButton exportButton = new JButton();

	private int totalReportCount;
	private int totalObsCount;

	private JTable viewTable = new JTable(25,2); //rows, cols
	private SummaryTableModel model;

	private Calendar today = Calendar.getInstance();
	
	private PreparedStatement findSumStatement;

	private SunEntry se;
	private DBConnector db;

	public ViewSummaryReportWindow (Frame frame, SunEntry sunEntry, DBConnector data) {
		super(frame, "Summary", true);
		se = sunEntry;
		db = data;
		setModalityType(Dialog.ModalityType.MODELESS);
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
		labelPanel.add(new JLabel("Get a summary of all your reports in the database."), new GBC(0,0,1,5).setWeight(100,0));

		JPanel findPanel = new JPanel(new GridBagLayout());
//		findPanel.add(new JLabel("Year:"), new GBC(0,1,1,1).setWeight(100,0).setInsets(0,0,0,1));
//		yearBox = new JComboBox(yearOptions);
//		findPanel.add(setupComboBox(yearBox, defaultYear), new GBC(1,1,1,1).setWeight(100,0));
//		findPanel.add(new JLabel("Month:"), new GBC(2,1,1,1).setWeight(100,0).setInsets(0,0,0,1));
//		monthBox = new JComboBox(monthOptions);
//		findPanel.add(setupComboBox(monthBox, defaultMonth), new GBC(3,1,1,1).setWeight(100,0));
		findPanel.add(setupButton(findButton, "Find", true, true), new GBC(4,1,1,1).setWeight(100,0));

		JPanel reportPanel = new JPanel(new GridBagLayout());
		JScrollPane scrollPane = new JScrollPane(setupTable(viewTable));
		scrollPane.getViewport().setView(viewTable);
		reportPanel.add(scrollPane, new GBC(0,0,3,3).setWeight(100,0)
			.setInsets(5,3,5,3));//.setFill(GBC.BOTH));

		JPanel buttonPanel = new JPanel(new GridBagLayout());
		buttonPanel.add(setupButton(exportButton, "Export list", false, false), new GBC(0,0,1,5)
			.setWeight(100,0).setAnchor(GBC.EAST));
		buttonPanel.add(setupButton(closeButton, "Close window", true, false), new GBC(1,0,1,5)
			.setWeight(100,0).setAnchor(GBC.EAST));

		JPanel windowPanel = new JPanel(new GridBagLayout());
		windowPanel.add(labelPanel, new GBC(0,0,1,1).setWeight(100,0)
			.setInsets(5,1,5,1).setAnchor(GBC.NORTH));
		windowPanel.add(findPanel, new GBC(0,4,1,1).setWeight(100,0)
			.setInsets(5,1,5,1));//.setAnchor(GBC.NORTH));
		windowPanel.add(reportPanel, new GBC(0,5,10,3).setWeight(100,0)
			.setInsets(5,1,5,1).setFill(GBC.BOTH));
		windowPanel.add(buttonPanel, new GBC(0,8,1,1).setWeight(100,0)
			.setInsets(5,1,5,1));//.setAnchor(GBC.NORTH));
		//Set tab order	
		Vector<Component> finderOrder = new Vector<Component>(3);
		finderOrder.add(findButton);
//		finderOrder.add(monthBox);
//		finderOrder.add(yearBox);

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

	public JTable setupTable(JTable table) {
		model = new SummaryTableModel() {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false; //every cell non-editable
			}
		};
		table.setModel(model);
		table.setAutoCreateRowSorter(true);
		table.getColumnModel().getColumn(0).setPreferredWidth(5);    //monthyr
		table.getColumnModel().getColumn(1).setPreferredWidth(5);    //count
		return table;
	}

	public void actionPerformed(ActionEvent ae) {
		if (ae.getSource() == closeButton) {
			dispose();
		} else if (ae.getSource() == findButton) {
			clearAllData();
			if (findObservations()) {
				exportButton.setEnabled(true);
			} else exportButton.setEnabled(false);
		} else if (ae.getSource() == exportButton) {
			String str = (model.getValueAt(0, 0) + "\t" + model.getValueAt(0, 1));
			for (int i = 1; i < totalReportCount; i++) {
				str = str + "\n" + (model.getValueAt(i, 0) + "\t" + model.getValueAt(i, 1));
			} se.printExportList(str);
		}
	}
	
	public Boolean findObservations() {
		ResultSet rs;
		try {
			if (db == null) {
				db = new DBConnector(se.getDatabase());
			} createFindSumStatement(db.getConn());
			findSumStatement.setString(1, se.getObscode()); //solar initials
			rs = db.query(findSumStatement);
			if (!rs.first()) {
				JOptionPane.showMessageDialog(null, "Our records show that there are no \n"
					+ " observations in the database for you.\nIf you think "
					+ "there is a problem, please contact\nSara "
					+ "(sara@aavso.org) and let her know\nwhat happened.", "No data found", 
					JOptionPane.INFORMATION_MESSAGE);
			} else {
				rs.beforeFirst();
				int row = 0;
				int obscount = 0;
				while (rs.next()) {
					String c = rs.getString(2);
					Vector<String> viewdata = new Vector<String>();
					viewdata.addElement(rs.getString(1));  //monthyr
					viewdata.addElement(c);  //count
					model.insertRow(row,viewdata);
					obscount = obscount + Integer.parseInt(c);
					row = row + 1;
				} totalReportCount = row;
				Vector<String> total = new Vector<String>();
				total.addElement("     TOTAL REPORTS:" + "  " + row);
				total.addElement("     TOTAL OBSERVATIONS:" + "  " + obscount);
				model.insertRow(row, total);
				model.fireTableDataChanged();
				return true;
			}
		} catch (SQLException e) {
			while (e != null) {
				JOptionPane.showMessageDialog(null, "SQLException: " + e.getMessage(), "Warning", JOptionPane.ERROR_MESSAGE);
				e = e.getNextException();
			} 
		} finally {
		} return false;
	}
	
	protected PreparedStatement createFindSumStatement(Connection connect) throws SQLException {
		if (findSumStatement == null) {
			findSumStatement = connect.prepareStatement("SELECT monthyr, count(*) as c "
				+ "FROM " + se.getDataTable() + " WHERE obs = ? and revised = 0 group by monthyr order by date DESC"); 
		} return findSumStatement;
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
