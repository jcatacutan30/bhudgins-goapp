package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Map;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.ExtraEntityType;

public class ExtraEntityTypeCollection extends AbstractEntityCollection<ExtraEntityType> {

	@Override
	public ExtraEntityType getById(Long id, Map<String, String> options) throws Exception {
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		get(null, options);

		if (cache.containsKey(id))
			return cache.get(id);
		
		throw new Exception("Entity Type with ID - " + id + " was not found");
	}

	@Override
	public Collection<ExtraEntityType> getAll(Map<String, String> options) throws Exception {
		return get(null, options);
	}

	@Override
	protected String getSql(Collection<String> wheres, Map<String, String> options) {
		
		String sql = "SELECT * FROM `cfxb2b_db`.`magento_entity_type` WHERE `EntityTypeID` > 0";
	
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				sql = sql + " AND " + where;
		}
		
		return sql;
	}

	@Override
	protected void processData(DataQuery dq, Map<String, String> options) throws Exception {
		/* Nothing */
	}

	@Override
	protected ExtraEntityType objectify(DataQuery dq,
			Map<String, String> options) throws SQLException, Exception {
		return new ExtraEntityType(dq.getLong("EntityTypeID"), dq.getString("Code"));
	}

}
