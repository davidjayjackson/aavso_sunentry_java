package AAVSOtools;

//Hyperlink.java

/**
* This was written by Rajasekaran Vinoth and found 
* on the website: http://www.devx.com/tips/Tip/12997
*/

import javax.swing.*;
import javax.swing.event.*;
import java.io.*;

public class Hyperlink extends JFrame {
	public Hyperlink(String url, String title) throws Exception {
		JEditorPane pane = new JEditorPane(url);
		pane.setEditable(false);
		final JEditorPane finalpane = pane;
		pane.addHyperlinkListener(new HyperlinkListener() {
			public void hyperlinkUpdate(HyperlinkEvent r) {
				try {
					if (r.getEventType() == HyperlinkEvent.EventType.ACTIVATED)
						finalpane.setPage(r.getURL());
				} catch(Exception e) {}
			}
		});
		setContentPane(new JScrollPane(pane));
		setSize(700,400);
		setVisible(true);
		setTitle(title);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
}