package GoApp.UserInterface.Generation;

import java.util.ArrayList;
import java.util.Collection;

import GoApp.Nodes;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.UserInterface.AbstractMainTab;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.Identity;
import JLog2.JLog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class GenerationTab extends AbstractMainTab {

	public static final String TAB_NAME = "Generate";
	
	@Override
	public String getLabel() {
		return TAB_NAME;
	}
	
	@Override
	public void onTabInit() {
	
		try {
			Case.collection.getAll();
			Device.collection.getAll();
		}
		catch (Exception exc) {
			ErrorPopup.show(new Exception("Unable to preload cases & devices", exc));
		}
	}

	@Override
	public void onTabDisplay() throws Exception {
		
		Collection<DeviceCase> devices = DeviceCase.collection.getAll();
		JLog.debug("Found " + devices.size() + " devices");
		DeviceListView.filterUnset(devices);
		JLog.debug(devices.size() + " items remaining after filter");
		
		((DeviceListView) Nodes.getById(Identity.GENERATION_DEVICE_LIST_VIEW)).updateItems(devices);
		
		Collection<Lineup> lineups = new ArrayList<>();
		try { lineups = Lineup.collection.getAll(); }
		catch (Exception exc) { ErrorPopup.show(exc); }
		
		((LineupListView) Nodes.getById(Identity.GENERATION_LINEUP_LIST_VIEW)).updateItems(lineups);
	}
	
	@Override
	public Node getContentPane() {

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
		
		GenerateButton generateButton = new GenerateButton();
		generateButton.setId(Identity.GENERATION_BUTTON);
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
		search.setId(Identity.GENERATION_DEVICES_SEARCH_FIELD);
		VBox.setMargin(search, new Insets(0, 0, 10, 0));
		vbox.getChildren().add(search);
		
		DeviceListView devices = new DeviceListView();
		devices.setId(Identity.GENERATION_DEVICE_LIST_VIEW);
		vbox.getChildren().add(devices);
		
		return vbox;
	}
	
	
	private static Node getLineupsPane() {
		
		VBox vbox = new VBox();
		
		LineupSearchTextField search = new LineupSearchTextField();
		search.setId(Identity.GENERATION_LINEUPS_SEARCH_FIELD);
		VBox.setMargin(search, new Insets(0, 0, 10, 0));
		vbox.getChildren().add(search);
		
		LineupListView lineups = new LineupListView();
		Nodes.setId(lineups);
		lineups.setId(Identity.GENERATION_LINEUP_LIST_VIEW);
		vbox.getChildren().add(lineups);
		
		return vbox;
	}
}
