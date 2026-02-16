package AAVSOtools;

/**
* HeaderWindow.java creates a GUI which allow the user to enter
* contact and equipment information.
*
* @author Sara J. Beck
* @version 03/18/11
*/

import java.awt.*;
import java.awt.event.*;
import java.awt.font.*;
import javax.swing.*;
import java.util.*;

public class HeaderWindow extends JDialog implements ActionListener, FocusListener, KeyListener { 

	private static final int WIDTH = 850;
	private static final int HEIGHT = 400;
	
	public JButton updateButton = new JButton();
	private JButton cancelButton = new JButton();

	private JRadioButton fl_mm = new JRadioButton();
	private JRadioButton fl_diameter = new JRadioButton();
	private JRadioButton dummyButton = new JRadioButton();
	private ButtonGroup buttonGroup = new ButtonGroup();
	
	private JTextField obsField = new JTextField();
	private JTextField nameField = new JTextField();
	private JTextField add1Field = new JTextField();
	private JTextField add2Field = new JTextField();
	private JTextField cityField = new JTextField();
	private JTextField state_provField = new JTextField();
	private JTextField zipField = new JTextField();
	private JTextField countryField = new JTextField();
	private JTextField phoneField = new JTextField();
	private JTextField emailField = new JTextField();
	private JTextField filterField = new JTextField();
	private JTextField apertureField = new JTextField();
	private JTextField resolutionField = new JTextField();
	private JTextField eyepieceField = new JTextField();
	private JTextField magnificationField = new JTextField();
	private JTextField focallengthField = new JTextField();
	
	private JCheckBox submitsToSIDC = new JCheckBox();
	
//	private JPanel formPanel;
	
	private JLabel [] reqLabel = new JLabel[9];
	
	private JComboBox methodBox;
	private JComboBox instBox;
	
	private String [] methodOptions = {"","direct","projection","CCD"};
	private String [] instOptions = {"","reflector","refractor","SCT","SCT/Maksutov","SDO-HMI"};

	private SunEntry se;

