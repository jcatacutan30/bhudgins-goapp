package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Map;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.ExtraEav;

public class ExtraEavCollection extends AbstractEntityCollection<ExtraEav> {

	@Override
	public ExtraEav getById(Long id, Map<String, String> options) throws Exception {
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		get(null, options);
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		throw new Exception("ExtraEav with id " + id + " does not exist");
	}

	@Override
	public Collection<ExtraEav> getAll(Map<String, String> options) throws Exception {
		return get(null, options);
	}

	@Override
	protected String getSql(Collection<String> wheres, Map<String, String> options) {
		
		StringBuilder sql = new StringBuilder("SELECT * FROM `cfxb2b_db`.`magento_entity_attribute_value` AS `eav`")
//				.append(" LEFT JOIN (")
//				.append(" SELECT '4' AS `EntityTypeID`, `LineupID` AS `EntityID`,")
//					.append(" `Lineup` AS `Description`, `LineupLabel` AS `EntityCode` FROM `headcase`.`tblLineups`")
//					.append(" UNION SELECT  '8' AS `EntityTypeID`, `BrandID` AS `EntityID`,")
//					.append(" `Name` AS `Description`, `Label` AS `EntityCode` FROM `cfxb2b_db`.`brands`")
//					.append(" UNION SELECT '2' AS `EntityTypeID`, `DesignID` AS `EntityID`,")
//					.append(" `DesignName` AS `Description`, `DesignLabel` AS `EntityCode` FROM `headcase`.`tblDesigns`")
//					.append(" UNION SELECT '6' AS `EntityTypeID`, `UnitID` AS `EntityID`,")
//					.append(" `Description`, `UnitLabel` AS `EntityCode` FROM `cfxb2b_db`.`units`")
//				.append(" ) AS `e` ON (`eav`.`EntityID` = `e`.`EntityID` AND `eav`.`EntityTypeID` = `e`.`EntityTypeID`)")
				.append(" WHERE `eav`.`EntityTypeID` IS NOT NULL");
;
		
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				sql.append(" AND ").append(where);
		}
		
		return sql.toString();
	}

	@Override
	protected void processData(DataQuery dq, Map<String, String> options) throws Exception { /* Nothing */ }

	@Override
	protected ExtraEav objectify(DataQuery dq, Map<String, String> options) throws SQLException, Exception {

		return new ExtraEav(
				dq.getLong("EntityAttributeValueID"),
				dq.getLong("EntityTypeID"),
				dq.getLong("EntityID"),
				dq.getLong("AttributeValueID"));
	}

}
