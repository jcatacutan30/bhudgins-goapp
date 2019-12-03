package GoApp.ListingCore.TableBuilder;

import java.util.ArrayList;
import java.util.List;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Mage.Attribute;
import JLog2.JLog;

public class CatalogProductEntityVarchar {
	
	private static final Object builderLock = new Object();
			
	private static StringBuilder sqlBuilder = new StringBuilder();
	private static List<String> values = new ArrayList<>();

	private static AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {

		@Override
		protected String getInitialSql() {
			return new StringBuilder("INSERT INTO ")
				.append(MageDb.table("catalog_product_entity_varchar"))
				.append(" (`attribute_id`, `store_id`, `entity_id`, `value`) VALUES")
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
				.append(" (")
					.append(attr.id()).append(", ")
					.append(storeId).append(", ")
					.append(pid).append(", ?")
				.append("),");
			
			return value;
		}

		@Override
		protected void query() throws Exception {
			
			getStringBuilder().delete(getStringBuilder().length() - 1,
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
	
	public static synchronized void add(Long productId, Attribute attribute, 
			int storeId, String value) throws Exception {
			
		synchronized(builderLock) {
			builder.add(productId, attribute,
					storeId, value);
		}
	}
	
	public static synchronized void flush() throws Exception {
		
		synchronized(builderLock) {
			builder.done();
		}
	}

}
