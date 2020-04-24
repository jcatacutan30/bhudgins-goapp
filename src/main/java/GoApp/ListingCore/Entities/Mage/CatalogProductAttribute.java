package GoApp.ListingCore.Entities.Mage;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Mage.DBValues.Variable;
import JLog2.JLog;

public class CatalogProductAttribute {
	
	public static final String DEVICE_CODE = "device";
	public static final String PRODUCT_KIND_CODE = "product_kind";
	
	private static Map<String, Long> all = new HashMap<>();
	private static AtomicBoolean isLoaded = new AtomicBoolean();
	
	public static void add(String attributeCode, long id) throws Exception {
		
		if (id <= 0)
			throw new Exception("Cannot add attribute with zero / negative ID");
		all.put(attributeCode, id);
	}
	
	public static long getId(String attributeCode) throws Exception {
		
		if (!isLoaded.get())
			preloadAttributes();
		
		if (!all.containsKey(attributeCode))
			throw new Exception("Attribute '" + attributeCode + "' does not exist");
		return all.get(attributeCode);
	}
	
	private static synchronized void preloadAttributes() throws Exception {
		
		if (isLoaded.get())
			return;
		
		StringBuilder sql = new StringBuilder("SELECT `attribute_code`, `attribute_id` FROM ")
				.append(MageDb.table("eav_attribute"))
				.append(" WHERE `entity_type_id` = ")
				.append(DBValues.get(Variable.CatalogProduct_EntityTypeID));
		
		JLog.debug(sql.toString());
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql.toString());
		
		while (dq.next()) {
			
			all.put(dq.getString("attribute_code"),
					dq.getLong("attribute_id"));
		}
		
		dq.close();
		
		isLoaded.lazySet(true);
	}

	public static void add(String attributeCode) throws JSchException, SQLException {
		
		Long entityTypeId = DBValues.get(
				DBValues.Variable.CatalogProduct_EntityTypeID);
		
		String sql = "SELECT * FROM " + MageDb.table("eav_attribute")
			+ " WHERE `attribute_code` = '" + attributeCode
			+ "' AND `entity_type_id` = " + entityTypeId + ";";
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql);
		
		while (dq.next()) {
			
			String code = dq.getString("attribute_code");
			Long id = dq.getLong("attribute_id");
			all.put(code, id);
		}
		
		dq.close();
	}

	public static String getCode(Long attrId) throws Exception {
		
		if (!isLoaded.get())
			preloadAttributes();
		
		for (Entry<String, Long> es : all.entrySet()) {
			if (es.getValue().equals(attrId))
				return es.getKey();
		}
		
		throw new IndexOutOfBoundsException("Index out of range: " + attrId);
	}
}
