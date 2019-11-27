package GoApp.UserInterface.Attributes;

import GoApp.UserInterface.MainTabs;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class Attributes extends Tab {

	public Attributes() {
		
		super(MainTabs.TAB_ATTRIBUTES, getTabContent());
	}
	
	public static Node getTabContent() {
		
		HBox devices = new DeviceBox();
		HBox caseTypes = new CaseTypeBox();
//		HBox categories = new CategoriesBox();
		
		VBox.setMargin(devices, new Insets(0, 0, 15, 0));


		VBox vbox = new VBox();
		vbox.setPadding(new Insets(20));
		vbox.getChildren().add(devices);
		vbox.getChildren().add(caseTypes);
		
		return vbox;
	}
	
	
}
