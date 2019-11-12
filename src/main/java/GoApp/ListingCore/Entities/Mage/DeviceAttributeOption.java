package GoApp.ListingCore.Entities.Mage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;

import com.jcraft.jsch.JSchException;

import GoApp.ListingCore.Entities.AbstractEntity;
import GoApp.ListingCore.Entities.Mage.Collection.DeviceAttributeOptionCollection;
import JLog2.JLog;

public class DeviceAttributeOption extends AbstractEntity {
	
	public static final DeviceAttributeOptionCollection collection = new DeviceAttributeOptionCollection();
	
	private Long valueId;
	private Long storeId;
	private String value;
	private String name;
	
	private Collection<DeviceAttributeOption> children = new ArrayList<>();
	
	public DeviceAttributeOption(String value, String name) throws Exception {
		
		super(0L, "attribute.device", value);
		this.value = value;
		this.name = name;
		refresh();
	}
	
	private void refresh() throws Exception {
		
		DeviceAttributeOption dao = collection.getByCode(value);
		if (dao == null)
			return;
		
		this.id = dao.getId();
		this.valueId = dao.getValueId();
		this.storeId = dao.getStoreId();
		this.value = dao.getValue();
		this.children = dao.getChildren();
		this.name = null;
	}
	
	public void save() throws SQLException, JSchException {
		
		if (getId() > 0L)
			return;

		collection.add(getValue(), getName());
		JLog.debug("Saved " + getValue() + " - " + getName());
	}
	
	public DeviceAttributeOption(Long optionId, Long valueId, Long storeId, String value) {
		
		super(optionId, "attribute.device", value);
		
		this.valueId = valueId;
		this.storeId = storeId;
		this.value = value;
	}
	
	public Long getOptionId() {
		return getId();
	}
	
	public Long getValueId() {
		return valueId;
	}

	public Long getStoreId() {
		return storeId;
	}

	public String getValue() {
		return value;
	}
	
	public String getName() {
		return name;
	}
	
	public void addChild(DeviceAttributeOption dao) {
		children.add(dao);
	}
	
	public boolean haveChildren() {
		return children.size() > 0;
	}
	
	public Collection<DeviceAttributeOption> getChildren() {
		return children;
	}

	@Override
	public void dispose() {
		
		children.clear();
		valueId = null;
		storeId = null;
		value = null;
	}
	
}
