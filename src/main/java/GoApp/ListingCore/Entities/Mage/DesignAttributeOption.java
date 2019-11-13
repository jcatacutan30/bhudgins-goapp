package GoApp.ListingCore.Entities.Mage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.ListingCore.Model.Language;
import GoApp.ListingCore.Model.Store;
import JLog2.JLog;

public class DesignAttributeOption {
	
	public static Long create(Long attributeId, Lineup lineup, Design design, int sortOrder) throws Exception {
		
		Long optionId = _getOptionId(attributeId, design);
		
		if (optionId <= 0L) {

			JLog.fine("Creating option for attribute: " + lineup.getCode() + "-" + design.getCode());
			optionId = _createOption(attributeId, sortOrder);
			
			JLog.fine("Setting option for " + lineup.getCode() + "-" + design.getCode());
			_setOptionValue(optionId, design);
			_setSwatchImage(optionId, lineup, design);
		}
		
		return optionId;
	}
	
	private static void _setSwatchImage(Long optionId, Lineup lineup, Design design) throws SQLException, JSchException {
		
		String url = "/" + lineup.getCode() + "/" + design.getCode() + "/HC-CR-IPH11-1.jpg";
		String sql = "INSERT IGNORE INTO " + MageDb.table("eav_attribute_option_swatch")
				+ " (`option_id`, `store_id`, `type`, `value`) VALUES"
				+ " (" + optionId + ", 0, 1, '" + url + "')";

		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}
	
	private static void _setOptionValue(Long optionId, Design design) throws Exception {
		
		List<String> values = new ArrayList<>();

		String sql = "INSERT IGNORE INTO " + MageDb.table("eav_attribute_option_value")
					+ " (`option_id`, `store_id`, value)"
				+ " VALUES (" + optionId + ", 0, ?)";
		
		values.add(design.getCode());

		for (Entry<Language, Collection<String>> entry : design.getTitles().entrySet()) {
			
			Store store = Store.getByLanguage(entry.getKey());
			sql = sql + ", (" + optionId + ", " + store.getId() + ", ?)";
			values.add(entry.getValue().iterator().next());
		}
		

		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql, values);
		dq.close();
	}
	
	private static Long _createOption(Long attributeId, int sortOrder) throws SQLException, JSchException {

		String sql = "INSERT INTO " + MageDb.table("eav_attribute_option")
					+ " (`option_id`, `attribute_id`, `sort_order`)"
				+ " VALUES(NULL, " + attributeId + ", " + sortOrder + ")";

		DataQuery dq = MageDb.getDQ();
		Collection<Long> generatedKeys = dq.dataQuery(sql, true);
		dq.close();
		
		return generatedKeys.iterator().next();
	}
	
	private static Long _getOptionId(Long attributeId, Design design) throws SQLException, JSchException {

		String sql = "SELECT `option_id`"
				+ " FROM " + MageDb.table("eav_attribute_option")
				+ " LEFT JOIN " + MageDb.table("eav_attribute_option_value") + " USING (`option_id`)"
				+ " WHERE `attribute_id` = " + attributeId
					+ " AND `store_id` = 0"
					+ " AND `value` = '" + design.getCode() +"'";
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql);
		
		Long optionId = 0L;
		while (dq.next())
			optionId = dq.getLong("option_id");
		
		dq.close();
		
		return optionId;
	}
}
