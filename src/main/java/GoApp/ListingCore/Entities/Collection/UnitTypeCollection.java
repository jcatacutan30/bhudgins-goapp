package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Map;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.UnitType;

public class UnitTypeCollection extends AbstractEntityCollection<UnitType> {

	@Override
	public UnitType getById(Long id, Map<String, String> options) throws Exception {
		
		if (!cache.containsKey(id))
			getAll(options);
		
		if (!cache.containsKey(id))
			throw new Exception("Unit Type - " + id + " - was not found");
		
		return cache.get(id);
	}

	@Override
	public Collection<UnitType> getAll(
			Map<String, String> options) throws Exception {
		return get(null, options);
	}

	@Override
	protected String getSql(Collection<String> wheres, Map<String, String> options) {
		return "SELECT *  FROM `cfxb2b_db`.`unit_type`";
	}

	@Override
	protected void processData(DataQuery dq,
			Map<String, String> options) throws Exception {
		
	}

	@Override
	protected UnitType objectify(DataQuery dq,
			Map<String, String> options) throws SQLException, Exception {
		return new UnitType(dq.getLong("UnitTypeID"), dq.getString("Description"));
	}

}
