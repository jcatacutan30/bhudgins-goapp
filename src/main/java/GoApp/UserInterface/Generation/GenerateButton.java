package GoApp.UserInterface.Generation;

import java.nio.file.Paths;
import java.util.ArrayList;
import GoApp.Nodes;
import GoApp.ListingCore.MultipleErrorsException;
import GoApp.ListingCore.ProgressListener;
import GoApp.ListingCore.Generation.Generation;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.MainTabs;
import GoApp.Writer.ListingCSVWriter;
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

	ListingCSVWriter listingWriter = null;
	
	public GenerateButton() {

		super("Generate");
		Nodes.setId(this);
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
		errors.addAll(listingWriter.getErrors());
		try { listingWriter.dispose(); }
		catch (Exception exc) {
			ErrorPopup.show(exc);
		}
		
		if (errors.size() > 1) {
			JLog.error("Generation completed with errors");
			ErrorPopup.show(new MultipleErrorsException(errors));
		}
		
		else if (errors.size() == 1) {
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
		
		try {
			
			listingWriter = new ListingCSVWriter(
				Paths.get(GoApp.Setup.getPath().toString(), "output.csv"));
			Generation.generate(this, listingWriter);
		}
		catch (Exception exc) {
			
			Generation.stopAndReset();
			ErrorPopup.show(exc);
			setControlsDisabled(false);
		}
	}

	public static void setControlsDisabled(boolean e) {
		
		try {
			
			MainTabs mainTabs = (MainTabs) Nodes.getByClass(MainTabs.class);
			mainTabs.unlockTabs();
			
			if (e) mainTabs.lockTab(MainTabs.TAB_GENERATE);
			
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}

		try {
			(Nodes.getByClass(LineupListView.class))
			.setDisable(e);
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}
		
		try {
			(Nodes.getByClass(LineupSearchTextField.class))
				.setDisable(e);
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}

		try {
			(Nodes.getByClass(DeviceListView.class))
			.setDisable(e);
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}
		
		try {
			(Nodes.getByClass(DeviceSearchTextField.class))
				.setDisable(e);
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}
		
		try {
			(Nodes.getByClass(GenerateButton.class))
				.setDisable(e);
		} catch (Exception exc) {
			ErrorPopup.show(exc);
			return;
		}
	}
}
