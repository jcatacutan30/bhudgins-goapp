package GoApp.UserInterface;

import java.io.PrintWriter;
import java.io.StringWriter;

import JLog2.JLog;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

public class ErrorPopup {

	public static void show(Throwable thr) {
		
		JLog.printStackTrace(thr);
		
		if (!Platform.isFxApplicationThread()) {
			Platform.runLater(new Runnable() {
				public void run() {
					show(thr);
				}
			});
			return;
		}
		
		Alert alert = new Alert(AlertType.ERROR);
		
		alert.setTitle("An error occurred");
		alert.setHeaderText("An error occured");
		
		String exceptionText = "NULL";
		
		if (thr != null && thr.getMessage() != null) {
			alert.setContentText(thr.getMessage());
		
			// Create expandable Exception.
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			
			thr.printStackTrace(pw);
			exceptionText = sw.toString();
			
			pw.close();
			try { sw.close(); }
			catch (Exception e) { JLog.printStackTrace(e); }
		}

		TextArea textArea = new TextArea(exceptionText);
		textArea.setEditable(false);
		textArea.setWrapText(true);
		textArea.setMaxWidth(Double.MAX_VALUE);
		textArea.setMaxHeight(Double.MAX_VALUE);
		GridPane.setVgrow(textArea, Priority.ALWAYS);
		GridPane.setHgrow(textArea, Priority.ALWAYS);

		GridPane expContent = new GridPane();
		expContent.setMaxWidth(Double.MAX_VALUE);
		expContent.add(textArea, 0, 1);

		// Set expandable Exception into the dialog pane.
		alert.getDialogPane().setExpandableContent(expContent);

		alert.showAndWait();
	}
}
