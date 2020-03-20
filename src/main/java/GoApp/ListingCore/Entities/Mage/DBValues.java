package GoApp.ListingCore.Entities.Mage;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import DataQuery.DataQuery;
import GoApp.MageDb;
import JLog2.JLog;

public class DBValues {

	private static Map<Variable, Long> vals = new HashMap<>();
	private static AtomicBoolean isLoaded = new AtomicBoolean();
	
	public static enum Variable { CatalogProduct_EntityTypeID, CatalogCategory_EntityTypeID };
	
	private static synchronized void prepare() {
		
		if (isLoaded.get())
			return;
		
		try {
			fetchEntityTypes();
		}
		catch (Exception exc) {
			JLog.printStackTrace(exc);
		}
		
		isLoaded.lazySet(true);
	}
	
	private static void fetchEntityTypes() throws Exception {
		
		StringBuilder sql = new StringBuilder("SELECT `entity_type_id`, `entity_type_code` FROM ")
				.append(MageDb.table("eav_entity_type"))
				.append(" WHERE `entity_type_code` IN ('catalog_category', 'catalog_product')");
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql.toString());
		
		while (dq.next()) {
			
			if (dq.getString("entity_type_code")
					.equals("catalog_category")) {
				set(Variable.CatalogCategory_EntityTypeID,
						dq.getLong("entity_type_id"));
			}
			else {
				set(Variable.CatalogProduct_EntityTypeID,
						dq.getLong("entity_type_id"));
			}
		}
		
		dq.close();
	}
	
	public static Long get(Variable vbl) {
		
		if (!isLoaded.get())
			prepare();
		
		return vals.get(vbl);
	}
	
	private static void set(Variable vbl, Long val) {
		vals.put(vbl, val);
	}
}
