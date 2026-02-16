package AAVSOtools;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.lang.Integer;
import java.net.*;
import java.sql.*;
import java.text.*;
import java.util.*;


public class DataFileTableModel extends DefaultTableModel {

    public DataFileTableModel(Boolean ts) {
		if (ts) {
			addColumn("Monthyr");
		}
		addColumn("Day");
		addColumn("see");
		addColumn("UT");
		addColumn("g");
		addColumn("s");
		addColumn("W");
		addColumn("ng");
		addColumn("sg");
		addColumn("ns");
		addColumn("ss");
		addColumn("cg");
		addColumn("cs");
		addColumn("Obs.");
		addColumn("Remarks");
		if (ts) {
			addColumn("submitted");
		}
	}

//	@override
	public boolean isCellEditable (int row,int cols) {
		if(cols == 5 || cols == 12) {
			return false;
		} return true;                                                                                    
	}
}

