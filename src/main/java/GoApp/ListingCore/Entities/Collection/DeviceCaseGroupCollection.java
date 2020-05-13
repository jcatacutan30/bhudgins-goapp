package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.DeviceCaseGroup;
import GoApp.ListingCore.Model.Language;
import GoApp.ListingCore.Model.TitleCache;

public class DeviceCaseGroupCollection extends AbstractEntityCollection<DeviceCaseGroup> implements TitleCache {

	private HashMap<Long, HashMap<Language,
			Collection<String>>> titlesCache = new HashMap<>();
	
	
	@Override
	public String getEntityName() {
		return "device case group";
	}
	
	@Override
	public synchronized DeviceCaseGroup getById(Long id, Map<String, String> options) throws Exception {
		
		if (!cache.containsKey(id))
			getAll(options);
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		ArrayList<String> wheres = new ArrayList<>();
		wheres.add("GroupingID = " + id);
		
		Collection<DeviceCaseGroup> items = get(wheres, options);
		
		if (items.size() == 0)
			throw new Exception("Device with id - " + id + " - was not found");
		
		return new ArrayList<>(items).get(0);
	}
	
	@Override
	public Collection<DeviceCaseGroup> getAll(Map<String, String> options) throws Exception {
		
		Collection<String> wheres = new ArrayList<>();
		return get(wheres, options);
	}

	@Override
	protected void processData(DataQuery dq, Map<String, String> options) throws Exception {
		
		if (dq.getLong("LanguageID") == 0)
			return;
		
		addTitle(dq.getLong("GroupID"),
				dq.getLong("LanguageID"),
				dq.getString("Title"), options);
	}

	public Collection<DeviceCaseGroup> search(String qry) throws Exception {

		Collection<DeviceCaseGroup> result = new ArrayList<>();
		
		Collection<String> queries = new ArrayList<>();
		queries.add(qry);
		
		if (qry.contains("|")) {
			String[] tmp = qry.split("\\|");
			queries.clear();
			queries.addAll(Arrays.asList(tmp));
		}
		
		for (DeviceCaseGroup dc : getAll(new HashMap<>())) {
			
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
						+ " `GroupID`, `GroupingCode`, `GroupingDescription`,"
						+ " `MainUnitID`, `StaticUnitID`, `ProductColorID`,"
						+ " `untttl`.`LanguageID`, `untttl`.`Title`, `ProductID`"
					+ " FROM `cfxb2b_db`.`unit_groups` AS `untgrp`"
					+ " LEFT JOIN `cfxb2b_db`.`unit_groupings` AS `untgpg` USING (`GroupID`)"
					+ " LEFT JOIN `cfxb2b_db`.`unit_variation_titles` AS `untttl` USING (`GroupID`)"
					+ " LEFT JOIN `cfxb2b_db`.`uv_product_colors` AS `prdclr` USING (`ProductColorID`)"
					+ " WHERE LanguageID IN (1, 11)"
					+ " AND ProductColorID IN ("
						+ " SELECT `ProductColorID`"
						+ " FROM `cfxb2b_db`.`uv_product_colors`"
						+ " WHERE `ProductCode` NOT IN ('FD', '34', '37', '52', '53', '55', '69', '70', '71', '72', '76', '77', '86')"
					+ " )";
	
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				query = query + " AND " + where;
		}
		
		return query;
	}

	@Override
	protected DeviceCaseGroup objectify(DataQuery dq, Map<String, String> options) throws SQLException, Exception {
		
		return new DeviceCaseGroup(
			dq.getLong("GroupID"),
			dq.getLong("ProductColorID"),
			dq.getLong("ProductID"),
			dq.getString("GroupingCode"),
			dq.getString("GroupingDescription"),
			dq.getLong("MainUnitID"),
			dq.getLong("StaticUnitID")
		);
	}

	@Override
	public HashMap<Long, HashMap<Language, Collection<String>>> getTitleCache() {
		return titlesCache;
	}

}
