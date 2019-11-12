package GoApp.UserInterface.About;

import GoApp.Configuration;
import GoApp.Setup;
import GoApp.UserInterface.MainTabs;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.layout.VBox;

public class About extends Tab {

	public About() {
		
		super(MainTabs.TAB_ABOUT, getTabContent());
	}
	
	public static Node getTabContent() {
		
		VBox pane = new VBox();
		pane.setPadding(new Insets(20));
		
		Insets controlsPadding = new Insets(5);
		
		Label applicationVersion = new Label(Setup.APPLICATION_NAME + " " + Configuration.getString("application.version"));
		applicationVersion.setPadding(controlsPadding);
		pane.getChildren().add(applicationVersion);
		
		Label javaVersion = new Label("Java " + System.getProperty("java.version"));
		javaVersion.setPadding(controlsPadding);
		pane.getChildren().add(javaVersion);
		
		Label javaFxVersion = new Label("Java FX " + System.getProperty("javafx.version"));
		javaFxVersion.setPadding(controlsPadding);
		pane.getChildren().add(javaFxVersion);
		
		
		return pane;
	}

}
