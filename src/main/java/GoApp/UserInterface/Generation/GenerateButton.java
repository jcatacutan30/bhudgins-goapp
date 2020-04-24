package GoApp.UserInterface.Generation;

import java.util.ArrayList;
import GoApp.Nodes;
import GoApp.ListingCore.MultipleErrorsException;
import GoApp.ListingCore.ProgressListener;
import GoApp.ListingCore.Generation.Generation;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.Identity;
import GoApp.UserInterface.MainTabs;
import JLog2.IJLog;
import JLog2.JLog;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;

public class GenerateButton extends Button implements EventHandler<ActionEvent>, ProgressListener, IJLog {
	
	public GenerateButton() {

		super("Generate");
		setOnAction(this);
	}

	@Override
	public void receiveLog(String log) {
		
	}

	@Override
	public void progressed(int total, int progress) {

		try {
			
			((ProgressBar) Nodes.getById("generation_ProgressBar"))
					.setProgress((double)progress / (double)total);
			
		} catch (Exception exc) {
			
			ErrorPopup.show(exc);
		}
	}

	@Override
	public void done() {
		
		if (!Platform.isFxApplicationThread()) {
			Platform.runLater(new Runnable() {
				public void run() { done(); }
			});
			return;
		}
		
		ArrayList<Throwable> errors = Generation.getErrors();
		
		if (errors.size() > 1) {
			JLog.error("Generation completed with errors");
			ErrorPopup.show(new MultipleErrorsException(errors));
		}
		
		else if (errors.size() == 1) {
			
			for (Throwable error : errors) {
				error.printStackTrace();
			}
			
			
			JLog.error("Generation completed with errors");
			ErrorPopup.show(errors.get(0));
		}
		
		else {

			JLog.info("Generation completed without errors");
			
			Alert alert = new Alert(AlertType.INFORMATION);
			alert.setTitle("Generation Complete");
			alert.setHeaderText(null);
			alert.setContentText("Generation Completed without errors");
			alert.showAndWait();
		}
		
		setControlsDisabled(false);
	}

	@Override
	public void handle(ActionEvent event) {
		
		setControlsDisabled(true);
		Generation.generate(this);
	}

	public static void setControlsDisabled(boolean e) {
		
		try {
			
			MainTabs mainTabs = (MainTabs) Nodes.getById(Identity.MAIN_TABS);
			mainTabs.unlockTabs();
			
			if (e) mainTabs.lockTab(GenerationTab.TAB_NAME);
			
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}

		try {
			(Nodes.getById(Identity.GENERATION_LINEUP_LIST_VIEW))
			.setDisable(e);
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}
		
		try {
			(Nodes.getById(Identity.GENERATION_LINEUPS_SEARCH_FIELD))
				.setDisable(e);
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}

		try {
			(Nodes.getById(Identity.GENERATION_DEVICE_LIST_VIEW))
			.setDisable(e);
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}
		
		try {
			(Nodes.getById(Identity.GENERATION_DEVICES_SEARCH_FIELD))
				.setDisable(e);
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}
		
		try {
			(Nodes.getById(Identity.GENERATION_BUTTON))
				.setDisable(e);
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}
	}
}
