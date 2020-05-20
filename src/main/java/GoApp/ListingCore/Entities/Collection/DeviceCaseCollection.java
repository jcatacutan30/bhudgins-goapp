package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.DeviceCase;

public class DeviceCaseCollection extends AbstractEntityCollection<DeviceCase> {

	@Override
	public synchronized DeviceCase getById(Long id, Map<String, String> options) throws Exception {
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		getAll(options);
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		ArrayList<String> wheres = new ArrayList<>();
		wheres.add("GroupingID = " + id);
		
		Collection<DeviceCase> items = get(wheres, options);
		
		if (items.size() == 0)
			throw new Exception("Device with id - " + id + " - was not found");
		
		return new ArrayList<>(items).get(0);
	}

	public Collection<DeviceCase> getByCaseAndDevice(Long cid, Long did) throws Exception {
		
		if (cache.values().stream().filter(dc -> dc.getCase().getId() == cid
				&& dc.getDevice().getId() == did).count() > 0) {
			
			return cache.values().stream().filter(dc -> dc.getCase().getId() == cid
					&& dc.getDevice().getId() == did).collect(Collectors.toList());
		}

		Collection<String> wheres = new ArrayList<>();
		wheres.add("`ProductColorID` = " + cid);
		wheres.add("`UnitID` = " + did);
	
		return get(wheres, new HashMap<>());
	}
	
	@Override
	public Collection<DeviceCase> getAll(Map<String, String> options) throws Exception {
		
		Collection<String> wheres = new ArrayList<>();
		wheres.add("ProductCode NOT IN ('FD', '34', '37', '52', '53', '55', '69', '70', '71', '72', '76', '77', '86', '88', '89', '90')");
		
		return get(wheres, new HashMap<>());
	}

	@Override
	protected void processData(DataQuery dq, Map<String, String> options) throws Exception {	}

	public Collection<DeviceCase> search(String qry) throws Exception {

		Collection<DeviceCase> result = new ArrayList<>();
		
		Collection<String> queries = new ArrayList<>();
		queries.add(qry);
		
		if (qry.contains("|")) {
			String[] tmp = qry.split("\\|");
			queries.clear();
			queries.addAll(Arrays.asList(tmp));
		}
		
		for (DeviceCase dc : getAll(new HashMap<>())) {
			
			boolean add = false;
			for (String query : queries) {
				if (dc.toString().toUpperCase().contains(query.toUpperCase()))
					add = true;
			}
			
			if (add) result.add(dc);
		}
		
		return result;
	}
	
	@Override
	protected String getSql(Collection<String> wheres, Map<String, String> options) {
		
		String query = "SELECT"
				+ " `GroupingID`,"
				+ " `WeightLbs`,"
				+ " `UnitLabel`,"
				+ " `unt`.`Description`,"
				+ " `Compatibility`,"
				+ " `UnitID`,"
				+ " `MainUnitID`,"
				+ " `StaticUnitID`,"
				+ " REPLACE(CONCAT(\"H\", prdclr.ProductCode, prdclr.ColorCode), \"HHCCR\", \"HC\") AS `ProductColorCode`,"
				+ " `ProductColorID`,"
				+ " `ProductCode`,"
				+ " `ColorCode`,"
				+ " `prdclr`.`Description`,"
				+ " `HasStrawberryImage`"
			+ " FROM `cfxb2b_db`.`unit_groupings`"
			+ " LEFT JOIN `cfxb2b_db`.`units` AS `unt` USING (`UnitID`)"
			+ " LEFT JOIN `cfxb2b_db`.`unit_groups` AS `untgrp` USING (`GroupID`)"
			+ " LEFT JOIN `cfxb2b_db`.`uv_product_colors` AS `prdclr` USING (`ProductColorID`)"
			+ " WHERE `UnitStatusID` IN (1, 2)"
				+ " AND `ProductCode` IS NOT NULL";
	
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				query = query + " AND " + where;
		}
		
		return query;
	}

	@Override
	protected DeviceCase objectify(DataQuery dq, Map<String, String> options) throws SQLException, Exception {
		
		return new DeviceCase(
			dq.getLong("GroupingID"),
			dq.getLong("ProductColorID"),
			dq.getLong("UnitID")
		);
	}

}
