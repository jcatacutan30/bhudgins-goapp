package GoApp.UserInterface.Images;

import GoApp.UserInterface.MainTabs;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.layout.VBox;

public class ImagesTab extends Tab {

	public ImagesTab() {
		
		super(MainTabs.TAB_IMAGES, getContentPane());
		
	}
	
	private static Node getContentPane() {

		VBox vbox = new VBox();
		vbox.setPadding(new Insets(20));
		
		Label label = new Label("Generated File:");
		vbox.getChildren().add(label);
		
		Button chooseFile = new ChooseFileButton();
		vbox.getChildren().add(chooseFile);
		
		return vbox;
	}
}
