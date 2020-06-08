package GoApp.ListingCore.Entities;

import java.util.Arrays;
import java.util.Collection;
import GoApp.ListingCore.Entities.Collection.DeviceCollection;

public class Device extends ExtraEntity {
	
	public static DeviceCollection collection = new DeviceCollection();	
	
	Collection<String> compatibility;
	String brand;
	Long displayCategoryId;
	Long deviceTypeId;

	public Device(long deviceId, String code, String name, String brand,
			String compatibility, Long displayCategoryId, Long deviceTypeId) {
		
		super(deviceId, code, name);
		
		this.brand = brand;
		this.compatibility = Arrays.asList(compatibility.split("/"));
		this.displayCategoryId = displayCategoryId;
		this.deviceTypeId = deviceTypeId;
	}
	
	public Collection<String> getCompatibility() {
		return compatibility;
	}
	
	public Long getDisplayCategoryId() {
		return displayCategoryId;
	}
	
	public Long getDeviceTypeId() {
		return deviceTypeId;
	}
	
	public String getBrand() {
		return brand;
	}

	@Override
	public void dispose() {
		compatibility = null;
		displayCategoryId = null;
	}
	
	@Override
	public Long getEntityId() {
		return getId();
	}

	@Override
	public Long getEntityTypeId() {
		return 6L;
	}
	
	public String getTypeCode() {

		String code = "";
				
		if (getDeviceTypeId() == 2
				|| getDeviceTypeId() == 4)
			code = "Tablet";
		
		else if (getDeviceTypeId() == 1
				|| getDeviceTypeId() == 3
				|| getDeviceTypeId() == 9)
			code = "Phone";
		
		else if (getDeviceTypeId() == 16)
			code = "AirPods";
		
		else if (getDeviceTypeId() == 17)
			code = "MacBook";
		
		return code;
	}
}
