package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import DataQuery.DataQuery;
import GoApp.ListingCore.Entities.G3dCustom;

public class G3dCustomCollection extends AbstractEntityCollection<G3dCustom> {

	@Override
	public G3dCustom getById(Long id, Map<String, String> options) throws Exception {

		if (!cache.containsKey(id))
			getAll(options);
		
		if (!cache.containsKey(id))
			throw new Exception("G3dCustom - " + id + " - was not found");
		
		return cache.get(id);
	}

	@Override
	public Collection<G3dCustom> getAll(Map<String, String> options) throws Exception {
		return get(null, options);
	}

	@Override
	protected String getSql(Collection<String> wheres, Map<String, String> options) {

		String sql = "SELECT * FROM cfxb2b_db.magento_g3d_custom_items WHERE sku IS NOT NULL ";

		if (wheres != null && wheres.size() > 0) {
			for (String where : wheres)
				sql = sql + " AND " + where;
		}
		
		return sql;
	}
	
	public G3dCustom getBySku(String sku) throws Exception {
		
		if (cache.isEmpty())
			getAll(new HashMap<>());

		for (G3dCustom gc : cache.values()) {
			if (gc.getName().equals(sku))
				return gc;
		}
		
		throw new NoSuchElementException("G3dCustom - " + sku + " was not found");
	}

	@Override
	protected void processData(DataQuery dq, Map<String, String> options) throws Exception {
		// Does Nothing
	}

	@Override
	protected G3dCustom objectify(DataQuery dq, Map<String, String> options) throws SQLException, Exception {
		return new G3dCustom(dq.getLong("ID"),
				dq.getLong("G3dId"), dq.getString("Sku"));
	}

}
