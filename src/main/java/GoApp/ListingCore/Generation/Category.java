package GoApp.ListingCore.Generation;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import javax.naming.OperationNotSupportedException;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.Configuration;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.ListingCore.Model.Listing;
import JLog2.JLog;

public class Category {
	
	private static Map<String, Long> cache = new HashMap<>();

	public static Collection<Long> getByParent(Listing parent)
			throws Exception {
		
		Collection<Long> cats = new ArrayList<>();
		
		Lineup lnp = parent.getLineup();
		Collection<String> codes = getLineupCategoryCodes(lnp.getId());
		for (String code : codes)
			cats.add(getByCode(code));
		
		Brand brn = Brand.collection.getById(lnp.getBrandId());

		if (!brn.isCustom())
			cats.add(getByCode(brn.getCode()));
		
		return cats;
	}
	
	private static Collection<String> getLineupCategoryCodes(Long lineupId) throws SQLException {
		
		Collection<String> codes = new ArrayList<>();
		
		StringBuilder sql = new StringBuilder("SELECT `Code` FROM cfxb2b_db.magento_entity_category")
				.append(" LEFT JOIN cfxb2b_db.magento_category USING (CategoryID)")
				.append("WHERE EntityTypeID = 4 and EntityID = ").append(lineupId);
		

		DataQuery dq = new DataQuery(Configuration.getString("database.local.host"),
				Configuration.getString("database.local.user"),
				Configuration.getString("database.local.password"));
		
		dq.query(sql.toString());
		
		while (dq.next())
			codes.add(dq.getString("Code"));
		
		dq.close();
		
		return codes;
	}

	public static Collection<Long> getByChild(Listing child, Lineup lnp)
			throws OperationNotSupportedException, Exception {
		
		Collection<Long> cats = new ArrayList<>();

		Collection<String> codes = getLineupCategoryCodes(lnp.getId());
		for (String code : codes)
			cats.add(getByCode(code));
		
		Brand brn = Brand.collection.getById(lnp.getBrandId());
		
		if (brn.isCustom()) {
			
			if (child.isG3dCustom())
				cats.add(getByCode("CYO"));
			
			cats.add(getByCode("Create Your Own"));
		}
		else {
//			Long brandCatId = getByCode(brn.getCode());
//			
//			if (brandCatId != null)
//				cats.add(brandCatId);
//			else JLog.error("No Brand Category found for " + lnp.getCode());
		}
	
		return cats;
	}
	
	public static Long getByCode(String code) throws Exception {
		
		if (!cache.containsKey(code)) {
			
			load(code);
			if (!cache.containsKey(code))
				throw new Exception("Unable to find category: " + code);
		}

		return cache.get(code);
	}
	
	public static Long _getBrand(Brand brand) throws Exception {
		return getByCode(brand.getCode());
	}

	private static void load(String code) throws JSchException, SQLException {
		
		StringBuilder sql = new StringBuilder("SELECT * FROM ")
				.append(MageDb.table("catalog_category_entity_varchar"))
				.append("WHERE `store_id` = 0")
					.append(" AND `attribute_id` = (")
						.append("SELECT `attribute_id` FROM ").append(MageDb.table("eav_attribute"))
							.append(" WHERE `attribute_code` = 'name'")
							.append(" AND `entity_type_id` = 3)")
					.append(" AND `value` = '").append(code).append("'");
		
		JLog.debug(sql.toString());
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql.toString());
		
		while (dq.next()) {
			cache.put(code, dq.getLong("entity_id"));
		}
		
		dq.close();
	}
	
	
}
