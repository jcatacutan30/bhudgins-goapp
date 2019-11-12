package GoApp.ListingCore.Entities;

import GoApp.ListingCore.Entities.Collection.DeviceCaseCollection;

public class DeviceCase extends AbstractEntity {

	public static DeviceCaseCollection collection = new DeviceCaseCollection();
	
	private Case cse;
	private Device device;
	
	public DeviceCase(Long groupingId, Long caseId, Long deviceId) throws Exception {
		
		super(groupingId, null, null);
		
		cse = Case.collection.getById(caseId);
		device = Device.collection.getById(deviceId);
		
		code = cse.getCode() + "-" + device.getCode();
		name = device.getName();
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
}
