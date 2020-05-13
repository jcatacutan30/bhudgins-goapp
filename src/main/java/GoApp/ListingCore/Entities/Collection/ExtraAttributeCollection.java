package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.ExtraAttribute;

public class ExtraAttributeCollection extends AbstractEntityCollection<ExtraAttribute> {

	@Override
	public ExtraAttribute getById(Long id, Map<String, String> options) throws Exception {
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		get(null, options);
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		throw new Exception("Extra Attribute with ID - " + id + " was not found");
	}
	
	/**
	 * Fetches collection of ExtraAttribute by entity type id and entity id
	 * @param entityTypeID
	 * @param entityID
	 * @return Collection<ExtraAttribute>
	 * @throws Exception
	 */
	public Collection<ExtraAttribute> get(Long entityTypeID, Long entityID) throws Exception {
		
		Collection<String> wheres = new ArrayList<>();
		wheres.add("`EntityTypeID` = " + entityTypeID);
		wheres.add("`EntityID` = " + entityID);
		
		return get(wheres, new HashMap<>());
	}
	
	@Override
	public Collection<ExtraAttribute> getAll(Map<String, String> options) throws Exception {
		return get(null, options);
	}

	@Override
	protected String getSql(Collection<String> wheres, Map<String, String> options) {

		StringBuilder sql = new StringBuilder("SELECT `a`.`AttributeID`,");

		if (wheres != null && wheres.size() > 0
				&& String.join(" ", wheres).contains("Entity"))
			sql.append(" `eav`.`EntityTypeID`, `eav`.`EntityID`,");
					
		sql.append(" `a`.`Code` AS `AttributeCode`, `av`.`AttributeValueID`, `av`.`Code` AS `ValueCode`")
				.append(" FROM `cfxb2b_db`.`magento_attribute_value` AS `av`");
		
		if (wheres != null && wheres.size() > 0
				&& String.join(" ", wheres).contains("Entity"))
			sql.append(" LEFT JOIN `cfxb2b_db`.`magento_entity_attribute_value` AS `eav` USING (`AttributeValueID`)");
		
		sql.append(" LEFT JOIN `cfxb2b_db`.`magento_attribute` AS `a` USING (`AttributeID`)")
				.append(" WHERE `AttributeValueID` IS NOT NULL");
		
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				sql.append(" AND ").append(where);
		}
		
		return sql.toString();
	}

	@Override
	protected void processData(DataQuery dq, Map<String, String> options) throws Exception {
		/* Nothing */
	}

	@Override
	protected ExtraAttribute objectify(DataQuery dq, Map<String, String> options) throws SQLException, Exception {
		return new ExtraAttribute(dq.getLong("AttributeID"),
				dq.getLong("AttributeValueID"),
				dq.getString("AttributeCode"),
				dq.getString("ValueCode"));
	}

}
