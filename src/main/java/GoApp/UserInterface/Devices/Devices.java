package GoApp.UserInterface.Devices;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import GoApp.Nodes;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.UnitType;
import GoApp.ListingCore.Generation.DeviceAttribute;
import GoApp.UserInterface.AbstractMainTab;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.GoApp;
import JLog2.JLog;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class Devices extends AbstractMainTab {
	
	public static final String TABLE_ID = "devices_deviceListTable";
	public static final String DEVICE_SEARCH_FIELD_ID = "devices_deviceSearchField";
	public static final String TYPE_COMBO_BOX_ID = "devices_typeComboBox";
	public static final String CREATE_UPDATE_BUTTON = "devices_createUpdateButton";
	
	private ChangeListener<String> _stringListener = null;
	
	private ChangeListener<String> getStringListener() {
		
		if (_stringListener == null) {
			_stringListener = new ChangeListener<String>() {
				@Override
				public void changed(ObservableValue<? extends String> observable,
						String oldValue, String newValue) {
					GoApp.getExecutor().execute(new Runnable() {
						@Override
						public void run() {
							
							try { refresh(false); }
							catch (Exception exc) {
								JLog.error(exc);
								JLog.printStackTrace(exc);
							}
							
						}
					});
				}
			};
		}
		
		return _stringListener;
	}
	
	@Override
	public void onTabInit() {
		/* Nothing */
	}
	
	@Override
	public void onTabDisplay() throws Exception {
		refresh(true);
	}

	@Override
	public String getLabel() {
		return "Devices";
	}
	
	@SuppressWarnings("unchecked")
	public void refresh(boolean refreshEAV) throws Exception {
		
		TableView<DeviceAttributeTableItem> table =
				(TableView<DeviceAttributeTableItem>) Nodes.getById(Devices.TABLE_ID);
		
		TextField deviceSearch = (TextField) Nodes.getById(DEVICE_SEARCH_FIELD_ID);
		ComboBox<String> typeCombo = (ComboBox<String>) Nodes.getById(TYPE_COMBO_BOX_ID);
		
		Collection<DeviceAttributeTableItem> items
				= DeviceAttributeTableItem.collection.search(deviceSearch.getText(),
						typeCombo.getSelectionModel().getSelectedItem(), refreshEAV);

		table.getItems().clear();
		table.getItems().addAll(items);

		updateTypeComboBox();
	}
	
	@SuppressWarnings("unchecked")
	private void updateTypeComboBox() {
		
		if (!Platform.isFxApplicationThread()) {
			Platform.runLater(new Runnable() {
				@Override
				public void run() { updateTypeComboBox(); }
			});
			return;
		}

		List<String> typeList = new ArrayList<>();
		ComboBox<String> typeCombo = null;
		
		try {
			
			typeCombo = (ComboBox<String>) Nodes.getById(TYPE_COMBO_BOX_ID);
			
			Device.collection.getAll().stream().forEach(d -> {
				
				try {
					
					String type = UnitType.collection
						.getById(d.getDeviceTypeId()).getName();
					
					if (!typeList.contains(type))
						typeList.add(type);
				}
				catch (Exception exc) {
					
					JLog.error(exc);
					JLog.printStackTrace(exc);
					ErrorPopup.show(exc);
				}
			});
		}
		catch (Exception exc) {
			
			JLog.error(exc);
			JLog.printStackTrace(exc);
			ErrorPopup.show(exc);
		}
		
		final String ALL = "All";

		String selectedType = typeCombo.getSelectionModel().getSelectedItem();
		if (selectedType == null || selectedType.length() == 0) selectedType = ALL;
		
		typeCombo.getSelectionModel().selectedItemProperty().removeListener(getStringListener());
		typeCombo.getItems().clear();
		typeCombo.getItems().add(ALL);
		typeCombo.getItems().addAll(typeList);
		typeCombo.getSelectionModel().select(selectedType);
		typeCombo.getSelectionModel().selectedItemProperty().addListener(getStringListener());
	}
	
	@Override
	public Node getContentPane() {
		
		BorderPane pane = new BorderPane();
		
		TableView<DeviceAttributeTableItem> table = generateTable();
		table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
		table.getSelectionModel().getSelectedItems().addListener(
			new ListChangeListener<DeviceAttributeTableItem>() {
				@Override
				public void onChanged(Change<? extends DeviceAttributeTableItem> c) {
					if (c.getList().size() > 0) {
						try { Nodes.getById(CREATE_UPDATE_BUTTON).setDisable(false); }
						catch (Exception exc) { JLog.printStackTrace(exc); }
					}
					else {
						try { Nodes.getById(CREATE_UPDATE_BUTTON).setDisable(true); }
						catch (Exception exc) { JLog.printStackTrace(exc); }
					}
				}
			}
		);
		
		BorderPane.setMargin(table, new Insets(10));
		pane.setCenter(table);
		
		HBox hbox = getBottom();
		pane.setBottom(hbox);
		
		HBox top = getTop();
		pane.setTop(top);
		
		return pane;
	}
	
	private HBox getTop() {
		
		HBox hbox = new HBox();
		hbox.setAlignment(Pos.CENTER);
		
		TextField tf = new TextField();
		tf.setId(DEVICE_SEARCH_FIELD_ID);
		
		tf.textProperty().addListener(getStringListener());
		HBox.setMargin(tf, new Insets(10, 10, 0, 10));
		hbox.getChildren().add(tf);
		
		ComboBox<String> typeCombo = new ComboBox<>();
		typeCombo.setId(TYPE_COMBO_BOX_ID);
		HBox.setMargin(typeCombo, new Insets(10, 10, 0, 0));
		hbox.getChildren().add(typeCombo);
		
		return hbox;
	}
	
	private HBox getBottom() {
		
		HBox hbox = new HBox();
		hbox.setAlignment(Pos.CENTER_RIGHT);
		
		Button updateBtn = new Button("Create/Update");
		updateBtn.setDisable(true);
		updateBtn.setId(CREATE_UPDATE_BUTTON);
		updateBtn.setOnAction(getCreateButtonHandler());
		HBox.setMargin(updateBtn, new Insets(0, 10, 10, 0));
		hbox.getChildren().add(updateBtn);
		
		return hbox;
	}
	
	private EventHandler<ActionEvent> getCreateButtonHandler() {
		return new EventHandler<ActionEvent>() {

			@Override
			public void handle(ActionEvent event) {

				GoApp.getExecutor().execute(new Runnable() {
					@Override
					public void run() {
						
						try { _run(); }
						catch (Exception exc) { JLog.error(exc); return; }
					}
						
					private void _run() throws Exception {
						
						Nodes.getById(CREATE_UPDATE_BUTTON).setDisable(true);
						Nodes.getById(DEVICE_SEARCH_FIELD_ID).setDisable(true);
						Nodes.getById(TYPE_COMBO_BOX_ID).setDisable(true);

						@SuppressWarnings("unchecked")
						TableView<DeviceAttributeTableItem> tbl =
								(TableView<DeviceAttributeTableItem>) Nodes.getById(TABLE_ID);
						tbl.setDisable(true);
						
						DeviceAttributeTableItem[] items = tbl.getSelectionModel()
								.getSelectedItems().toArray(new DeviceAttributeTableItem[] {});
						
						Collection<Device> devices = new ArrayList<>();
						for (DeviceAttributeTableItem item : items)
							devices.add(Device.collection.getById(item.getId()));
						
						DeviceAttribute.create(devices);
						refresh(true);
						
						tbl.setDisable(false);
						Nodes.getById(CREATE_UPDATE_BUTTON).setDisable(false);
						Nodes.getById(DEVICE_SEARCH_FIELD_ID).setDisable(false);
						Nodes.getById(TYPE_COMBO_BOX_ID).setDisable(false);
					}
				});
			}
			
		};
	}

	private static TableView<DeviceAttributeTableItem> generateTable() {

		TableView<DeviceAttributeTableItem> table = new TableView<>();
		table.setId(TABLE_ID);
		table.setPlaceholder(new Label("Nothing to display"));
		
		double vScrollWidth = 20D;
        
        TableColumn<DeviceAttributeTableItem, String> device = new TableColumn<>("Device");
        device.setCellValueFactory(new PropertyValueFactory<>("name"));
        device.prefWidthProperty().bind(table.widthProperty().subtract(vScrollWidth).multiply(.5));
        device.setResizable(false);
        table.getColumns().add(device);
        
        TableColumn<DeviceAttributeTableItem, String> deviceType = new TableColumn<>("Type");
        deviceType.setCellValueFactory(f -> f.getValue().getDeviceType());
        deviceType.prefWidthProperty().bind(table.widthProperty().subtract(vScrollWidth).multiply(.2));
        deviceType.setResizable(false);
        table.getColumns().add(deviceType);
        
        TableColumn<DeviceAttributeTableItem, String> mageDetails = new TableColumn<>("Sites");
        mageDetails.setCellValueFactory(f -> f.getValue().getStores());
        mageDetails.prefWidthProperty().bind(table.widthProperty()
        		.subtract(vScrollWidth).multiply(.3));
        mageDetails.setResizable(false);
        table.getColumns().add(mageDetails);
        
        table.setEditable(true);
        
        return table;
	}
}
