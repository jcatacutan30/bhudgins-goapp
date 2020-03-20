package GoApp.UserInterface.Devices;

import GoApp.Nodes;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.MainTabs;
import JLog2.JLog;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class Devices extends Tab {
	
	public static final String TABLE_ID = "devices_deviceListTable";

	public Devices() {

		super(MainTabs.TAB_DEVICES, getTabContent());
		
		GoApp.UserInterface.GoApp.onUiLoad.add(new Runnable() {
			@Override
			public void run() {
				try { loaded(); }
				catch (Exception exc) {
					JLog.error(exc);
					JLog.printStackTrace(exc);
					ErrorPopup.show(exc);
				}
			}
		});
	}
	
	public void loaded() throws Exception {
		
		@SuppressWarnings("unchecked")
		TableView<DeviceAttributeTableItem> table =
				(TableView<DeviceAttributeTableItem>) Nodes.getById(Devices.TABLE_ID);
		
		for (DeviceAttributeTableItem i :
				DeviceAttributeTableItem.collection.getAll()) {
			table.getItems().add(i);
		}
	}
	
	private static Node getTabContent() {
		
		BorderPane pane = new BorderPane();
		
		TableView<DeviceAttributeTableItem> table = generateTable();
		BorderPane.setMargin(table, new Insets(10));
		pane.setCenter(table);
		
		HBox hbox = getBottom();
		pane.setBottom(hbox);
		
		return pane;
	}
	
	private static HBox getBottom() {
		
		HBox hbox = new HBox();
		hbox.setAlignment(Pos.CENTER_RIGHT);
		
		Button updateBtn = new Button("Create/Update");
		updateBtn.setDisable(true);
		updateBtn.setId("Devices_UpdateButton");
		HBox.setMargin(updateBtn, new Insets(0, 10, 10, 0));
		hbox.getChildren().add(updateBtn);
		
		return hbox;
	}
	
	private static TableView<DeviceAttributeTableItem> generateTable() {

		TableView<DeviceAttributeTableItem> table = new TableView<>();
		table.setId(TABLE_ID);
		table.setPlaceholder(new Label("Nothing to display"));
		
		double checkBoxWidth = 30D;
		double vScrollWidth = 15D;
		double deductions = checkBoxWidth + vScrollWidth;

        
        TableColumn<DeviceAttributeTableItem, Boolean> check = new TableColumn<>("");
        
        check.setCellValueFactory(f -> f.getValue().selectedProperty());
        check.setCellFactory(p -> {
        	
            CheckBox checkBox = new CheckBox();
            TableCell<DeviceAttributeTableItem, Boolean> tableCell = new TableCell<DeviceAttributeTableItem, Boolean>() {

                @Override
                protected void updateItem(Boolean item, boolean empty) {

                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setGraphic(null);
                    }
                    else {
                        setGraphic(checkBox);
                        checkBox.setSelected(item);
                    }
                }
            };
            
            checkBox.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> 
            	validate(checkBox, tableCell.getTableRow().getItem(), event));

            checkBox.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if(event.getCode() == KeyCode.SPACE)
                    validate(checkBox, tableCell.getTableRow().getItem(), event);
            });

            tableCell.setAlignment(Pos.CENTER);
            tableCell.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);

            return tableCell;
        });
        
        check.prefWidthProperty().set(checkBoxWidth);
        check.minWidthProperty().set(checkBoxWidth);
        check.setResizable(false);
        check.setEditable(true);
        table.getColumns().add(check);
        
        TableColumn<DeviceAttributeTableItem, String> device = new TableColumn<>("Device");
        device.setCellValueFactory(new PropertyValueFactory<>("name"));
        device.prefWidthProperty().bind(table.widthProperty().subtract(deductions).multiply(.5));
        device.setResizable(false);
        table.getColumns().add(device);
        
        TableColumn<DeviceAttributeTableItem, String> deviceType = new TableColumn<>("Type");
        deviceType.setCellValueFactory(f -> f.getValue().getDeviceType());
        deviceType.prefWidthProperty().bind(table.widthProperty().subtract(deductions).multiply(.2));
        deviceType.setResizable(false);
        table.getColumns().add(deviceType);
        
        TableColumn<DeviceAttributeTableItem, String> mageDetails = new TableColumn<>("Sites");
        mageDetails.setCellValueFactory(f -> f.getValue().getStores());
        mageDetails.prefWidthProperty().bind(table.widthProperty()
        		.subtract(deductions).multiply(.3).subtract(vScrollWidth));
        mageDetails.setResizable(false);
        table.getColumns().add(mageDetails);
        
        table.setEditable(true);
        
        table.getChi
        
        return table;
	}
	
	@SuppressWarnings("unchecked")
	private static void validate(CheckBox checkBox, DeviceAttributeTableItem item, Event event) {

	    event.consume();
        checkBox.setSelected(!checkBox.isSelected());

        TableView<DeviceAttributeTableItem> table = null;
        try { table = (TableView<DeviceAttributeTableItem>) Nodes.getById(TABLE_ID); }
        catch (Exception exc) { JLog.printStackTrace(exc); System.exit(0); }
        
        
        int checked = 0;
		for (DeviceAttributeTableItem a : table.getItems())
			if (a.selectedProperty().get()) checked++;
		
		JLog.debug(" - - - - - - Checked = " + checked);
		
		if (checked > 0) {
			try { Nodes.getById("Devices_UpdateButton").setDisable(false); }
			catch (Exception exc) { JLog.printStackTrace(exc); }
		}
		else {
			try { Nodes.getById("Devices_UpdateButton").setDisable(true); }
			catch (Exception exc) { JLog.printStackTrace(exc); }
		}
	}
}
