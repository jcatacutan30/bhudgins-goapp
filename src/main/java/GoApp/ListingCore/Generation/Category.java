package GoApp.ListingCore.Generation;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Brand;

public class Category {
	
	/**
	 * Map <BrandID, CategoryEntityID>
	 */
	private static Map<Long, Long> brandsCache = new HashMap<>();
	
	public static Long getId(Brand brand) throws Exception {
		
		if (!brandsCache.containsKey(brand.getId()))
			load(brand);
		
		if (!brandsCache.containsKey(brand.getId()))
			create(brand);
		
		return brandsCache.get(brand.getId());
	}
	
	private static void create(Brand brand) throws Exception {
		
		throw new Exception("Brand Category Creation Unimplemented. Cannot create category for " + brand);
	}

	private static void load(Brand brand) throws JSchException, SQLException {
		
		StringBuilder sql = new StringBuilder("SELECT * FROM")
				.append(MageDb.table("catalog_category_entity_varchar"))
				.append("WHERE `store_id` = 0")
					.append(" AND `attribute_id` = (")
						.append("SELECT `attribute_id` FROM ").append(MageDb.table("eav_attribute"))
							.append(" WHERE `attribute_code` = 'name'")
							.append(" AND `entity_type_id` = 3)")
					.append(" AND `value` = '").append(brand.getCode()).append("'");
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql.toString());
		
		while (dq.next()) {
			brandsCache.put(brand.getId(),
					dq.getLong("entity_id"));
		}
		
		dq.close();
	}
	
	
}
