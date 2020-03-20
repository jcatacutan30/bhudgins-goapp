package GoApp.UserInterface;

import GoApp.Nodes;
import GoApp.UserInterface.About.About;
import GoApp.UserInterface.Deletion.Deletion;
import GoApp.UserInterface.Devices.Devices;
import GoApp.UserInterface.Generation.GenerationTab;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class MainTabs extends TabPane {
	
	public static final String TAB_GENERATE = "Generate";
	public static final String TAB_DEVICES = "Devices";
	public static final String TAB_CASE_TYPES = "Case Types";
	public static final String TAB_DELETE = "Delete";
	public static final String TAB_ABOUT = "About";

	public MainTabs() {
		
        Nodes.setId(this);
        setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
        tabMinWidthProperty().bind(widthProperty().divide(4).subtract(20));
        
        getTabs().add(new GenerationTab());
        getTabs().add(new Devices());
        getTabs().add(new Deletion());
        getTabs().add(new About());
	}

	public void lockTab(String string) {
		
		for (Tab tab : getTabs()) {
			if (!tab.getText().equals(string))
				tab.setDisable(true);
		}
	}
	
	public void unlockTabs() {

		for (Tab tab : getTabs())
			tab.setDisable(false);
	}
}
