package GoApp.UserInterface.Deletion;

import GoApp.UserInterface.MainTabs;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;

public class Deletion extends Tab {

	public Deletion() {
		
		super(MainTabs.TAB_DELETE, getTabContent());
	}
	
	public static Node getTabContent() {
		
		BorderPane pane = new BorderPane();
		pane.setPadding(new Insets(20));
		
		Button deleteButton = new Button("Delete");
		pane.setBottom(deleteButton);
		
		return pane;
	}
}