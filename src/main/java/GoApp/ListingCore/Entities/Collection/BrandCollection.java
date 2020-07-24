package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Model.Language;
import GoApp.ListingCore.Model.TitleCache;

public class BrandCollection extends AbstractEntityCollection<Brand> implements TitleCache {

	HashMap<Long, HashMap<Language, Collection<String>>> titlesCache = new HashMap<>();
	
	@Override
	public Brand getById(Long id, Map<String, String> options) throws Exception {
		
		ArrayList<String> wheres = new ArrayList<>();
		wheres.add("BrandID = " + id);
		
		if (options.containsKey("requireTitle") &&
				options.get("requireTitle") == "true")
			wheres.add("Title IS NOT NULL");
		
		Collection<Brand> items = get(wheres, options);
		
		if (items.size() == 0)
			throw new Exception("Brand with id - " + id + " - was not found");
		
		return new ArrayList<Brand>(items).get(0);
	}

	public Collection<Brand> getByIds(Collection<Long> ids) throws Exception {

		Collection<Brand> items = new ArrayList<>();
		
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
		wheres.add("`BrandID` IN (" + String.join(",", idsStr) + ")");
		
		items.addAll(get(wheres, new HashMap<String, String>()));
		if (items.size() < ids.size()) {
			throw new Exception("Brands found "+ items.size()
				+ " is less than required " + ids.size());
		}
		
		return items;
	}


	@Override
	public Collection<Brand> getAll(Map<String, String> options) throws Exception {
		return get(null, options);
	}


	@Override
	protected String getSql(Collection<String> wheres, Map<String, String> options) {

		String query = "SELECT * FROM `cfxb2b_db`.`brands`"
				+ " LEFT JOIN `cfxb2b_db`.`brand_code` USING (`BrandID`)"
				+ " LEFT JOIN `cfxb2b_db`.`brand_titles` USING (`BrandID`)"
				+ " WHERE `BrandStatus` = 1";
		
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				query = query + " AND " + where;
		}
		
		return query;
	}

	@Override
	protected void processData(DataQuery dq, Map<String, String> options) throws Exception {
		
		addTitle(dq.getLong("BrandID"),
				dq.getLong("LanguageID"),
				dq.getString("Title"), options);
	}

	@Override
	protected Brand objectify(DataQuery dq, Map<String, String> options) throws SQLException {
		
		String code = dq.getString("Code");
		if (code == null) code = dq.getString("Label");
		
		return new Brand(
			dq.getLong("BrandID"),
			code,
			dq.getString("Name"),
			dq.getBoolean("HasMaxSizePackaging"),
			dq.getBoolean("IsCustom"),
			dq.getLong("BrandFPID"),
			dq.getBoolean("PhoneOnlyPackaging"),
			dq.getLong("PriceCategoryID"),
			dq.getBoolean("ENOnly")
		);
	}

	
	@Override
	public String getEntityName() {
		return "brand";
	}


	@Override
	public HashMap<Long, HashMap<Language, Collection<String>>> getTitleCache() {
		return titlesCache;
	}
	
}
