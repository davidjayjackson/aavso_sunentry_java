package AAVSOtools;

import javax.swing.table.*;

public class SummaryTableModel extends DefaultTableModel {

    public SummaryTableModel() {
		addColumn("Month/Year");
		addColumn("# of obs.");
	}

//	@override
	public boolean isCellEditable (int row,int cols) {
		return false;                                                                              
	}
}

