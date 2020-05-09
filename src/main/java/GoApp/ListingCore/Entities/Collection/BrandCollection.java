package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Model.Language;
import GoApp.ListingCore.Model.TitleCache;

public class BrandCollection extends AbstractEntityCollection<Brand> implements TitleCache {

	HashMap<Long, HashMap<Language, Collection<String>>> titlesCache = new HashMap<>();
	
	@Override
	public Brand getById(Long id) throws Exception {
		
		ArrayList<String> wheres = new ArrayList<>();
		wheres.add("BrandID = " + id);
		
		Collection<Brand> items = get(wheres);
		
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
		
		items.addAll(get(wheres));
		if (items.size() < ids.size()) {
			throw new Exception("Brands found "+ items.size()
				+ " is less than required " + ids.size());
		}
		
		return items;
	}


	@Override
	public Collection<Brand> getAll() throws Exception {
		return get(null);
	}


	@Override
	protected String getSql(Collection<String> wheres) {

		String query = "SELECT * FROM `cfxb2b_db`.`brands`"
				+ " LEFT JOIN `cfxb2b_db`.`brand_code` USING (`BrandID`)"
				+ " LEFT JOIN `cfxb2b_db`.`brand_titles` USING (`BrandID`)"
				+ " WHERE `BrandStatus` = 1 AND `Title` IS NOT NULL";
		
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				query = query + " AND " + where;
		}
		
		return query;
	}

	@Override
	protected void processData(DataQuery dq) throws Exception {
		
		addTitle(dq.getLong("BrandID"),
				dq.getLong("LanguageID"),
				dq.getString("Title"));
	}

	@Override
	protected Brand objectify(DataQuery dq) throws SQLException {
		
		return new Brand(
				dq.getLong("BrandID"),
				dq.getString("Code"),
				dq.getString("Name"),
				dq.getBoolean("HasMaxSizePackaging"),
				dq.getBoolean("IsCustom"),
				dq.getLong("BrandFPID"),
				dq.getBoolean("PhoneOnlyPackaging"),
				dq.getLong("PriceCategoryID"),
				dq.getBoolean("ENOnly"));
	}


	@Override
	public HashMap<Long, HashMap<Language, Collection<String>>> getTitleCache() {
		return titlesCache;
	}
	
}
