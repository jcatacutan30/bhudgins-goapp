package GoApp.ListingCore.Entities.Mage.Collection;

import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Collection.AbstractEntityCollection;
import GoApp.ListingCore.Entities.Mage.DeviceAttributeOption;
import GoApp.ListingCore.Model.Store;

public class DeviceAttributeOptionCollection extends AbstractEntityCollection<DeviceAttributeOption> {

	public static final String SQL_GET_ATTRIBUTE_ID = "(SELECT `attribute_id` FROM "
			+ MageDb.table("eav_attribute") + " WHERE `attribute_code` = 'device')";
	
	@Override
	public DeviceAttributeOption getById(Long id) throws Exception {
		
		for (DeviceAttributeOption dao : getAll()) {
			if (dao.getOptionId() == id)
				return dao;
		}
		
		throw new Exception("Device Attribute Option with ID - " + id + " - was not found");
	}


	public DeviceAttributeOption getByCode(String value) throws Exception {
		
		for (DeviceAttributeOption dao : getAll()) {
			if (dao.getCode().equalsIgnoreCase(value))
				return dao;
		}
		
		return null;
	}

	@Override
	public Collection<DeviceAttributeOption> getAll() throws Exception {

		String sql = "SELECT * FROM " + MageDb.table("eav_attribute_option")
				+ " LEFT JOIN " + MageDb.table("eav_attribute_option_value") + " USING (`option_id`)"
				+ " WHERE `attribute_id` = " + SQL_GET_ATTRIBUTE_ID + " ORDER BY `store_id`";

		Map<Long, DeviceAttributeOption> items = new HashMap<>();

		DataQuery dq = MageDb.getDQ();
		dq.query(sql);
		
		while (dq.next()) {

			DeviceAttributeOption dao = objectify(dq);
			
			if (dao.getStoreId() == 0L)
				items.put(dao.getOptionId(), dao);
			
			else
				items.get(dao.getOptionId()).addChild(dao);
			
		}
		
		dq.close();
		
		return items.values();
	}
	

	@Override
	protected String getSql(Collection<String> wheres) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected void processData(DataQuery dq) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected DeviceAttributeOption objectify(DataQuery dq) throws SQLException, Exception {

		Long optionId = dq.getLong("option_id");
		Long storeId = dq.getLong("store_id");
		
		return new DeviceAttributeOption(
				optionId, dq.getLong("value_id"),
				storeId, dq.getString("value"));
	}

	public void add(String value, String name) throws SQLException, JSchException {
		
		String sql = "INSERT INTO " + MageDb.table("eav_attribute_option")
				+ "(`attribute_id`, `sort_order`) VALUES "
			+ "(" + SQL_GET_ATTRIBUTE_ID + ", 0)";

		DataQuery dq = MageDb.getDQ();
		Collection<Long> generatedKeys = dq.dataQuery(sql, true);
		dq.close();
		
		Long optionId = generatedKeys.iterator().next();
		
		sql = "INSERT INTO " + MageDb.table("eav_attribute_option_value")
				+ "(`option_id`, `store_id`, `value`) VALUES "
			+ "(" + optionId + ", " + 0 + ", '" + value + "')";

		for (Store store : Store.values())
			sql = sql + ", (" + optionId + ", " + store.getId() + ", '" + name + "')";
		
		dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}

}
