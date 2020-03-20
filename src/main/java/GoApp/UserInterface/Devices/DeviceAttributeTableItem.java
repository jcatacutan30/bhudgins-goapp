package GoApp.UserInterface.Devices;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import GoApp.ListingCore.Entities.AbstractEntity;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.UnitType;
import GoApp.ListingCore.Model.Store;
import JLog2.JLog;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class DeviceAttributeTableItem extends AbstractEntity {
	
	public static DeviceAttributeTableItemCollection collection
		= new DeviceAttributeTableItemCollection();
	
	private HashMap<Store, Entry<Long, String>> values = new HashMap<>();
	
	private Long optionId;
	private BooleanProperty isSelected = new SimpleBooleanProperty(false);

	public DeviceAttributeTableItem(Device device,
			Long optionId, Long valueId) {
		
		super(device.getId(), device.getCode(), device.getName());
		
		this.optionId = optionId;
		
		if (valueId > 0)
			values.put(Store.ALL, Map.entry(valueId, device.getCode()));
	}
	
	public StringProperty nameProperty() {
		return new SimpleStringProperty(toString());
	}
	
	public BooleanProperty selectedProperty() {
		return isSelected;
	}
	
	public StringProperty getDeviceType() {
		
		UnitType ut = null;
		
		try {
			ut = UnitType.collection.getById(
				Device.collection.getById(getId())
				.getDeviceTypeId());
		} catch (Exception exc) {
			
			JLog.error(exc);
			exc.printStackTrace();
			return new SimpleStringProperty("Unable to identify device type");
		}
		
		return new SimpleStringProperty(ut.getName());
	}
	
	public Long getOptionId() {
		return optionId;
	}
	
	public HashMap<Store, Entry<Long, String>> getValues() {
		return values;
	}
	
	public StringProperty getStores() {
		
		if (getValues().size() == 0)
			return new SimpleStringProperty("");
		
		StringBuilder stores = new StringBuilder();
		
		for (Store store : getValues().keySet()) {
			
			stores.append(store.name())
				.append(", ");
		}
		
		return new SimpleStringProperty(stores
				.substring(0, stores.length() - 2));
	}
	
	public void addValue(Long valueId, String value, Store store) {
		values.put(store, Map.entry(valueId, value));
	}

	@Override
	public void dispose() {
		values.clear();
		values = null;
	}

	public void setIds(Long optionId, Long valueId) {
		this.optionId = optionId;
		values.put(Store.ALL, Map.entry(valueId, getCode()));
	}
	
}
