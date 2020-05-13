package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Design;

public class DesignCollection extends AbstractEntityCollection<Design> {
	
	private HashMap<Long, Design> designTemp = new HashMap<>();
	
	@Override
	public Design getById(Long id, Map<String, String> options) throws Exception {

		ArrayList<String> wheres = new ArrayList<>();
		wheres.add("DesignID = " + id);
		
		Collection<Design> items = get(wheres, options);
		
		if (items.size() == 0)
			throw new Exception("Design - " + id + " - not found");
		
		return items.toArray(new Design[] {})[0];
	}

	public Collection<Design> getByIds(Collection<Long> ids) throws Exception {

		Collection<Design> items = new ArrayList<>();
		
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
		wheres.add("`DesignID` IN (" + String.join(",", idsStr) + ")");
		
		items.addAll(get(wheres, new HashMap<>()));
		if (items.size() < ids.size()) {
			throw new Exception("Designs found "+ items.size()
				+ " is less than required " + ids.size());
		}
		
		return items;
	}
	
	public Collection<Design> getByLineupID(Long lId) throws Exception {
		
		ArrayList<String> wheres = new ArrayList<>();
		wheres.add("LineupID = " + lId);
		
		Collection<Design> items = get(wheres, new HashMap<>());
		
		if (items.size() == 0)
			throw new Exception("No designs found under lineup - " + lId);
		
		return items;
	}

	@Override
	public Collection<Design> getAll(Map<String, String> options) throws Exception {
		throw new UnsupportedOperationException();
	}

	@Override
	protected String getSql(Collection<String> wheres, Map<String, String> options) {
		
		String sql = "SELECT *"
				+ " FROM headcase.tblDesignProductAvailability AS dpa"
				+ " LEFT JOIN headcase.tblDesigns AS dsn USING(DesignID)"
				+ " LEFT JOIN headcase.tblLineups AS lnp USING(LineupID)"
				+ " LEFT JOIN cfxb2b_db.lineups_brand AS lnpBrn USING(LineupID)"
				+ " WHERE"
				    + " dsn.DesignStatus = 1";

		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				sql = sql + " AND " + where;
		}
		
		return sql;
	}

	@Override
	protected void processData(DataQuery dq, Map<String, String> options) throws Exception {
		
		Long designId = dq.getLong("DesignID");
		
		if (!designTemp.containsKey(designId)) {
			
			designTemp.put(designId, new Design(dq.getLong("DesignID"),
					dq.getString("DesignLabel"),  dq.getString("DesignName"),
					dq.getBoolean("IsFloating"), dq.getLong("LineupID")));
		}
		
		Boolean isApproved = dq.getBoolean("IsApproved");
		Long brandId = dq.getLong("BrandID");
		
		if (dq.wasNull() || Brand.isHeadCaseDesigns(brandId))
			isApproved = true;
		
		designTemp.get(designId).addAvailableProduct(
				dq.getLong("ProductColorID"), isApproved);
	}

	@Override
	protected Design objectify(DataQuery dq, Map<String, String> options) throws SQLException {
		return designTemp.get(dq.getLong("DesignID"));
	}
}
