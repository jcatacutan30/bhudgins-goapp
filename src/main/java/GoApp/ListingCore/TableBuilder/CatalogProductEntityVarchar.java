package GoApp.ListingCore.TableBuilder;

import java.util.ArrayList;
import java.util.List;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Mage.Attribute;
import JLog2.JLog;

public class CatalogProductEntityVarchar {
	
	private static Object builderLock = new Object();
			
	private static StringBuilder sqlBuilder = new StringBuilder();
	private static List<String> values = new ArrayList<>();

	private static AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {

		@Override
		protected String getInitialSql() {
			return new StringBuilder("INSERT INTO ")
				.append(MageDb.table("catalog_product_entity_varchar"))
				.append(" (`attribute_id`, `store_id`, `entity_id`, `value`)")
				.toString();
		}

		@Override
		protected StringBuilder getStringBuilder() { return sqlBuilder; }

		@Override
		protected List<String> getValues() { return values; }

		@Override
		protected String addItem(Object... item) throws Exception {
			
			Long pid = (Long) item[0];
			Attribute attr = (Attribute) item[1];
			int storeId = (int) item[2];
			String value = (String) item[3];

			getStringBuilder()
				.append(" SELECT * FROM (")
					.append("SELECT ")
						.append(attr.id()).append(" AS `attribute_id`, ")
						.append(storeId).append(" AS `store_id`, ")
						.append(pid).append(" AS `entity_id`, ?")
						.append(" AS `value`")
				.append(") AS `tmp` WHERE NOT EXISTS (")
						.append("SELECT * FROM ").append(MageDb.table("catalog_product_entity_varchar"))
						.append(" WHERE `attribute_id` = ").append(attr.id())
						.append(" AND `entity_id` = ").append(pid)
						.append(" AND `store_id` = ").append(storeId)
				.append(") UNION");
			
			return value;
		}

		@Override
		protected void query() throws Exception {
			
			getStringBuilder().delete(getStringBuilder().length() - 6,
					getStringBuilder().length())
				.append(" ON DUPLICATE KEY UPDATE `value` = VALUES(`value`)");
			
			
			try {
				DataQuery dq = MageDb.getDQ();
				dq.preparedQueryString(getStringBuilder().toString(), getValues());
				dq.close();
			} catch (Exception exc) {
				JLog.debug(getStringBuilder().toString());
				throw exc;
			}
		}
		
	};
	
	public static void add(Long productId, Attribute attribute, 
			int storeId, String value) throws Exception {
			
		synchronized(builderLock) {
			builder.add(productId, attribute,
					storeId, value);
		}
	}
	
	public static void flush() throws Exception {
		
		synchronized(builderLock) {
			builder.done();
		}
	}

}
