package GoApp.ListingCore.Entities.Mage;

import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.ListingCore.Model.Language;
import JLog2.JLog;

public class LineupAttribute {
	
	private static final HashMap<Language, String> designLocalization = new HashMap<>();
	
	static {
		
		designLocalization.put(Language.EN_UK, "Design");
		designLocalization.put(Language.EN_US, "Design");
		designLocalization.put(Language.DE, "Entwerfen");
		designLocalization.put(Language.IT, "Progettazione");
		designLocalization.put(Language.FR, "Design");
		designLocalization.put(Language.ES, "Diseño");
		designLocalization.put(Language.JA, "模様");
	}

	public static void create(Lineup lineup) throws Exception {

		String attributeCode = "designs_" + lineup.getCode().toLowerCase();
		_createLineupAttribute(attributeCode);
		
		Collection<Design> designs = Design.collection.getByLineupID(lineup.getId());
		
		int ctr = 0;
		for (Design design : designs)
			DesignAttributeOption.create(attributeCode, lineup, design, ctr++);
	}
	
	
	/**
	 * Create an empty attribute
	 * @param Lineup
	 * @throws SQLException 
	 * @throws JSchException 
	 */
	private static void _createLineupAttribute(String attributeCode) throws SQLException, JSchException {
			
		String sql = "INSERT IGNORE INTO " + MageDb.table("eav_attribute")
				+ "(`entity_type_id`, `attribute_code`, `backend_type`, `frontend_input`,"
					+ " `frontend_label`, `source_model`, `is_user_defined`) "
				+ " SELECT * FROM ("
					+ " SELECT 4 AS `entity_type_id`, '" + attributeCode + "' As `attribute_code`,"
							+ "'int', 'select', '" + attributeCode + "' AS `frontend_label`,"
					+ "'Magento\\\\Eav\\\\Model\\\\Entity\\\\Attribute\\\\Source\\\\Table', 1"
				+ ") AS `tmp`"
				+ " WHERE NOT EXISTS ("
					+ " SELECT * FROM " + MageDb.table("eav_attribute")
					+ " WHERE `attribute_code` = '" + attributeCode + "'" 
				+ ")";
		
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
		
		_setAttributeConfig(attributeCode);
		_attachAttributeToSet(attributeCode);
	}
	
	private static void _attachAttributeToSet(String attributeCode) throws SQLException, JSchException {
		
		String attributeIdSql = "(SELECT `attribute_id` FROM " + MageDb.table("eav_attribute")
			+ " WHERE `attribute_code` = '" + attributeCode + "')";
		
		String sql = "INSERT IGNORE INTO " + MageDb.table("eav_entity_attribute")
				+ " (`entity_type_id`, `attribute_set_id`, `attribute_group_id`, `attribute_id`)"
				+ " VALUES (4, 4, 7, " + attributeIdSql + ")";
		
		JLog.debug(sql);

		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}
	
	private static void _setAttributeConfig(String attributeCode) throws SQLException, JSchException {
		
		String attributeIdSql = "(SELECT `attribute_id` FROM " + MageDb.table("eav_attribute")
		+ " WHERE `attribute_code` = '" + attributeCode + "')";
		
		String sql = "INSERT IGNORE INTO " + MageDb.table("catalog_eav_attribute")
					+ " (`attribute_id`, is_global, is_visible, is_searchable, additional_data, is_html_allowed_on_front,"
							+ " is_used_in_grid, is_visible_in_grid, is_filterable_in_grid)"
				+ " VALUES (" + attributeIdSql + ", 1, 1, 0,"
					+ "'{\\\"swatch_input_type\\\":\\\"visual\\\",\\\"update_product_preview_image\\\":\\\"1\",\\\"use_product_image_for_swatch\\\":\\\"1\\\"}',"
					+ " 1, 0, 0, 0)";
		
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}
}
