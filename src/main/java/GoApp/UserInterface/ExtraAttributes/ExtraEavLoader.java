package GoApp.UserInterface.ExtraAttributes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import GoApp.Nodes;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.ExtraAttribute;
import GoApp.ListingCore.Entities.ExtraEav;
import GoApp.ListingCore.Entities.ExtraEntity;
import GoApp.ListingCore.Entities.ExtraEntityType;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.UserInterface.ErrorPopup;
import JLog2.JLog;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class ExtraEavLoader {
	
	public static void refreshEntityTypeList() throws Exception {
		
		@SuppressWarnings("unchecked")
		ComboBox<ExtraEntityType> eets = (ComboBox<ExtraEntityType>)
				Nodes.getById(ExtraAttributesTab.ET_COMBO_BOX_ID);
		
		eets.setOnAction(null);
		
		eets.getItems().clear();
		eets.getItems().addAll(ExtraEntityType.collection.getAll());

		eets.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent event) {
				try { ExtraEavLoader.refreshEntityList(); }
				catch(Exception exc) { ErrorPopup.show(exc); }
			}
		});
		
		eets.getSelectionModel().select(0);
	}
	
	public static void refreshEntityList() throws Exception {
		
		@SuppressWarnings("unchecked")
		ListView<ExtraEntity> lv = (ListView<ExtraEntity>) Nodes.getById(ExtraAttributesTab.E_LIST_VIEW_ID);
		lv.getItems().clear();
		
		TextField tf = (TextField) Nodes.getById(ExtraAttributesTab.ET_SEARCH_FIELD_ID);
		String q = tf.getText();
		
		@SuppressWarnings("unchecked")
		ComboBox<ExtraEntityType> eets = (ComboBox<ExtraEntityType>)
				Nodes.getById(ExtraAttributesTab.ET_COMBO_BOX_ID);
		
		if (eets.getSelectionModel().getSelectedItem().codeProperty()
				.get().equalsIgnoreCase(ExtraEntityType.LICENSE)) {
			
			if (q.length() == 0)
				lv.getItems().addAll(Brand.collection.getAll());
			else {
				for (Brand b : Brand.collection.getAll()) {
					if (b.getCode().contains(q) || b.getName().contains(q))
						lv.getItems().add(b);
				}
			}
		}
		
	}

	public static void refreshEavList() throws Exception {
		
		Collection<ExtraEav> eeavs = ExtraEav.collection.getAll();
		preloadEntities(eeavs);
		
		TextField tf = (TextField) Nodes.getById(ExtraAttributesTab.EAV_SEARCH_FIELD_ID);
		String searchQuery = tf.getText();
		if (searchQuery.length() > 0)
			filterEavs(searchQuery, eeavs);
		
//		Collection<String> eavList = new ArrayList<>();
//		for (ExtraEav eeav : eeavs) {
//			
//			ExtraAttribute ee = ExtraAttribute.collection.getById(eeav.getAttributeValueId());
//			
//			eavList.add(eeav.getEntityType().getCode()
//					+ " > " + eeav.getEntity().getCode()
//					+ " - " + ee.getAttributeCode()
//					+ " > " + ee.getValueCode());
//		}
//		setEavList(eavList);
		
		setEavList(eeavs);
	}
	
	private static void setEavList(Collection<ExtraEav> list) {
		
		if (!Platform.isFxApplicationThread()) {
			Platform.runLater(new Runnable() {
				public void run() { setEavList(list); }
			});
		}

		try {
			@SuppressWarnings("unchecked")
			TableView<ExtraEav> eavList = (TableView<ExtraEav>) Nodes.getById(ExtraAttributesTab.EAV_TABLE_VIEW_ID);
			eavList.getItems().clear();
			eavList.getItems().addAll(list);
		}
		catch (Exception exc) {
			JLog.printStackTrace(exc);
			ErrorPopup.show(exc);
		}
	}
	
	private static void filterEavs(String q, Collection<ExtraEav> eeavs) throws Exception {
		
		Collection<ExtraEav> remove = new ArrayList<>();
		for (ExtraEav eeav : eeavs) {
			
			ExtraEntity ee = eeav.getEntity();
			if (!ee.getCode().contains(q)
					&& !ee.getName().contains(q)) {
				remove.add(eeav);
			}
		}
		
		for (ExtraEav ee : remove)
			eeavs.remove(ee);
	}
	
	private static void preloadEntities(Collection<ExtraEav> eeavs) throws Exception {
		
//		Map<EntityTypeID, EntityID>
		Map<Long, Collection<Long>> entities = new HashMap<>();
		ExtraEntityType.collection.getAll().forEach(
				eet -> entities.put(eet.getId(), new ArrayList<>()));
		
		eeavs.forEach(eav -> entities.get(
				eav.getEntityTypeId()).add(eav.getEntityId()));
		
		for (Long eetId : entities.keySet()) {
			
			ExtraEntityType eet = ExtraEntityType.collection.getById(eetId);
			
			if (eet.getCode().equals(ExtraEntityType.LINEUP))
				Lineup.collection.getByIds(entities.get(eetId));
			
			else if (eet.getCode().equals(ExtraEntityType.DESIGN))
				Design.collection.getByIds(entities.get(eetId));
			
			else if (eet.getCode().equals(ExtraEntityType.LICENSE))
				Brand.collection.getByIds(entities.get(eetId));
			
			else if (eet.getCode().equals(ExtraEntityType.DEVICE_BRAND))
				Device.collection.getByIds(entities.get(eetId));
		}
	}

	public static void refreshAttributeValueList() throws Exception {

		TextField searchField = (TextField) Nodes.getById(ExtraAttributesTab.AV_SEARCH_FIELD_ID);
		String q = searchField.getText();
		
		@SuppressWarnings("unchecked")
		ListView<ExtraAttribute> listView = (ListView<ExtraAttribute>)
				Nodes.getById(ExtraAttributesTab.AV_LIST_VIEW_ID);
		listView.getItems().clear();
		
		if (q.length() == 0)
			listView.getItems().addAll(ExtraAttribute.collection.getAll());
		
		else {
			for (ExtraAttribute ez : ExtraAttribute.collection.getAll()) {
				if (ez.getName().contains(q))
					listView.getItems().add(ez);
			}
		}
	}

	public static EventHandler<ActionEvent> assignHandler() {
		return new EventHandler<ActionEvent>() {
			@SuppressWarnings("unchecked")
			@Override
			public void handle(ActionEvent event) {
				
				ListView<ExtraAttribute> attributeValueListView = null;
				ListView<ExtraEntity> entityListView = null ;

				try {
					
					attributeValueListView = (ListView<ExtraAttribute>)
							Nodes.getById(ExtraAttributesTab.AV_LIST_VIEW_ID);
	
					entityListView = (ListView<ExtraEntity>)
							 Nodes.getById(ExtraAttributesTab.E_LIST_VIEW_ID);
				}
				catch (Exception exc) {
					ErrorPopup.show(exc);
					return;
				}
				
				Collection<ExtraAttribute> eas = attributeValueListView
						.getSelectionModel().getSelectedItems();
				
				for (ExtraEntity ee : entityListView
						.getSelectionModel().getSelectedItems()) {
					
					try { ee.assignAttributes(eas); }
					catch (Exception exc) {
						ErrorPopup.show(exc);
						return;
					}
				}
			}
		};
	}
}