	public HeaderWindow (Frame frame, SunEntry sunEntry) {
		super(frame, "Header Information", true);
		se = sunEntry;
		setSize(WIDTH, HEIGHT);
		Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
		setLocation(0, (int) (dim.getHeight()/3));
		Container cp = getContentPane();
		cp.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		cp.setLayout(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.HORIZONTAL;
      	c.insets = new Insets(0,10,0,10);

		JPanel formPanel = new JPanel(new GridBagLayout());
//first column
		formPanel.add(new JLabel("Name:"), new GBC(0,0,1,1).setWeight(100,0)
			.setInsets(0,0,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(nameField, 20, se.getObsName(), "Firstname Lastname (required field)", true), new GBC(1,0,5,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Address 1:"), new GBC(0,1,1,1).setWeight(100,0)
			.setInsets(0,0,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(add1Field, 20, se.getAdd1(), "Street address", true), new GBC(1,1,5,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Address 2:"), new GBC(0,2,1,1).setWeight(100,0)
			.setInsets(0,0,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(add2Field, 20, se.getAdd2(), "(second line of address if needed)", true), new GBC(1,2,5,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("City:"), new GBC(0,3,1,1).setWeight(100,0)
			.setInsets(0,0,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(cityField, 20, se.getCity(), "City", true), new GBC(1,3,5,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("State/Prov:"), new GBC(0,4,1,1).setWeight(100,0)
			.setInsets(0,0,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(state_provField, 15, se.getState_prov(), "State, Province or County", true), new GBC(1,4,1,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Zip/Postcode:"), new GBC(2,4,1,1).setWeight(100,0)
			.setInsets(0,0,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(zipField, 5, se.getZip(), "Zip or Postcode", true), new GBC(4,4,2,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Country:"), new GBC(0,5,1,1).setWeight(100,0)
			.setInsets(0,0,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(countryField, 20, se.getCountry(), "Country", true), new GBC(1,5,5,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Telephone:"), new GBC(0,6,1,1).setWeight(100,0)
			.setInsets(0,0,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(phoneField, 20, se.getPhone(), "Telephone number", true), new GBC(1,6,5,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Email:"), new GBC(0,7,1,1).setWeight(100,0)
			.setInsets(0,0,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(emailField, 20, se.getEmail(), "Email address", true), new GBC(1,7,5,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Check box if you submit data to the SIDC:"), new GBC(0,8,5,1).setWeight(100,0)
			.setInsets(0,0,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupCheckBox(submitsToSIDC, se.getSIDCsubmitter()), new GBC(5,8,1,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
//second column
		formPanel.add(new JLabel("Observer Code:"), new GBC(7,0,1,1).setWeight(100,0)
			.setInsets(0,5,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(obsField, 3, se.getObscode(), "Your solar observing code\n"
			+ "(this may or may not be the same as your AAVSO observing code)", false), new GBC(8,0,1,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Method:"), new GBC(7,1,1,1).setWeight(100,0)
			.setInsets(0,5,0,1).setAnchor(GBC.EAST));
		methodBox = new JComboBox(methodOptions);
		formPanel.add(setupComboBox(methodBox, se.getMethod()), new GBC(8,1,2,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Instrument:"), new GBC(7,2,1,1).setWeight(100,0)
			.setInsets(0,5,0,1).setAnchor(GBC.EAST));
		instBox = new JComboBox(instOptions);
		formPanel.add(setupComboBox(instBox, se.getInst()), new GBC(8,2,2,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Resolution:"), new GBC(7,3,1,1).setWeight(100,0)
			.setInsets(0,5,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(resolutionField, 3, se.getResolution(), "Resolution", true), new GBC(8,3,2,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Aperture (mm):"), new GBC(7,4,1,1).setWeight(100,0)
			.setInsets(0,5,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(apertureField, 3, se.getAperture(), "Aperture", true), new GBC(8,4,2,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Eyepiece (mm):"), new GBC(7,5,1,1).setWeight(100,0)
			.setInsets(0,5,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(eyepieceField, 3, se.getEyepiece(), "Eyepiece", true), new GBC(8,5,2,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Magnification (X):"), new GBC(7,6,1,1).setWeight(100,0)
			.setInsets(0,5,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(magnificationField, 3, se.getMagnification(), "Magnification", true), new GBC(8,6,2,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Focal length:"), new GBC(7,7,1,1).setWeight(100,0)
			.setInsets(0,5,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(focallengthField, 3, se.getFocallength(), "Focal length", true), new GBC(8,7,2,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(new JLabel("Focal length type:"), new GBC(7,8,1,1).setWeight(100,0)
			.setInsets(0,5,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupRadioButton(fl_mm, "MM (milimeters)", buttonGroup), new GBC(8,8,1,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		formPanel.add(setupRadioButton(fl_diameter, "D (diameter)", buttonGroup), new GBC(9,8,1,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));
		if (se.getFocallengthType() != null) {
		 	if (se.getFocallengthType().equals("MM")) {
		 		fl_mm.setSelected(true);
		 	} else if (se.getFocallengthType().equals("D")) {
		 		fl_diameter.setSelected(true);
		 	} else dummyButton.setSelected(true);
		}
		formPanel.add(new JLabel("Filter:"), new GBC(7,9,1,1).setWeight(100,0)
			.setInsets(0,5,0,1).setAnchor(GBC.EAST));
		formPanel.add(setupField(filterField, 3, se.getFilter(), "Filter", true), new GBC(8,9,2,1)
			.setWeight(100,0).setAnchor(GBC.EAST).setFill(GBC.HORIZONTAL));	

//This sets the asterisks for the required fields based on if the method is CCD or not.


	    for (int i = 0; i < 9; i++) {
	    	reqLabel[i] = new JLabel(setReqSymbol(i));
	    } 
	    
		formPanel.add(reqLabel[0], new GBC(6,0,1,1).setWeight(100,0));  //name
		formPanel.add(reqLabel[1], new GBC(10,0,1,1).setWeight(100,0)); //obs
		formPanel.add(reqLabel[2], new GBC(10,1,1,1).setWeight(100,0)); //method
		formPanel.add(reqLabel[3], new GBC(10,2,1,1).setWeight(100,0)); //instrument
		formPanel.add(reqLabel[4], new GBC(10,3,1,1).setWeight(100,0)); //resolution
		formPanel.add(reqLabel[5], new GBC(10,4,1,1).setWeight(100,0)); //aperture
		formPanel.add(reqLabel[6], new GBC(10,6,1,1).setWeight(100,0)); //magnification
		formPanel.add(reqLabel[7], new GBC(10,7,1,1).setWeight(100,0)); //focal length
		formPanel.add(reqLabel[8], new GBC(10,8,1,1).setWeight(100,0)); //fl type

		JPanel buttonPanel = new JPanel(new GridBagLayout());
		buttonPanel.add(setupButton(updateButton, "   Submit update   ", true), new GBC(2,0,1,1)
			.setWeight(100,0).setAnchor(GBC.EAST));//.setFill(GBC.HORIZONTAL));
		updateButton.setSelected(true);
		buttonPanel.add(setupButton(cancelButton, "Close without saving", true), new GBC(3,0,1,1)
			.setWeight(100,0).setAnchor(GBC.WEST));//.setFill(GBC.HORIZONTAL));

		JPanel windowPanel = new JPanel(new GridBagLayout());
		windowPanel.add(new JLabel("All information with an \"*\" is REQUIRED."), new GBC(0,0,1,1).setWeight(100,0));
		windowPanel.add(formPanel, new GBC(0,1,1,1).setWeight(100,0)
			.setInsets(5,1,5,1).setFill(GBC.HORIZONTAL).setAnchor(GBC.NORTH));
		windowPanel.add(buttonPanel, new GBC(0,2,1,1).setWeight(100,0)
			.setInsets(5,1,5,1).setFill(GBC.HORIZONTAL).setAnchor(GBC.NORTH));

		//Set tab order	
		Vector<Component> headerOrder = new Vector<Component>(19);
		headerOrder.add(nameField);
		headerOrder.add(add1Field);
		headerOrder.add(add2Field);
		headerOrder.add(cityField);
		headerOrder.add(state_provField);
		headerOrder.add(zipField);
		headerOrder.add(countryField);
		headerOrder.add(phoneField);
		headerOrder.add(emailField);
		headerOrder.add(methodBox);
		headerOrder.add(instBox);
		headerOrder.add(resolutionField);
		headerOrder.add(apertureField);
		headerOrder.add(eyepieceField);
		headerOrder.add(magnificationField);
		headerOrder.add(focallengthField);
		headerOrder.add(filterField);
		headerOrder.add(updateButton);
		headerOrder.add(cancelButton);
		FocusPolicy newPolicy = new FocusPolicy(headerOrder);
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
	* Set up JRadioButton (initially not enabled)
	*
	* @param	rb		JRadioButton
	* @param	label	The button label
	* @param	bg		The button group
	* @return	rb
	*/
	
	public JRadioButton setupRadioButton(JRadioButton rb, String label, ButtonGroup bg) {
		rb.setText(label);
		rb.addActionListener(this);
		rb.setEnabled(true);
		bg.add(rb);
		return rb;
	}

	
	/**
	* Set up JCheckBoxes
	*
	* @param	jcb		JCheckBox
	* @param	label	The checkbox label
	* @return	jcb
	*/
	
	public JCheckBox setupCheckBox(JCheckBox jcb, int value) {
		jcb.addActionListener(this);
		jcb.addFocusListener(this);
		if (value == 1) {
			jcb.setSelected(true);
		} else jcb.setSelected(false);
		return jcb;
	}
	
	public JTextField setupField(JTextField jtf, int size, String text, String toolTipText, Boolean bool) {
		jtf.setColumns(size);
		jtf.setEditable(bool);
		if (text != null && !text.isEmpty() && !text.trim().isEmpty()) {
			jtf.setText(text);
		} else jtf.setText("");
		jtf.setToolTipText(toolTipText);
		jtf.setBackground(Color.WHITE);
		jtf.addFocusListener(this);
		return jtf;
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
		jc.setSelectedItem(selectedItem);
		return jc;
	}

	public void actionPerformed( ActionEvent ae ) {
		if (ae.getSource() == cancelButton) {
			dispose();
		} if (ae.getSource() == updateButton) {
			updateHeader();
		}
	}
	
	public void updateHeader() {
		if (fieldCheckOK()) {
			se.setObsName(nameField.getText());
			se.setAdd1(add1Field.getText());
			se.setAdd2(add2Field.getText());
			se.setCity(cityField.getText());
			se.setState_prov(state_provField.getText());
			se.setZip(zipField.getText());
			se.setCountry(countryField.getText());
			se.setPhone(phoneField.getText());
			se.setEmail(emailField.getText());
			if (submitsToSIDC.isSelected()) {
				se.setSIDCsubmitter(1);
			} else se.setSIDCsubmitter(0);
			se.setMethod(methodBox.getSelectedItem() + "");
			se.setInst(instBox.getSelectedItem() + "");
			se.setResolution(resolutionField.getText());
			se.setAperture(apertureField.getText());
			se.setEyepiece(eyepieceField.getText());
			se.setMagnification(magnificationField.getText());
			se.setFocallength(focallengthField.getText());
			if (fl_diameter.isSelected()) {
				se.setFocallengthType("D");
			} else se.setFocallengthType("MM");
			se.setFilter(filterField.getText());
			se.setUserDefaults();
			se.updateHeader();
			dispose();
		}
	}
	
	public Boolean fieldCheckOK() {
		if (nameField.getText().equals("") || nameField.getText().equals("null")) {
			JOptionPane.showMessageDialog(null, "You must enter your name.", 
				"Warning", JOptionPane.ERROR_MESSAGE);
			nameField.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(nameField.getText(), 1, 30, "lettersOnly")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid name with 30 characters or less.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			nameField.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(add1Field.getText(), 0, 30, "all")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid address with 30 characters or less.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			add1Field.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(add2Field.getText(), 0, 30, "all")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid address with 30 characters or less.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			add2Field.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(cityField.getText(), 0, 30, "lettersOnly")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid city with 30 characters or less.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			cityField.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(state_provField.getText(), 0, 30, "lettersOnly")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid state or province with 30 characters or less.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			state_provField.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(zipField.getText(), 0, 30, "numsAndLetters")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid post code with 30 characters or less.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			zipField.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(countryField.getText(), 0, 30, "lettersOnly")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid country with 30 characters or less.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			countryField.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(phoneField.getText(), 0, 30, "numsPlus")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid phone number with 30 characters or less.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			phoneField.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(emailField.getText(), 0, 40, "all")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid email address with 40 characters or less.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			emailField.requestFocusInWindow();
			return false;
		} if ((methodBox.getSelectedItem() + "").equals("") || methodBox.getSelectedItem() == null) {
			JOptionPane.showMessageDialog(null, "You must choose one of the methods in the drop down list.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			return false;
		} if ((instBox.getSelectedItem() + "").equals("") || instBox.getSelectedItem() == null) {
			JOptionPane.showMessageDialog(null, "You must choose one of the instruments in the drop down list.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			return false;
			} if ((resolutionField.getText().equals("") || resolutionField.getText().equals("null")) 
				&& reqLabel[4].getText().equals("*")) {
			JOptionPane.showMessageDialog(null, "You must enter the resolution of your image.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			resolutionField.requestFocusInWindow();
			return false;
		} if ((!se.validateEntry(resolutionField.getText(), 1, 4, "numsPlus")) && reqLabel[4].getText().equals("*")) {
			JOptionPane.showMessageDialog(null, "You must enter the resolution of your image in arc seconds\n"
				+ "Do not include the units, as arc sec is assumed.\n(1 to 4 digits allowed)",
				"Warning", JOptionPane.ERROR_MESSAGE);
			resolutionField.requestFocusInWindow();
			return false;
		} if ((apertureField.getText().equals("") || apertureField.getText().equals("null")) && reqLabel[5].getText().equals("*")) {
			JOptionPane.showMessageDialog(null, "You must enter the aperture of your telescope (in millimeters).",
				"Warning", JOptionPane.ERROR_MESSAGE);
			apertureField.requestFocusInWindow();
			return false;
		} if ((!se.validateEntry(apertureField.getText(), 1, 4, "numsPlus")) && reqLabel[5].getText().equals("*")) {
			JOptionPane.showMessageDialog(null, "You must enter the aperture of your telescope in millimeters\n"
				+ "Do not include the units, as millimeters is assumed.\n(1 to 4 digits allowed)",
				"Warning", JOptionPane.ERROR_MESSAGE);
			apertureField.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(eyepieceField.getText(), 0, 4, "numsPlus")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid number for the eyepiece focal length of your telescope\n"
				+ "Do not include the units, as millimeters is assumed.\n(up to 4 digits allowed)",
				"Warning", JOptionPane.ERROR_MESSAGE);
			eyepieceField.requestFocusInWindow();
			return false;
		} if ((magnificationField.getText().equals("") || magnificationField.getText().equals("null")) 
				&& reqLabel[6].getText().equals("*")) {
			JOptionPane.showMessageDialog(null, "You must enter the magnification of your instrument.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			magnificationField.requestFocusInWindow();
			return false;
		} if ((!se.validateEntry(magnificationField.getText(), 1, 4, "numsPlus")) 
			&& reqLabel[6].getText().equals("*")) {
			JOptionPane.showMessageDialog(null, "You must enter the magnification of your system\n"
				+ "Just enter the number value. You don't need an \"X\" after it.\n"
				+ "(1 to 4 digits allowed)",
				"Warning", JOptionPane.ERROR_MESSAGE);
			magnificationField.requestFocusInWindow();
			return false;
		} if ((focallengthField.getText().equals("") || focallengthField.getText().equals("null")) 
			&& reqLabel[7].getText().equals("*")) {
			JOptionPane.showMessageDialog(null, "You must enter the focal length of your instrument\n"
				+ "and choose the units from the options \"MM\" or \"D\"",
				"Warning", JOptionPane.ERROR_MESSAGE);
			focallengthField.requestFocusInWindow();
			return false;
		} if ((!se.validateEntry(focallengthField.getText(), 2, 4, "numsPlus")) 
			&& reqLabel[7].getText().equals("*")) {
			JOptionPane.showMessageDialog(null, "You must enter the focal length of your system\n"
				+ "Just enter the number value, then select the units below.\n"
				+ "(2 to 4 digits allowed)",
				"Warning", JOptionPane.ERROR_MESSAGE);
			focallengthField.requestFocusInWindow();
			return false;
		} if (!se.validateEntry(filterField.getText(), 0, 30, "all")) {
			JOptionPane.showMessageDialog(null, "Please enter a valid filter type\n"
				+ "Your entry must be less than 30 characters long.",
				"Warning", JOptionPane.ERROR_MESSAGE);
			focallengthField.requestFocusInWindow();
			return false;
		} return true;
	}

	public void focusGained(FocusEvent fe) {
		if (fe.getSource() == updateButton) {
			updateButton.setSelected(true);
		} else if (fe.getSource() == cancelButton) {
			cancelButton.setSelected(true);
		}
	}

	public void focusLost(FocusEvent fe) {
		if (fe.getSource() == methodBox) {
			for (int i = 0; i < 9; i++) {
				reqLabel[i].setText(setReqSymbol(i));
			} 
		} 
	}

	/**
	* This method sets the asterisks for the "required" fields based on
	* the method of observation selected.
	*/

	public String setReqSymbol(int i) {
		if ((methodBox.getSelectedItem() + "").equals("CCD") && i <= 4) {
			return "*";
		} else if ((methodBox.getSelectedItem() + "").equals("CCD")) {
			return "";
		} else if (!(methodBox.getSelectedItem() + "").equals("CCD") && i == 4) {
			return "";
		} else return "*";
	}
	
	/**
	* This is where all the key pressed actions are defined
	*
	* @param ke     KeyEvent triggered by certain key strokes (i.e. typing a carriage return)
	*/
	
	public void keyPressed(KeyEvent ke) {
		if (ke.getKeyCode() == KeyEvent.VK_ENTER && updateButton.isSelected()) {
			updateButton.doClick();
		} if (ke.getKeyCode() == KeyEvent.VK_ENTER && cancelButton.isSelected()) {
				cancelButton.doClick();
		}
	}

	public void keyTyped(KeyEvent ke) {}
	public void keyReleased(KeyEvent ke) {}
}