package GoApp.ListingCore.Entities.Mage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.ListingCore.Model.Language;
import GoApp.ListingCore.Model.Store;
import JLog2.JLog;

public class DesignAttributeOption {
	
	public static synchronized void create(String attributeCode, Lineup lineup, Design design, int sortOrder) throws Exception {
		
		Long optionId = _getOptionId(attributeCode, design);
		
		if (optionId == 0L) {
			JLog.fine("Creating option for attribute: " + lineup.getCode() + "-" + design.getCode());
			optionId = _createOption(attributeCode, sortOrder);
		}

		JLog.fine("Setting option for " + lineup.getCode() + "-" + design.getCode());
		
		try {
			_setOptionValue(optionId, design);
			_setSwatchImage(optionId, lineup, design);
		} catch (Exception exc) {
			deleteOption(optionId);
			throw exc;
		}
	}
	
	private static void deleteOption(Long optionId) throws JSchException, SQLException {

		String sql = "DELETE FROM " + MageDb.table("eav_attribute_option")
			+ " WHERE `option_id` = " + optionId;

		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}
	
	private static synchronized void _setSwatchImage(Long optionId, Lineup lineup, Design design) throws Exception {
		
		Case defaultImageCaseType = Case.collection.getByCodes("HC", "CR");
		Device defaultImageDevice = Device.collection.getByCode("IPH11");
		
		if (!design.getAvailableProducts()
				.containsKey(defaultImageCaseType.getId())) {
			defaultImageCaseType = Case.collection.getById(
					design.getAvailableProducts().entrySet()
					.iterator().next().getKey());
		}
		
		String url = "/" + lineup.getCode() + "/" + design.getCode() + "/"
				+ defaultImageCaseType.getTypeCode() + "-" + defaultImageCaseType.getColorCode()
				+ "-" + defaultImageDevice.getCode() + "-1.jpg";
		
		String sql = "INSERT INTO " + MageDb.table("eav_attribute_option_swatch")
				+ " (`option_id`, `store_id`, `type`, `value`)"
				+ " SELECT * FROM ("
					+ " SELECT " + optionId + " AS `option_id`, 0 AS `store_id`, 1 AS `type`, '" + url + "' AS `url`"
				+ ") AS `tmp` WHERE NOT EXISTS ("
					+ " SELECT * FROM " + MageDb.table("eav_attribute_option_swatch")
					+ " WHERE `option_id` = " + optionId
				+ ")";

		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}
	
	private static synchronized void _setOptionValue(Long optionId, Design design) throws Exception {
		
		List<String> values = new ArrayList<>();

		String sql = "INSERT INTO " + MageDb.table("eav_attribute_option_value")
					+ " (`option_id`, `store_id`, `value`) ";
		
		design.loadTitles();
		HashMap<Language, Collection<String>> titles = design.getTitles();

		for (Store store : Store.values()) {
			
			sql = sql + " SELECT * FROM ("
							+ "SELECT " + optionId + " AS `option_id`, "
								+ store.getId() + " AS `store_id`, ? AS `value`"
						+ ") AS `tmp` WHERE NOT EXISTS ("
							+ " SELECT * FROM " + MageDb.table("eav_attribute_option_value")
							+ " WHERE `option_id` = " + optionId
								+ " AND `store_id` = " + store.getId()
						+ ") UNION";
			
			
			if (store.getId() == 0)
				values.add(design.getCode());
			
			else {
				
				String title = null;
				if (titles.containsKey(store.getLanguage())
						&& titles.get(store.getLanguage()).size() > 0)
					title = titles.get(store.getLanguage()).iterator().next();
				else if (titles.containsKey(Language.DEFAULT)
						&& titles.get(Language.DEFAULT).size() > 0)
					title = titles.get(Language.DEFAULT).iterator().next();
				else {
					Lineup lineup = Lineup.collection.getById(design.getLineupId());
					throw new Exception("No title found for " + lineup + " - " + design);
				}
				
				
				
				values.add(title);
			}
		}
		

		sql = sql.substring(0, sql.length() - 6);
		JLog.debug(sql);
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql, values);
		dq.close();
	}
	
	private static synchronized Long _createOption(String attributeCode, int sortOrder) throws SQLException, JSchException {

		String attributeIdSql = "(SELECT `attribute_id` FROM " + MageDb.table("eav_attribute")
			+ " WHERE `attribute_code` = '" + attributeCode + "')";

		String sql = "INSERT INTO " + MageDb.table("eav_attribute_option")
					+ " (`option_id`, `attribute_id`, `sort_order`)"
				+ " VALUES(NULL, " + attributeIdSql + ", " + sortOrder + ")";

		DataQuery dq = MageDb.getDQ();
		Collection<Long> generatedKeys = dq.dataQuery(sql, true);
		dq.close();
		
		return generatedKeys.iterator().next();
	}
	
	private static synchronized Long _getOptionId(String attributeCode, Design design) throws SQLException, JSchException {

		String attributeIdSql = "(SELECT `attribute_id` FROM " + MageDb.table("eav_attribute")
			+ " WHERE `attribute_code` = '" + attributeCode + "')";
		
		String sql = "SELECT `option_id`"
				+ " FROM " + MageDb.table("eav_attribute_option")
				+ " LEFT JOIN " + MageDb.table("eav_attribute_option_value") + " USING (`option_id`)"
				+ " WHERE `attribute_id` = " + attributeIdSql
					+ " AND `store_id` = 0"
					+ " AND `value` = '" + design.getCode() +"'";
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql);
		
		Long optionId = 0L;
		while (dq.next() && optionId == 0L)
			optionId = dq.getLong("option_id");
		
		dq.close();
		
		return optionId;
	}
}
