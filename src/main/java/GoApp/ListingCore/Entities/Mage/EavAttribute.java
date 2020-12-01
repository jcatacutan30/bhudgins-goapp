package GoApp.ListingCore.Entities.Mage;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;

public class EavAttribute {

	private static Map<String, Long> cache = new HashMap<>();
	
	public static Long getByCode(String code) throws JSchException, SQLException {
		
		if (!cache.containsKey(code))
			loadAll();

		return cache.get(code);
	}
	
	public static void loadAll() throws JSchException, SQLException {
		
		String sql = "SELECT attribute_code, attribute_id FROM " + MageDb.table("eav_attribute");
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql);
		
		while (dq.next()) {
			cache.put(dq.getString("attribute_code"),
				dq.getLong("attribute_id"));
		}
		
		dq.close();
	}
}
