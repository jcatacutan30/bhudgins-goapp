package GoApp.UserInterface.Deletion;

import GoApp.UserInterface.AbstractMainTab;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class Deletion extends AbstractMainTab {
	
	public Node getContentPane() {
		
		BorderPane pane = new BorderPane();
		pane.setPadding(new Insets(10));
		
		Label lbl = new Label("Pending Development");
		BorderPane.setAlignment(lbl, Pos.CENTER);
		pane.setCenter(lbl);
		
//		TextArea txtArea = new TextArea();
//		pane.setCenter(txtArea);
//		BorderPane.setMargin(txtArea, new Insets(0, 0, 10, 0));
//		
//		Button deleteButton = new Button("Delete");
//		pane.setBottom(deleteButton);
		
		return pane;
	}
	
	@Override
	public void onTabInit() {
		/* Does nothing on display */
	}

	@Override
	public void onTabDisplay() throws Exception {
		/* Does nothing on display */
	}

	@Override
	public String getLabel() {
		return "Delete";
	}
}