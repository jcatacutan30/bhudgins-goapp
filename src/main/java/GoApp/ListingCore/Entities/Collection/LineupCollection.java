package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.Lineup;
import JLog2.JLog;

public class LineupCollection extends AbstractEntityCollection<Lineup> {

	@Override
	public Lineup getById(Long id, Map<String, String> options) throws Exception {
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		ArrayList<String> wheres = new ArrayList<>();
		wheres.add("`LineupID` = " + id);
		
		Collection<Lineup> items = get(wheres, options);
		
		if (items.size() == 0)
			throw new Exception("Lineup with id - " + id + " - was not found");
		
		return new ArrayList<>(items).get(0);
	}
	
	public Collection<Lineup> getByIds(Collection<Long> ids) throws Exception {
		
		Collection<Lineup> items = new ArrayList<>();
		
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
		wheres.add("`LineupID` IN (" + String.join(",", idsStr) + ")");
		
		items.addAll(get(wheres, new HashMap<>()));
		if (items.size() < ids.size()) {
			JLog.error("Found: " + String.join(",", idsStr));
			for (Lineup l : items) {
				JLog.error(l.getId());
			}
			throw new Exception("Lineups found "+ items.size()
				+ " is less than required " + ids.size());
		}
		
		return items;
	}

	@Override
	protected void processData(DataQuery dq, Map<String, String> options) throws Exception {
		
	}


	@Override
	public Collection<Lineup> getAll(Map<String, String> options) throws Exception {
		return get(null, options);
	}


	public Collection<Lineup> search(String qry) throws Exception {
		
		Collection<String> queries = new ArrayList<>();
		queries.add(qry);
		
		if (qry.contains("|")) {
			String[] tmp = qry.split("\\|");
			queries.clear();
			queries.addAll(Arrays.asList(tmp));
		}
		
		String query = "(";
		for (String q : queries)
			query = query + "`LineupLabel` LIKE '%" + q + "%' OR `Lineup` LIKE '%" + q + "%' OR ";

		
		ArrayList<String> wheres = new ArrayList<>();
		wheres.add(query.substring(0, query.length() - 4) + ")");
		return get(wheres, new HashMap<>());
	}
	
	@Override
	public String getSql(Collection<String> wheres, Map<String, String> options) {
		
		String sql = "SELECT * FROM `headcase`.`tblLineups`"
				+ " LEFT JOIN `cfxb2b_db`.`lineups_brand` USING (`LineupID`)"
				+ " WHERE `LineupStatus` = 1";
		
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				sql = sql + " AND " + where;
		}
		
		return sql;
	}

	@Override
	protected Lineup objectify(DataQuery dq, Map<String, String> options) throws SQLException {
		
		Long brandId = dq.getLong("BrandID");
		if (dq.wasNull()) brandId = 2L;
		
		return new Lineup(dq.getLong("LineupID"),
				dq.getString("LineupLabel"),
				dq.getString("Lineup"),
				brandId);
	}
}
