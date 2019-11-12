package GoApp.ListingCore.Generation;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.Mage.DeviceAttributeOption;
import GoApp.ListingCore.Entities.Mage.Collection.DeviceAttributeOptionCollection;
import JLog2.JLog;

public class DeviceAttribute {

	public static void update() throws Exception {
		
		Collection<Device> localDevices = Device.collection.getAll();
		Collection<DeviceAttributeOption> mageDevices
			= DeviceAttributeOption.collection.getAll();
		
		Collection<Device> forUpdate = new ArrayList<>();
		
		for(Device localDevice : localDevices) {
			
			boolean found = false;
			for (DeviceAttributeOption dao : mageDevices) {
				if (localDevice.getCode().equalsIgnoreCase(dao.getValue())) {
					found = true;
					break;
				}
			}
			
			if (!found)
				forUpdate.add(localDevice);
		}
		
		JLog.info(forUpdate.size() + " devices to add");
		for (Device device : forUpdate)
			add(device);
	}
	
	private static void add(Device device) throws Exception {
		
		JLog.debug("Adding " + device.toString());
		new DeviceAttributeOption(device.getCode(), device.getName()).save();
	}

	public static void sort() throws SQLException, JSchException {

		String sql = "SELECT * FROM " + MageDb.table("eav_attribute_option")
				+ " LEFT JOIN " + MageDb.table("eav_attribute_option_value") + " USING (`option_id`)"
				+ " WHERE `attribute_id` = " + DeviceAttributeOptionCollection.SQL_GET_ATTRIBUTE_ID
				+ " AND `store_id` = 1 ORDER BY `value`";
		
		Collection<String> queries = new ArrayList<>();
		int ctr = 0;
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql);
		
		while (dq.next()) {
			
			queries.add("UPDATE " + MageDb.table("eav_attribute_option")
				+ " SET `sort_order` = " + ctr++ + " WHERE `option_id` = "
				+ dq.getLong("option_id"));
		}
		
		dq.close();
		
		dq = MageDb.getDQ();
		dq.dataQuery(queries);
		dq.close();
	}
}
