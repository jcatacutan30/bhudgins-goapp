package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.Collection;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.ExtraEntityType;

public class ExtraEntityTypeCollection extends AbstractEntityCollection<ExtraEntityType> {

	@Override
	public ExtraEntityType getById(Long id) throws Exception {
		
		if (cache.containsKey(id))
			return cache.get(id);
		
		get(null);

		if (cache.containsKey(id))
			return cache.get(id);
		
		throw new Exception("Entity Type with ID - " + id + " was not found");
	}

	@Override
	public Collection<ExtraEntityType> getAll() throws Exception {
		return get(null);
	}

	@Override
	protected String getSql(Collection<String> wheres) {
		
		String sql = "SELECT * FROM `cfxb2b_db`.`magento_entity_type` WHERE `EntityTypeID` > 0";
	
		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				sql = sql + " AND " + where;
		}
		
		return sql;
	}

	@Override
	protected void processData(DataQuery dq) throws Exception {
		/* Nothing */
	}

	@Override
	protected ExtraEntityType objectify(DataQuery dq) throws SQLException, Exception {
		return new ExtraEntityType(dq.getLong("EntityTypeID"), dq.getString("Code"));
	}

}
