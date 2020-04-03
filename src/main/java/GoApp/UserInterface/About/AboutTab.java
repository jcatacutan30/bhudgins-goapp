package GoApp.UserInterface.About;

import GoApp.Configuration;
import GoApp.Setup;
import GoApp.UserInterface.AbstractMainTab;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class AboutTab extends AbstractMainTab {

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
		return "About GoApp";
	}
	
	@Override
	public Node getContentPane() {
		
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
