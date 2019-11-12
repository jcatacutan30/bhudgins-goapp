package GoApp.UserInterface.Attributes;

import java.util.Collection;

import GoApp.ListingCore.Entities.Mage.DeviceAttributeOption;
import GoApp.ListingCore.Generation.DeviceAttribute;
import GoApp.UserInterface.ErrorPopup;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;

public class DeviceBox extends HBox {

	public DeviceBox() {
		
		Label lblDev = new Label("Devices");
		
		Button btnDevStatus = new Button("Status");
		btnDevStatus.setId("btnDeviceStatus");
		btnDevStatus.setOnAction(getDeviceHandler());
		setMargin(btnDevStatus, new Insets(0, 10, 0, 10));
		
		Button btnDevUpdate = new Button("Update");
		btnDevUpdate.setId("btnDeviceUpdate");
		btnDevUpdate.setOnAction(getDeviceHandler());

		Button btnDevSort = new Button("Sort");
		btnDevSort.setId("btnDeviceSort");
		btnDevSort.setOnAction(getDeviceHandler());
		setMargin(btnDevSort, new Insets(0, 10, 0, 10));
		
		setAlignment(Pos.CENTER_LEFT);
		getChildren().add(lblDev);
		getChildren().add(btnDevStatus);
		getChildren().add(btnDevUpdate);
		getChildren().add(btnDevSort);
	}
	
	private static EventHandler<ActionEvent> getDeviceHandler() {
		return new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				
				String id = ((Button)event.getSource()).getId();
				 
				if (id.equalsIgnoreCase("btnDeviceSort")) {
					try { DeviceAttribute.sort(); }
					catch (Exception exc) { ErrorPopup.show(exc); }
				}
				
				else if (id.equalsIgnoreCase("btnDeviceUpdate")) {
					try { DeviceAttribute.update(); }
					catch (Exception exc) { ErrorPopup.show(exc); }
				}
				
				else if (id.equalsIgnoreCase("btnDeviceStatus")) {
					
					Collection<DeviceAttributeOption> devices;
					try { devices = DeviceAttributeOption.collection.getAll(); }
					catch (Exception exc) {
						ErrorPopup.show(exc);
						return;
					}
					
					String devicesStr = "";
					for (DeviceAttributeOption dao : devices) {
						devicesStr = devicesStr
								+ dao.getValue()
								+ System.lineSeparator();
					}
					
					Alert alert = new Alert(AlertType.INFORMATION,
							null, ButtonType.CLOSE);
					alert.setHeaderText("Devices (" + devices.size() + ")");
					alert.setContentText(devicesStr);
					alert.show();
				}
				
			}
		};
	}
}
