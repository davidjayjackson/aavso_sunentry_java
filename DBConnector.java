package AAVSOtools;

import java.sql.*;
import java.io.*;
import java.util.*;
import javax.swing.*;

/**
   Class to create a connection to the database.  Stores the url of 
   the database and the username to connect to.
*/
public class DBConnector {
    // variables contained - not initialized
	private final static int MAX_CONN_TIME = 15 * 1000;
	private String url;
	private Connection conn;


    /**
       Constructor creates a connection to the database.  Url and username 
       specified within this constructor.
       @throws SQLException
     */

    public DBConnector(String database) {//throws SQLException {
		int retries = 3;
		url = "jdbc:mysql://db.aavso.org:3306/" + database; //this should be port 3307 so people from the outside w/o VPN can get in.
		while (getConn() == null && retries > 0) {
			Properties props = new Properties();
			props.put("user", "solarobs");
			props.put("password", "TheSunIsBright!");
			props.put("connectTimeout", MAX_CONN_TIME + "");
			try {
			//add keep alive here
				Class.forName("com.mysql.jdbc.Driver").newInstance(); 
				setConn(DriverManager.getConnection(url, props));
			} catch (SQLException sqlex) {
				JOptionPane.showMessageDialog(null, "Cannot connect to Database. \n\n" + sqlex, 
					"Warning", JOptionPane.ERROR_MESSAGE);
			} catch (Exception e) {
				JOptionPane.showMessageDialog(null, "Database connection problem. \n\n" + e, 
					"Warning", JOptionPane.ERROR_MESSAGE);
			}
			retries--;
		}
	}

    /**
       Closes the connection to the database.
    */
    public void disconnect () throws SQLException {
		getConn().close();
    }

    /**
       Executes a query action upon the database.
       @param queryText the text of the query to be run
       @return the set of results produced by the query 
       @throws SQLException
    */

    public ResultSet query (PreparedStatement queryStatement) throws SQLException {
//		System.out.println("QUERY: " + queryStatement);
		ResultSet results = queryStatement.executeQuery();
		return results;
    }  

	public void update (PreparedStatement updateStatement) throws SQLException {
//		System.out.println("UPDATE: " + updateStatement);
		updateStatement.executeUpdate();
	}
	
	public void setConn(Connection newConn) {
		conn = newConn;
	}
	
	public Connection getConn() {
		return conn;
	}
	

}
