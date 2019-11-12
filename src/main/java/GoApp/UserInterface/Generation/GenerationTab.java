package GoApp.UserInterface.Generation;

import GoApp.UserInterface.MainTabs;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class GenerationTab extends Tab {

	public GenerationTab() {
		
		super(MainTabs.TAB_GENERATE, getContentPane());
		
	}
	
	private static Node getContentPane() {

		BorderPane pane = new BorderPane();

		pane.setPadding(new Insets(20));
		
		Node lineupsPane = getLineupsPane();
		HBox.setHgrow(lineupsPane, Priority.SOMETIMES);
		
		Node devicesPane = getDevicesPane();
		HBox.setHgrow(devicesPane, Priority.SOMETIMES);
		
		HBox hbox = new HBox();
		
		hbox.getChildren().add(lineupsPane);
		hbox.getChildren().add(devicesPane);
		
		pane.setCenter(hbox);
		pane.setBottom(getActionsPane());
		
		return pane;
	}
	
	private static Node getActionsPane() {

		HBox hbox = new HBox();
		hbox.setPadding(new Insets(10, 0, 0, 0));
		hbox.setAlignment(Pos.CENTER_LEFT);
		
		ProgressBar progressBar = new ProgressBar(1);
		progressBar.setId("generation_ProgressBar");
		progressBar.setMaxWidth(Double.MAX_VALUE);
		HBox.setHgrow(progressBar, Priority.ALWAYS);
		
		Button generateButton = new GenerateButton();
		HBox.setMargin(generateButton, new Insets(0, 0, 0, 10));
		HBox.setHgrow(generateButton, Priority.NEVER);

		hbox.getChildren().add(progressBar);
		hbox.getChildren().add(generateButton);
		
		return hbox;
	}

	private static Node getDevicesPane() {
		
		VBox vbox = new VBox();
		vbox.setPadding(new Insets(0, 0, 0, 10));
		
		DeviceSearchTextField search = new DeviceSearchTextField();
		VBox.setMargin(search, new Insets(0, 0, 10, 0));
		vbox.getChildren().add(search);
		
		DeviceListView devices = new DeviceListView();
		vbox.getChildren().add(devices);
		
		return vbox;
	}
	
	
	private static Node getLineupsPane() {
		
		VBox vbox = new VBox();
		
		LineupSearchTextField search = new LineupSearchTextField();
		VBox.setMargin(search, new Insets(0, 0, 10, 0));
		vbox.getChildren().add(search);
		
		LineupListView lineups = new LineupListView();
		vbox.getChildren().add(lineups);
		
		return vbox;
	}
}
