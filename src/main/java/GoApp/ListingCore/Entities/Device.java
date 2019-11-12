package GoApp.ListingCore.Entities;

import java.util.Arrays;
import java.util.Collection;
import GoApp.ListingCore.Entities.Collection.DeviceCollection;

public class Device extends AbstractEntity {
	
	public static DeviceCollection collection = new DeviceCollection();	
	
	Collection<String> compatibility;
	Long displayCategoryId;

	public Device(long deviceId, String code, String name, String compatibility, Long displayCategoryId) {
		
		super(deviceId, code, name);
		
		this.compatibility = Arrays.asList(compatibility.split("/"));
		this.displayCategoryId = displayCategoryId;
	}
	
	public Collection<String> getCompatibility() {
		return compatibility;
	}
	
	public Long getDisplayCategoryId() {
		return displayCategoryId;
	}

	@Override
	public void dispose() {
		compatibility = null;
		displayCategoryId = null;
	}
}
