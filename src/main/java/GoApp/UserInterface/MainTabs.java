package GoApp.UserInterface;

import GoApp.Nodes;
import GoApp.UserInterface.About.About;
import GoApp.UserInterface.Attributes.Attributes;
import GoApp.UserInterface.Deletion.Deletion;
import GoApp.UserInterface.Generation.GenerationTab;
import GoApp.UserInterface.Images.ImagesTab;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class MainTabs extends TabPane {
	
	public static final String TAB_GENERATE = "Generate";
	public static final String TAB_IMAGES = "Images";
	public static final String TAB_ATTRIBUTES = "Attributes";
	public static final String TAB_DELETE = "Delete";
	public static final String TAB_ABOUT = "About";

	public MainTabs() {
		
        Nodes.setId(this);
        setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
        tabMinWidthProperty().bind(widthProperty().divide(5).subtract(20));
        
        getTabs().add(new GenerationTab());
        getTabs().add(new ImagesTab());
        getTabs().add(new Attributes());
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
