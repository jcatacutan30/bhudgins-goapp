package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.Collection;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.UnitType;

public class UnitTypeCollection extends AbstractEntityCollection<UnitType> {

	@Override
	public UnitType getById(Long id) throws Exception {
		
		if (!cache.containsKey(id))
			getAll();
		
		if (!cache.containsKey(id))
			throw new Exception("Unit Type - " + id + " - was not found");
		
		return cache.get(id);
	}

	@Override
	public Collection<UnitType> getAll() throws Exception {
		return get(null);
	}

	@Override
	protected String getSql(Collection<String> wheres) {
		return "SELECT *  FROM `cfxb2b_db`.`unit_type`";
	}

	@Override
	protected void processData(DataQuery dq) throws Exception {
		
	}

	@Override
	protected UnitType objectify(DataQuery dq) throws SQLException, Exception {
		return new UnitType(dq.getLong("UnitTypeID"), dq.getString("Description"));
	}

}
