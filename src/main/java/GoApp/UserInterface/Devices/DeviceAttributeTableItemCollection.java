package GoApp.UserInterface.Devices;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.Collection.AbstractEntityCollection;
import GoApp.ListingCore.Entities.Mage.CatalogProductAttribute;
import GoApp.ListingCore.Model.Store;
import JLog2.JLog;

public class DeviceAttributeTableItemCollection
		extends AbstractEntityCollection<DeviceAttributeTableItem> {

	private boolean _preloaded = false;
	
	public DeviceAttributeTableItemCollection() {
		
	}
	
	protected void __preload() throws Exception {
		__preload(false);
	}
	
	protected synchronized void __preload(boolean force) throws Exception {
		
		if (_preloaded && force == false)
			return;
		
		Map<String, Device> devices = new HashMap<>();
		for (DeviceCase dc : DeviceCase.collection.getAll())
			devices.put(dc.getDevice().getCode(), dc.getDevice());
		
		for (Device device : devices.values()) {
			DeviceAttributeTableItem itm = new DeviceAttributeTableItem(device, 0L, 0L);
			cache.put(device.getId(), itm);
		}
		
		_preloaded = true;
		
		getAll();
		
	}
	
	@Override
	protected DataQuery getConnection()
			throws JSchException {
		DataQuery dq = MageDb.getDQ();
		dq.setTimeout(60);
		return dq;
	}
	
	public DeviceAttributeTableItem getByOptionId(Long id) throws Exception {

		__preload();
		
		if (cache.values().stream().filter(dati ->
				dati.getOptionId().equals(id)).findAny().isEmpty()) {
			
			throw new Exception("DeviceAttributeTableItem with optionId - "
					+ id + " was not found");
		}
		
		return cache.values().stream().filter(dati ->
			dati.getOptionId().equals(id)).findAny().get();
	}
	
	@Override
	public DeviceAttributeTableItem getById(Long id,
			Map<String, String> options) throws Exception {

		__preload();
		
		if (!cache.containsKey(id))
			throw new Exception("Device - " + id + " - was not found");
		
		return cache.get(id);
	}

	/*
	 * Override function to preload
	 * local devices first
	 * 
	 */
	@Override
	protected Collection<DeviceAttributeTableItem>
			get (Collection<String> wheres) throws Exception {
		throw new Exception("get() is not applicable");
	}

	public Collection<DeviceAttributeTableItem> search(String q, String type, boolean refreshEAV) throws Exception {
		
		__preload(refreshEAV);
		
		Collection<DeviceAttributeTableItem> items = new ArrayList<>();
		cache.values().stream()
			.filter(f ->
				(
						q == null
						|| q.length() == 0
						|| f.getCode().toLowerCase().contains(q.toLowerCase())
						|| f.getName().toLowerCase().contains(q.toLowerCase())
				)
				&& (
						type == null
						|| type.length() == 0
						|| type.equalsIgnoreCase("All")
						|| f.getDeviceType().get().equalsIgnoreCase(type)
				)
			)
			.forEach(c -> items.add(c));
		return items;
	}

	@Override
	public Collection<DeviceAttributeTableItem> getAll(
			Map<String, String> options) throws Exception {
		super.get(null);
		return cache.values();
	}

	@Override
	protected String getSql(Collection<String> wheres,
			Map<String, String> options) {
		
		Long deviceAttributeId = null;
		
		try { deviceAttributeId = CatalogProductAttribute.getId("device"); }
		catch (Exception exc) { JLog.printStackTrace(exc); return null; }
		
		String query = "SELECT `option_id`, `store_id`, `value_id`, `value`"
				+ " FROM " + MageDb.table("eav_attribute_option_value")
				+ " LEFT JOIN " + MageDb.table("eav_attribute_option")
					+ " USING (`option_id`)"
				+ " WHERE `attribute_id` = " + deviceAttributeId
				+ " ORDER BY `store_id`";
		
		return query;
	}

	@Override
	protected void processData(DataQuery dq,
			Map<String, String> options) throws Exception {

	}

	@Override
	protected DeviceAttributeTableItem objectify(DataQuery dq,
			Map<String, String> options) throws SQLException, Exception {
		
		Long optionId = dq.getLong("option_id");
		Long valueId = dq.getLong("value_id");
		Store store = Store.getById(dq.getInt("store_id"));
		
		if (store == Store.ALL) {
			
			Device device = Device.collection
					.getByCode(dq.getString("value"));
			
			DeviceAttributeTableItem dati = getById(device.getId());
			dati.setIds(optionId, valueId);
			return dati;
		}
		
		DeviceAttributeTableItem itm = getByOptionId(optionId);
		itm.addValue(valueId, dq.getString("value"), store);
		
		return itm;
	}

}
