package GoApp.ListingCore.Entities;

import GoApp.ListingCore.Entities.Collection.DeviceCaseCollection;
import javafx.beans.property.SimpleStringProperty;

public class DeviceCase extends AbstractEntity {

	public static DeviceCaseCollection collection = new DeviceCaseCollection();
	
	private Case cse;
	private Device device;
	
	public DeviceCase(Long groupingId, Long caseId, Long deviceId) throws Exception {
		
		super(groupingId, null, null);
		
		cse = Case.collection.getById(caseId);
		device = Device.collection.getById(deviceId);
		
		code = new SimpleStringProperty(cse.getCode() + "-" + device.getCode());
		name = new SimpleStringProperty(device.getName());
	}
	
	public Case getCase() {
		return cse;
	}
	
	public Device getDevice() {
		return device;
	}

	@Override
	public void dispose() {
		
		cse.dispose();
		device.dispose();
		cse = null;
		device = null;
	}

	public String getCategoryProductCode() {

		return getDevice().getTypeCode() + "_"
			+ getCase().getTypeCode();
	}
	
	public String getProductKindCode() {
		
		return getDevice().getTypeCode().toLowerCase() + "_"
				+ getCase().getCode().toLowerCase();
	}
}
