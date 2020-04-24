package GoApp.ListingCore.Entities.Mage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.ExtraAttribute;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.ListingCore.Entities.Mage.DBValues.Variable;
import GoApp.ListingCore.Model.Language;
import GoApp.ListingCore.Model.Listing;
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
	
	public static String getLineupAttributeCode(String lineupCode) {
		return "designs_" + lineupCode.toLowerCase();
	}
	
	private static void _copyDefaultAttributeSet(String attributeSetCode) throws SQLException, JSchException {

		JLog.info("Copying Default Attribute Set: " + attributeSetCode);
		
		StringBuilder sql = new StringBuilder("INSERT IGNORE INTO ").append(MageDb.table("eav_entity_attribute"))
				.append(" (`entity_type_id`, `attribute_set_id`, `attribute_group_id`, `attribute_id`) SELECT")
				.append(" `entity_type_id`, (SELECT `attribute_set_id` FROM ").append(MageDb.table("eav_attribute_set"))
				.append(" WHERE `attribute_set_name` = '").append(attributeSetCode)
				.append("' AND `entity_type_id` = ").append(DBValues.get(Variable.CatalogProduct_EntityTypeID))
				.append(") AS `attribute_set_id`, (SELECT `attribute_group_id` FROM ").append(MageDb.table("eav_attribute_group"))
				.append(" WHERE `attribute_set_id` = (SELECT `attribute_set_id` FROM ").append(MageDb.table("eav_attribute_set"))
				.append(" WHERE `attribute_set_name` = '").append(attributeSetCode)
				.append("') AND `attribute_group_code` = 'product-details') AS `attribute_group_id`,")
				.append(" `attribute_id` FROM (SELECT * FROM ").append(MageDb.table("eav_entity_attribute"))
				.append(" WHERE `attribute_set_id` = (SELECT `attribute_set_id` FROM ").append(MageDb.table("eav_attribute_set"))
				.append(" WHERE `attribute_set_name` = 'Default' AND `entity_type_id` = ")
				.append(DBValues.get(Variable.CatalogProduct_EntityTypeID)).append(")) AS `tmp`;");

		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql.toString());
		dq.close();
	}

	public static void create(Lineup lineup, Collection<Listing> children) throws Exception {

		String lineupAttributeCode = getLineupAttributeCode(lineup.getCode());
		_createLineupAttribute(lineupAttributeCode);
		_createLineupAttributeSet(lineup.getCode());
		_createLineupAttributeGroup(lineup.getCode());
		_copyDefaultAttributeSet(lineup.getCode());
		
		Collection<ExtraAttribute> eas = new ArrayList<>();
		eas.addAll(lineup.getExtraAttributes());
		eas.addAll(Brand.collection.getById(lineup.getBrandId()).getExtraAttributes());
		for (Listing child : children) {
			eas.addAll(child.getDesign().getExtraAttributes());
			eas.addAll(child.getDevice().getDevice().getExtraAttributes());
		}
		
		Collection<String> attributeCodes = new ArrayList<>();
		attributeCodes.add(lineupAttributeCode);
		attributeCodes.add("device");
		attributeCodes.add("product_kind");
		attributeCodes.add("device_brand");
		
		for (ExtraAttribute ea : eas) {
			if (!attributeCodes.contains(ea.getAttributeCode()))
				attributeCodes.add(ea.getAttributeCode());
		}

		for (String attributeCode : attributeCodes) {
			JLog.info("Attach Attribute To Set " + lineup.getCode() + ": " + attributeCode);
			_attachAttributeToSet(lineup.getCode(), attributeCode);
		}
		
		Collection<Design> designs = Design.collection.getByLineupID(lineup.getId());
		
		Collection<String> childrenDesigns = new ArrayList<>();
		for (Listing child : children) {
			String cde = child.getDesign().getCode();
			if (!childrenDesigns.contains(cde))
				childrenDesigns.add(cde);
		}
		
		Collection<Design> remove = new ArrayList<>();
		for (Design dsn : designs) {
			if (!childrenDesigns.contains(dsn.getCode()))
				remove.add(dsn);
		}
		
		for (Design dsn : remove)
			designs.remove(dsn);
		
		childrenDesigns.clear();
		remove.clear();
		
		
		int ctr = 0;
		for (Design design : designs)
			DesignAttributeOption.create(lineupAttributeCode, lineup, design, ctr++);
	}
	
	private static synchronized void _createLineupAttributeGroup(String lineupCode) throws SQLException, JSchException {

		JLog.info("Creating Lineup Attribute Group: " + lineupCode);
		
		String sql = new StringBuilder("INSERT IGNORE INTO ").append(MageDb.table("eav_attribute_group"))
				.append(" (`attribute_set_id`, `attribute_group_name`, `sort_order`, `default_id`, `attribute_group_code`, `tab_group_code`) SELECT ")
				.append(" (SELECT `attribute_set_id` FROM ").append(MageDb.table("eav_attribute_set")).append(" WHERE `attribute_set_name` = '")
					.append(lineupCode).append("'), `attribute_group_name`, `sort_order`, `default_id`, `attribute_group_code`, `tab_group_code` FROM ")
				.append(MageDb.table("eav_attribute_group")).append(" WHERE `attribute_set_id` = 4")
				.toString();
	
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}
	
	private static synchronized void _createLineupAttributeSet(String lineupCode) throws JSchException, SQLException {
		
		JLog.info("Creating Lineup Attribute Set: " + lineupCode);
		
		String sql = new StringBuilder("INSERT IGNORE INTO ").append(MageDb.table("eav_attribute_set"))
				.append("(`entity_type_id`, `attribute_set_name`, `sort_order`) VALUES")
				.append(" (4, '").append(lineupCode).append("',").append(" 0)").toString();
		
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}
	
	
	/**
	 * Create an empty attribute
	 * @param Lineup
	 * @throws SQLException 
	 * @throws JSchException 
	 */
	private static synchronized void _createLineupAttribute(String attributeCode) throws SQLException, JSchException {
		
		JLog.info("Creating Lineup Attribute: " + attributeCode);
			
		String sql = new StringBuilder("INSERT IGNORE INTO ").append(MageDb.table("eav_attribute"))
				.append("(`entity_type_id`, `attribute_code`, `backend_type`, `frontend_input`,")
				.append(" `frontend_label`, `source_model`, `is_user_defined`) VALUES")
				.append(" (4, '").append(attributeCode).append("',").append("'int', 'select', '")
				.append(attributeCode).append("',").append("'Magento\\\\Eav\\\\Model\\\\Entity\\\\Attribute\\\\Source\\\\Table'")
				.append(", 1)").toString();
		
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
		
		_setAttributeConfig(attributeCode);
		
		CatalogProductAttribute.add(attributeCode);
	}
	
	private static synchronized void _attachAttributeToSet(String attributeSetCode, String attributeCode) throws JSchException, SQLException {
		
		JLog.debug(" - - - - - - - - - - Adding Attribute " + attributeCode + " to " + attributeSetCode);
		
		StringBuilder sql = new StringBuilder("INSERT IGNORE INTO ").append(MageDb.table("eav_entity_attribute"))
				.append(" (`entity_type_id`, `attribute_set_id`, `attribute_group_id`, `attribute_id`)")
				.append(" SELECT 4, (SELECT `attribute_set_id` FROM ").append(MageDb.table("eav_attribute_set"))
					.append(" WHERE `attribute_set_name` = '").append(attributeSetCode).append("') AS `attribute_set_id`,")
				.append(" (SELECT `attribute_group_id` FROM ").append(MageDb.table("eav_attribute_group"))
					.append(" WHERE `attribute_set_id` = (SELECT `attribute_set_id` FROM ").append(MageDb.table("eav_attribute_set"))
						.append(" WHERE `attribute_set_name` = '").append(attributeSetCode).append("') AND `attribute_group_code` = 'product-details')")
				.append(" AS `attribute_group_id`, (SELECT `attribute_id` FROM ").append(MageDb.table("eav_attribute"))
					.append(" WHERE `attribute_code` = '").append(attributeCode).append("')");
	
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql.toString());
		dq.close();
	}
	
