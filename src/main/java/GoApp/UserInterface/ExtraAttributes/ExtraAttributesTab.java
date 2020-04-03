package GoApp.UserInterface.ExtraAttributes;

import GoApp.ListingCore.Entities.ExtraAttribute;
import GoApp.ListingCore.Entities.ExtraEav;
import GoApp.ListingCore.Entities.ExtraEntity;
import GoApp.ListingCore.Entities.ExtraEntityType;
import GoApp.UserInterface.AbstractMainTab;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.Devices.DeviceAttributeTableItem;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ExtraAttributesTab extends AbstractMainTab {
	
	/**
	 * ET = Entity Type
	 * E = Entity
	 * A = Attribute
	 * AV = AttributeValue
	 * EAV = Entity Attribute Value
	 */
	
	public static final String ET_COMBO_BOX_ID = "ExtraAttributes_EntityTypeComboBox";
	public static final String ET_SEARCH_FIELD_ID = "ExtraAttributes_EntityTypeSearchField";
	public static final String E_LIST_VIEW_ID = "ExtraAttributes_EntityListView";
	
	public static final String EAV_SEARCH_FIELD_ID = "ExtraAttribute_EavSearch";
	public static final String EAV_TABLE_VIEW_ID = "ExtraAttribute_EavListView";
	
	public static final String AV_SEARCH_FIELD_ID = "ExtraAttribute_AvSearch";
	public static final String AV_LIST_VIEW_ID = "ExtraAttribute_AvListView";
	
	public static final String ASSIGN_BUTTON_ID = "ExtraAttribute_AssignButton";

	@Override
	public void onTabInit() {
		
	}
	
	@Override
	public void onTabDisplay() throws Exception {
		
		try {
			ExtraEavLoader.refreshEavList();
			ExtraEavLoader.refreshEntityTypeList();
			ExtraEavLoader.refreshEntityList();
		}
		catch (Exception exc) {
			ErrorPopup.show(exc);
		}
	}

	@Override
	public Node getContentPane() {
		
		HBox pane = new HBox();
		
		VBox pane_right = new VBox();
		HBox.setMargin(pane_right, new Insets(10));
//		HBox.setHgrow(pane_left, Priority.ALWAYS);
		
		VBox pane_left = getPaneLeft();
		pane_left.minWidthProperty().bind(pane.widthProperty().multiply(0.35));
		
		pane.getChildren().addAll(pane_left, pane_right);
		
		
		HBox pane_right_top = new HBox();
		VBox.setVgrow(pane_right_top, Priority.ALWAYS);
		
		Button assignBtn = new Button("Assign");
		assignBtn.setId(ASSIGN_BUTTON_ID);
		assignBtn.prefWidthProperty().bind(pane_right.widthProperty());
		VBox.setMargin(assignBtn, new Insets(10, 0, 0, 0));
		
		pane_right.getChildren().addAll(pane_right_top, assignBtn);
		pane_right_top.getChildren().addAll(getPaneE(), getPaneAV());
		
		return pane;
	}
	
	private VBox getPaneLeft() {

		VBox pane_left = new VBox();
		pane_left.setAlignment(Pos.CENTER);
		HBox.setMargin(pane_left, new Insets(10, 5, 10, 10));
		HBox.setHgrow(pane_left, Priority.ALWAYS);
		
//		Label eavLabel = new Label("Assigned Entity Attributes");
//		VBox.setMargin(eavLabel, new Insets(10, 0, 10, 0));
		
		TextField searchField = new TextField();
		searchField.setId(EAV_SEARCH_FIELD_ID);
		searchField.setPromptText("Search Assigned Attributes");
		VBox.setMargin(searchField, new Insets(0, 0, 5, 0));
		
		// TODO Change to ExtraEntityAttributeValue
		TableView<ExtraEav> eavList = createEavTable();
		VBox.setVgrow(eavList, Priority.ALWAYS);
		
		pane_left.getChildren().addAll(searchField, eavList);
		
		return pane_left;
	}
	
	private TableView<ExtraEav> createEavTable() {
		
		TableView<ExtraEav> table = new TableView<>();
		
		double vScrollWidth = 20D;
        
        TableColumn<ExtraEav, String> device = new TableColumn<>("Type");
        device.prefWidthProperty().bind(table.widthProperty().subtract(vScrollWidth).multiply(.5));
        device.setCellValueFactory(f -> {
			try { return f.getValue().getEntityType().nameProperty(); }
			catch (Exception e) {
				e.printStackTrace();
				return null;
			}
		});
        
        TableColumn<ExtraEav, String> deviceType = new TableColumn<>("Entity");
        deviceType.prefWidthProperty().bind(table.widthProperty().subtract(vScrollWidth).multiply(.2));
        deviceType.setCellValueFactory(f -> {
			try { return f.getValue().getEntity().codeProperty(); }
			catch (Exception e) {
				e.printStackTrace();
				return null;
			}
		});
        
        TableColumn<ExtraEav, String> mageDetails = new TableColumn<>("Attribute");
        mageDetails.prefWidthProperty().bind(table.widthProperty().subtract(vScrollWidth).multiply(.3));
        mageDetails.setCellValueFactory(f -> {
			try { return f.getValue().getAttributeValue().nameProperty(); }
			catch (Exception e) {
				e.printStackTrace();
				return null;
			}
		});

        table.getColumns().add(device);
        table.getColumns().add(deviceType);
        table.getColumns().add(mageDetails);

		table.setId(EAV_TABLE_VIEW_ID);
		table.setPlaceholder(new Label("Nothing to display"));
        table.setEditable(false);
        
        return table;
	}
	
	public VBox getPaneAV() {
		
		VBox pane_av = new VBox();
		pane_av.setAlignment(Pos.CENTER);
		HBox.setMargin(pane_av, new Insets(0, 0, 0, 5));
		HBox.setHgrow(pane_av, Priority.NEVER);
		
//		Label avLabel = new Label("Attribute - Value");
//		VBox.setMargin(avLabel, new Insets(5, 0, 10, 0));
		
		TextField searchField = new TextField();
		searchField.setId(AV_SEARCH_FIELD_ID);
		searchField.setPromptText("Search Attribute");
		VBox.setMargin(searchField, new Insets(0, 0, 5, 0));
		
		ListView<ExtraAttribute> listView = new ListView<>();
		listView.setId(AV_LIST_VIEW_ID);
		
		
		pane_av.getChildren().addAll(searchField, listView);
		
		return pane_av;
	}
	
	public VBox getPaneE() {
		
		VBox pane_e = new VBox();
		pane_e.setAlignment(Pos.CENTER);
		HBox.setHgrow(pane_e, Priority.NEVER);
		
//		Label eLabel = new Label("Entity");
//		VBox.setMargin(eLabel, new Insets(5, 0, 10, 0));

		ComboBox<ExtraEntityType> eets = new ComboBox<>();
		eets.setId(ET_COMBO_BOX_ID);
		eets.prefWidthProperty().bind(pane_e.widthProperty());
		VBox.setMargin(eets, new Insets(0, 0, 5, 0));
		eets.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent event) {
				try { ExtraEavLoader.refreshEntityList(); }
				catch(Exception exc) { ErrorPopup.show(exc); }
			}
		});
		
		TextField eeSearch = new TextField();
		eeSearch.setId(ET_SEARCH_FIELD_ID);
		eeSearch.setPromptText("Search Entity");
		VBox.setMargin(eeSearch, new Insets(0, 0, 5, 0));

		ListView<ExtraEntity> ees = new ListView<>();
		ees.setId(E_LIST_VIEW_ID);

		pane_e.getChildren().addAll(eets, eeSearch, ees);
		return pane_e;
	}

	@Override
	public String getLabel() {
		return "Extra Attributes";
	}
}
