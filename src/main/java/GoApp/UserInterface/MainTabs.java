package GoApp.UserInterface;

import java.util.ArrayList;
import java.util.List;

import GoApp.Nodes;
import GoApp.UserInterface.About.AboutTab;
import GoApp.UserInterface.Deletion.Deletion;
import GoApp.UserInterface.Devices.Devices;
import GoApp.UserInterface.ExtraAttributes.ExtraAttributesTab;
import GoApp.UserInterface.Generation.GenerationTab;
import javafx.application.Platform;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class MainTabs extends TabPane {
	
	private List<AbstractMainTab> mainTabs = new ArrayList<>();

	public MainTabs() {
		
        Nodes.setId(this);
        setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
        
        mainTabs.add(new GenerationTab());
        mainTabs.add(new Devices());
        mainTabs.add(new ExtraAttributesTab());
        mainTabs.add(new Deletion());
        mainTabs.add(new AboutTab());
        
        GoApp.onUiLoad.add(new Runnable() {
			public void run() { setup(); }});
	}
	
	void setup() {
		
		if (!Platform.isFxApplicationThread()) {
			Platform.runLater(new Runnable() {
				public void run() { setup(); }});
			return;
		}
		
		for (AbstractMainTab tab : mainTabs)
			getTabs().add(tab);

        tabMinWidthProperty().bind(widthProperty()
        		.divide(getTabs().size()).subtract(20));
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
