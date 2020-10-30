package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Model.Language;
import GoApp.ListingCore.Model.TitleCache;

public class CaseCollection extends AbstractEntityCollection<Case> implements TitleCache {
	
	private HashMap<Long, HashMap<Language,
			Collection<String>>> titlesCache = new HashMap<>();
	
	@Override
	public synchronized Case getById(Long caseId, Map<String, String> options) throws Exception {
		
		if (!cache.containsKey(caseId))
			getAll(options);
		
		if (!cache.containsKey(caseId))
			throw new Exception("Case - " + caseId + " - was not found");
		
		return cache.get(caseId);
	}

	@Override
	public synchronized Collection<Case> getAll(Map<String, String> options) throws Exception {
		return get(null, options);
	}

	public synchronized Case getByCodes(String type, String color) throws Exception {
		
		if (cache.isEmpty())
			getAll(new HashMap<>());
		
		for (Case ctc : cache.values()) {
			if (ctc.getTypeCode().equalsIgnoreCase(type)
					&& ctc.getColorCode().equalsIgnoreCase(color))
				return ctc;
		}
		
		throw new NoSuchElementException("Case - " + type + ", " + color + " was not found");
	}

	@Override
	protected String getSql(Collection<String> wheres, Map<String, String> options) {
		
		String sql = "SELECT *"
				+ " FROM `cfxb2b_db`.`uv_product_colors`"
				+ " LEFT JOIN `cfxb2b_db`.`keywords` USING(`ProductColorID`)"
				+ " LEFT JOIN `cfxb2b_db`.`products` USING(`ProductID`)"
				+ " WHERE `Keyword` IS NOT NULL";

		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				sql = sql + " AND " + where;
		}
		
		sql = sql + " GROUP BY `ProductColorID`, `LanguageID`"
				+ " ORDER BY `uv_product_colors`.`ProductCode`, `ColorCode`,"
				+ " `LanguageID`, LENGTH(`Keyword`) DESC;";
		
		return sql;
	}
	
	@Override
	protected void processData(DataQuery dq, Map<String, String> options) throws Exception {
		
		addTitle(dq.getLong("ProductColorID"),
				dq.getLong("LanguageID"),
				dq.getString("Keyword"), options);
	}
	
	@Override
	protected Case objectify(DataQuery dq, Map<String, String> options) throws SQLException {
		
		return new Case(dq.getLong("ProductColorID"),
				dq.getString("ProductCode"), dq.getString("ColorCode"),
				dq.getString("Description"), dq.getInt("FeatureImageCount"),
				dq.getBoolean("HasStrawberryImage"));
	}

	@Override
	public HashMap<Long, HashMap<Language, Collection<String>>> getTitleCache() {
		return titlesCache;
	}	
}
