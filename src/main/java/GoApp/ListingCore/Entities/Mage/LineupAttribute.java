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

	public static Long create(Lineup lineup) throws Exception {
		
		JLog.fine("Creating lineup attribute: " + lineup.getCode());

		String attributeCode = "designs_" + lineup.getCode().toLowerCase();
		Long attributeId = _createLineupAttribute(attributeCode);
		
		Collection<Design> designs = Design.collection.getByLineupID(lineup.getId());
		
		int ctr = 0;
		for (Design design : designs)
			DesignAttributeOption.create(attributeId, lineup, design, ctr++);
		
		JLog.fine("Lineup attribute created: " + attributeId);
		return attributeId;
	}
	
	
	/**
	 * Create an empty attribute
	 * @param Lineup
	 * @return Long attribute_id
	 * @throws SQLException 
	 * @throws JSchException 
	 */
	private static Long _createLineupAttribute(String attributeCode) throws SQLException, JSchException {
		
		Long attributeId = _getLineupAttributeId(attributeCode);
		
		if (attributeId == 0L) {
			
			JLog.fine("Creating " + attributeCode + " attribute");
			
			String sql = "INSERT INTO " + MageDb.table("eav_attribute")
					+ "(`entity_type_id`, `attribute_code`, `backend_type`, `frontend_input`,"
						+ " `frontend_label`, `source_model`, `is_user_defined`) "
					+ " VALUES (4, '" + attributeCode + "', 'int', 'select', '" + attributeCode + "',"
						+ "'Magento\\\\Eav\\\\Model\\\\Entity\\\\Attribute\\\\Source\\\\Table', 1)";
			
			DataQuery dq = MageDb.getDQ();
			Collection<Long> generatedKeys = dq.dataQuery(sql, true);
			attributeId = generatedKeys.iterator().next();
			
			dq.close();
			
		}

		JLog.fine("Setting " + attributeCode + " attribute");
		_setAttributeConfig(attributeId);
		_attachAttributeToSet(attributeId); 
		
		return attributeId;
	}
	
	private static void _attachAttributeToSet(Long attributeId) throws SQLException, JSchException {
		
		String sql = "INSERT IGNORE INTO " + MageDb.table("eav_entity_attribute")
				+ " (`entity_type_id`, `attribute_set_id`, `attribute_group_id`, `attribute_id`)"
				+ " VALUES (4, 4, 7, " + attributeId + ")";
		
		JLog.debug(sql);

		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}
	
	private static void _setAttributeConfig(Long attributeId) throws SQLException, JSchException {
		
		String sql = "INSERT IGNORE INTO " + MageDb.table("catalog_eav_attribute")
					+ " (`attribute_id`, is_global, is_visible, is_searchable, additional_data, is_html_allowed_on_front,"
							+ " is_used_in_grid, is_visible_in_grid, is_filterable_in_grid)"
				+ " VALUES (" + attributeId + ", 1, 1, 0,"
					+ "'{\\\"swatch_input_type\\\":\\\"visual\\\",\\\"update_product_preview_image\\\":\\\"1\",\\\"use_product_image_for_swatch\\\":\\\"1\\\"}',"
					+ " 1, 1, 1, 1)";
		
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}
	
	private static Long _getLineupAttributeId(String attributeCode) throws SQLException, JSchException {

		Long attributeId = 0L;
		
		String sql = "SELECT `attribute_id`"
				+ " FROM " + MageDb.table("eav_attribute")
				+ " WHERE `attribute_code` = '" + attributeCode + "'";
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql);
		
		while (dq.next())
			attributeId = dq.getLong("attribute_id");
		
		dq.close();
		
		return attributeId;
	}
}
