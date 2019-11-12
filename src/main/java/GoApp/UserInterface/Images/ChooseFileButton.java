package GoApp.UserInterface.Images;

import java.io.File;
import java.io.FileReader;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Callable;

import com.google.gson.Gson;
import GoApp.Nodes;
import GoApp.Setup;
import GoApp.ListingCore.MultipleErrorsException;
import GoApp.ListingCore.Generation.Images.ImageAssignItem;
import GoApp.ListingCore.Generation.Images.ImagesAssignmentFacilitator;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.GoApp;
import JLog2.JLog;
import QueueProcess.ICallback;
import QueueProcess.IProgressListener;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;

public class ChooseFileButton extends Button implements EventHandler<ActionEvent> {

	private FileChooser fileChooser;
	
	public ChooseFileButton() {
		
		super("Select File...");

		fileChooser = new FileChooser();
		fileChooser.getExtensionFilters().add(new ExtensionFilter("Json", "*.imgs"));
		fileChooser.setTitle("Select Json File");
		fileChooser.setInitialDirectory(Setup.getPath().toFile());

		setOnAction(this);
	}

	@Override
	public void handle(ActionEvent event) {
		
		File selectedFile = null;
		try { selectedFile = fileChooser.showOpenDialog(Nodes.getPrimaryWindow()); }
		catch (Exception exc) {
			JLog.printStackTrace(exc);
			ErrorPopup.show(exc);
		}
		
		if (selectedFile == null)
			return;
		
		IProgressListener progressListener = new IProgressListener() {
			@Override
			public void progressed(int progress, int total, String statusText) {
				JLog.debug("Progress: " + progress + " / " + total + " - " + statusText);
			}
		};
		
		try {
			
			FileReader reader = new FileReader(selectedFile);
			Gson gson = new Gson();
			
			@SuppressWarnings("unchecked")
			HashMap<String, Map<String, String>> imgs =
					gson.fromJson(reader, HashMap.class);
			
			ImagesAssignmentFacilitator fac = new ImagesAssignmentFacilitator(
					
				GoApp.getExecutor(),
				
				new ICallback() {
					@Override
					public void done(Collection<Throwable> errors) {
						
						if (errors.size() > 0) {
							ErrorPopup.show(new MultipleErrorsException(errors));
							return;
						}

						Alert alert = new Alert(AlertType.INFORMATION);
						
						alert.setTitle("Images attache");
						alert.setHeaderText("Images have been assigned to products");
						alert.show();
					}
				},
				
				progressListener
			);
			
			GoApp.getExecutor().submit(new Callable<Object>() {

				public Object call() {
					try {
						for (Entry<String, Map<String, String>> entry : imgs.entrySet()) {
							
							fac.addToQueue(new ImageAssignItem(
									entry.getKey(), entry.getValue()));
						}
							
					} catch (Exception exc) {
						JLog.printStackTrace(exc);
					}
					return null;
				}
			});
		}
		catch (Exception exc) {
			
			JLog.printStackTrace(exc);
			ErrorPopup.show(exc);
		}
	}
}
