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
	
	public Collection<Device> getByIds(Collection<Long> ids) throws Exception {
		
		Collection<Device> items = new ArrayList<>();
		
		for (Long id : ids) {
			if (cache.containsKey(id))
				items.add(cache.get(id));
		}
		
		if (items.size() == ids.size())
			return items;
		
		Collection<String> idsStr = new ArrayList<>();
		for (Long id : ids)
			idsStr.add(id.toString());
		
		ArrayList<String> wheres = new ArrayList<>();
		wheres.add("`UnitID` IN (" + String.join(",", idsStr) + ")");
		
		items.addAll(get(wheres));
		if (items.size() < ids.size()) {
			throw new Exception("Devices found "+ items.size()
				+ " is less than required " + ids.size());
		}
		
		return items;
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
			+ " WHERE `UnitLabel` IS NOT NULL"
			+ " AND `UnitTypeID` > 0";
	
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				query = query + " AND " + where;
		}
		
		return query;
	}

	@Override
	protected Device objectify(DataQuery dq) throws Exception {
		
		String name = dq.getString("unt.Description");
		if (dq.wasNull()) {
			name = dq.getString("UnitID")
				+ " - " + dq.getString("UnitLabel");
		}
		
		String brand = dq.getString("untBrn.Description");
		if (dq.wasNull()) {
			brand = "NO BRAND";
		}
		
		if (!name.contains(brand))
			name = brand + " " + name;
		
		return new Device(
				dq.getLong("UnitID"),
				dq.getString("UnitLabel"),
				name, brand,
				dq.getString("Compatibility"),
				dq.getLong("UnitDisplayCategoryID"),
				dq.getLong("UnitTypeID")
			);
	}


	public Device getByCode(String code) throws Exception {
		
		if (cache.size() == 0)
			getAll();
		
		if (cache.values().stream().filter(d ->
				d.getCode().equalsIgnoreCase(code))
				.findAny().isEmpty()) {
			throw new Exception("Device with code - " + code + " - was not found");
		}
		
		return cache.values().stream()
				.filter(d -> d.getCode().equalsIgnoreCase(code))
				.findAny().get();
	}
}
