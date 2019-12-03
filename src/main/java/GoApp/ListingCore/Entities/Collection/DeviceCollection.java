package GoApp.ListingCore.Entities.Collection;

import java.util.ArrayList;
import java.util.Collection;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.Device;

public class DeviceCollection extends AbstractEntityCollection<Device> {

	@Override
	public synchronized Device getById(Long id) throws Exception {
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		ArrayList<String> wheres = new ArrayList<>();
		wheres.add("UnitID = " + id);
		
		Collection<Device> items = get(wheres);
		
		if (items.size() == 0)
			throw new Exception("Device with id - " + id + " - was not found");
		
		return new ArrayList<>(items).get(0);
	}
	

	@Override
	public Collection<Device> getAll() throws Exception {
		return get(null);
	}

	@Override
	protected void processData(DataQuery dq) throws Exception {
	}

	@Override
	protected String getSql(Collection<String> wheres) {
		
		String query = "SELECT *"
			+ " FROM `cfxb2b_db`.`units` AS `unt`"
			+ " LEFT JOIN `cfxb2b_db`.`unit_brand` AS `untBrn` USING (`UnitBrandID`)"
			+ " WHERE `UnitTypeID` IN (1, 2, 3, 4, 9)";
	
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				query = query + " AND " + where;
		}
		
		return query;
	}

	@Override
	protected Device objectify(DataQuery dq) throws Exception {
		
		String name = dq.getString("unt.Description");
		String brand = dq.getString("untBrn.Description");
		
		if (!name.contains(brand))
			name = brand + " " + name;
		
		return new Device(
				dq.getLong("UnitID"),
				dq.getString("UnitLabel"),
				name,
				dq.getString("Compatibility"),
				dq.getLong("UnitDisplayCategoryID")
			);
	}


	public Device getByCode(String code) throws Exception {
		
		ArrayList<String> wheres = new ArrayList<>();
		wheres.add("UnitLabel = '" + code + "'");
		
		Collection<Device> items = get(wheres);
		
		if (items.size() == 0)
			throw new Exception("Device with code - " + code + " - was not found");
		
		return new ArrayList<>(items).get(0);
	}
}