//	private static synchronized void _attachLineupAttributeToSet(String lineupCode) throws SQLException, JSchException {
//		
//		String attributeIdSql = "(SELECT `attribute_id` FROM " + MageDb.table("eav_attribute")
//			+ " WHERE `attribute_code` = '" + getLineupAttributeCode(lineupCode) + "')";
//		
//		StringBuilder sql = new StringBuilder("INSERT IGNORE INTO ").append(MageDb.table("eav_entity_attribute"))
//				.append(" (`entity_type_id`, `attribute_set_id`, `attribute_group_id`, `attribute_id`)")
//				
//				.append(" SELECT 4, (SELECT `attribute_set_id` FROM ").append(MageDb.table("eav_attribute_set"))
//						.append(" WHERE `attribute_set_name` = '").append(lineupCode).append("') AS `attribute_set_id`,")
//					.append(" (SELECT `attribute_group_id` FROM ").append(MageDb.table("eav_attribute_group"))
//						.append(" WHERE `attribute_set_id` = (SELECT `attribute_set_id` FROM ").append(MageDb.table("eav_attribute_set"))
//							.append(" WHERE `attribute_set_name` = '").append(lineupCode).append("') AND `attribute_group_code` = 'product-details')")
//					.append(" AS `attribute_group_id`, ").append(attributeIdSql);
//	
//		DataQuery dq = MageDb.getDQ();
//		dq.dataQuery(sql.toString());
//		dq.close();
//	}
	
	private static synchronized void _setAttributeConfig(String attributeCode) throws SQLException, JSchException {
		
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
