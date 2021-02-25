package GoApp.ListingCore.Generation;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import javax.naming.OperationNotSupportedException;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Mage.CatalogProductAttribute;
import GoApp.ListingCore.Entities.Mage.CatalogProductEntity;
import GoApp.ListingCore.Generation.GenerationConfig.DataType;
import GoApp.ListingCore.Model.Listing;
import GoApp.ListingCore.TableBuilder.AbstractSqlBuilder;
import GoApp.UserInterface.GoApp;
import JLog2.JLog;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;;

public class CatalogProductWorker extends AbstractWorker<Listing> {

	public CatalogProductWorker(AbstractFacilitator<Listing> facilitator) {
		super(facilitator, true, 1);
	}

	@Override
	protected void process(Listing item) throws Exception { }
	
	

	@Override
	protected void processBatch(Collection<Listing> items) throws Exception {
		
		try { _processBatch(items); }
		catch (Exception exc) {
			for (Listing item : items)
				item.addError(exc);
			throw exc;
		}
	}
	
	private void _processBatch(Collection<Listing> items) throws Exception {
		
		try {
			
			if (GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_ENTITY))
				insertCatalogProductEntity(items);
			
			attachProductIds(items);
			
			for (Listing item : items)
				item.listingProgress.incrementProgress();
			
			
			List<Future<Object>> futures = new ArrayList<>();
			
			futures.add(GoApp.getExecutor().submit(new Callable<Object>() {
				public Object call() throws Exception {
					
					if (GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_WEBSITE))
						insertCatalogProductWebsite(items);
					
					if (GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_SUPER_ATTRIBUTE))
						insertCatalogProductSuperAttribute(items);
					
					if (GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_SUPER_ATTRIBUTE_LABEL))
						insertCatalogProductSuperAttributeLabel(items);
					
					for (Listing item : items)
						item.listingProgress.incrementProgress();
					
					return null;
				}
			}));
			
			futures.add(GoApp.getExecutor().submit(new Callable<Object>() {
				public Object call() throws Exception {
					
					if (GenerationConfig.isIncluded(DataType.CATALOG_INVENTORY_STOCK_ITEM))
						insertCatalogInventoryStockItem(items);

					if (GenerationConfig.isIncluded(DataType.CATALOG_INVENTORY_STOCK_STATUS_REPLICA))
						insertCatalogInventoryStockStatusReplica(items);

					if (GenerationConfig.isIncluded(DataType.CATALOG_INVENTORY_STOCK_STATUS))
						insertCatalogInventoryStockStatus(items);
					
					for (Listing item : items)
						item.listingProgress.incrementProgress();
					
					return null;
				}
			}));
			

			futures.add(GoApp.getExecutor().submit(new Callable<Object>() {
				public Object call() throws Exception {
					
					if (GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_SUPER_LINK))
						insertCatalogProductSuperLink(items);
					
					if (GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_RELATION))
						insertCatalogProductRelation(items);
					
					for (Listing item : items)
						item.listingProgress.incrementProgress();
					
					return null;
				}
			}));
			

			futures.add(GoApp.getExecutor().submit(new Callable<Object>() {
				public Object call() throws Exception {
					
					if (GenerationConfig.isIncluded(DataType.CATALOG_CATEGORY_PRODUCT))
						insertCatalogCategoryProduct(items);
					
					for (Listing item : items)
						item.listingProgress.incrementProgress();
					
					return null;
				}
			}));
			
			
			boolean isDone = false;
			while (!isDone) {
				isDone = true;
				for (Future<Object> future : futures) {
					if (!future.isDone()) isDone = false;
					else future.get();
				}
			}
		}
		catch (Exception exc) {
			JLog.printStackTrace(exc);
			throw exc;
		}
	}
	
	private void attachProductIds(Collection<Listing> items) throws Exception {
		
		Map<String, Long> skuIds = new HashMap<>();

		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("SELECT `entity_id`, `sku` FROM ")
						.append(MageDb.table("catalog_product_entity"))
						.append(" WHERE").toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... item) throws Exception {
				 
				getStringBuilder()
					.append(" `sku` LIKE '%-").append(item[0])
					.append("-%'  OR `sku` = '").append(item[0]).append("' OR");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 3,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.query(getStringBuilder().toString());
				
				while (dq.next()) {

					skuIds.put(dq.getString("sku"),
							dq.getLong("entity_id"));
				}
				
				dq.close();
			}
			
		};
		
		for (Listing parent : items) {
			builder.add(parent
					.getLineup().getCode());
		}
		
		builder.done();
		
		
		for (Listing parent : items) {
			
			String sku = parent.getLineup().getCode();
			
			if (!skuIds.containsKey(sku))
				throw new Exception("No product ID for " + sku);
			
			parent.setProductId(skuIds.get(sku));
			
			Collection<Listing> forRemoval = new ArrayList<>();
			for (Listing child : parent.getChildren()) {
				
				sku = child.getDevice().getCode() + "-"
						+ child.getLineup().getCode() + "-" 
						+ child.getDesign().getCode();
				
				if (!skuIds.containsKey(sku)) {
					if (GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_ENTITY))
						throw new Exception("No product ID for " + sku);
					else {
						forRemoval.add(child);
						continue;
					}
				}
				
				child.setProductId(skuIds.get(sku));
			}
			
			for (Listing child : forRemoval)
				parent.getChildren().remove(child);
		}
	}
	
	private void insertCatalogCategoryProduct(Collection<Listing> items) throws Exception {

		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT IGNORE INTO ")
						.append(MageDb.table("catalog_category_product"))
						.append(" (`category_id`, `product_id`) VALUES")
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... item) throws Exception {
				
				getStringBuilder()
					.append(" (")
						.append(item[0]).append(", ")
						.append(item[1]).append("),");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 1,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
			
		};
		
		builder.setSqlBytesLimit(100_000L);

		boolean ok = false;
		while (!ok) {
			try {
				clearCategories(items);
				ok = true;
			} catch (Exception exc) {
				if (exc.getMessage().contains("timeout")) {
					JLog.error(exc.getMessage());
					JLog.error("Retrying in 5 seconds...");
					TimeUnit.SECONDS.sleep(5);
				}
				else {
					throw exc;
				}
			}
		}

		for (Listing item : items) {

			for (Long catId : Category.getByParent(item))
				builder.add(catId, item.getProductId());
			
			for (Listing child : item.getChildren()) {
				
				for (Long catId : Category.getByChild(child, item.getLineup()))
					builder.add(catId, child.getProductId());
			}
		}
		
		builder.done();
	}
	
	private void clearCategories(Collection<Listing> items) throws OperationNotSupportedException, SQLException, JSchException {
		
		for (Listing item : items) {

			Collection<String> entityIds = new ArrayList<>();
			
			for (Listing child : item.getChildren()) 
				entityIds.add(child.getProductId().toString());
			
			entityIds.add(item.getProductId().toString());

			String sql = "DELETE FROM " + MageDb.table("catalog_category_product")
					+ " WHERE product_id IN (" + String.join(",", entityIds) + ")";
			
			DataQuery dq = MageDb.getDQ();
			dq.dataQuery(sql);
			dq.close();
		}
	}
	
	private void insertCatalogInventoryStockStatusReplica(Collection<Listing> items) throws Exception {
		
		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
 		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
						.append(MageDb.table("cataloginventory_stock_status_replica"))
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... param) throws Exception {

				getStringBuilder()
					.append(" SELECT * FROM (")
						.append("SELECT ").append(param[0]).append(" AS `product_id`,")
							.append(" 0 as `website_id`, 1 AS `stock_id`, 999 AS `qty`, 1 AS `stock_status`")
					.append(") AS `tmp` WHERE NOT EXISTS (")
						.append("SELECT * FROM ").append(MageDb.table("cataloginventory_stock_status_replica"))
						.append(" WHERE `product_id` = ").append(param[0])
					.append(") UNION");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 6,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
			
		};
		
		for (Listing item : items) {
			for (Listing child : item.getChildren()) 
				builder.add(child.getProductId());
			builder.add(item.getProductId());
		}
		
		builder.done();
	}
	
	private void insertCatalogInventoryStockStatus(Collection<Listing> items) throws Exception {
		
		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
						.append(MageDb.table("cataloginventory_stock_status"))
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... param) throws Exception {

				getStringBuilder()
					.append(" SELECT * FROM (")
						.append("SELECT ").append(param[0]).append(" AS `product_id`,")
							.append(" 0 as `website_id`, 1 AS `stock_id`, 999 AS `qty`, 1 AS `stock_status`")
						.append(") AS `tmp` WHERE NOT EXISTS (")
							.append("SELECT * FROM ").append(MageDb.table("cataloginventory_stock_status"))
							.append(" WHERE `product_id` = ").append(param[0])
						.append(") UNION");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 6,
						getStringBuilder().length())
						.append(" ON DUPLICATE KEY UPDATE `qty` = VALUES(`qty`)");;
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
			
		};

		for (Listing item : items) {
			for (Listing child : item.getChildren()) 
				builder.add(child.getProductId());
			builder.add(item.getProductId());
		}
		
		builder.done();
	}
	
	private void insertCatalogProductSuperLink(Collection<Listing> items) throws Exception {

		StringBuilder sqlBuilder = new StringBuilder();
		List<Object> values = new ArrayList<>();
		
		AbstractSqlBuilder<Object> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT IGNORE INTO ")
						.append(MageDb.table("catalog_product_super_link"))
						.append(" (`product_id`, `parent_id`)")
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<Object> getValues() { return values; }

			@Override
			protected Object addItem(Object... param) throws Exception {
								
				getStringBuilder()
					.append(" SELECT ")
						.append("`entity_id`, ").append(param[0]).append(" AS `parent_id`")
					.append(" FROM ").append(MageDb.table("catalog_product_entity"))
					.append(" WHERE `sku` LIKE '%-").append(param[1])
						.append("-%' UNION");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 6,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
			
		};
		
		for (Listing item : items) {

			
			boolean isParentG3dCustom = false;
			for (Listing child : item.getChildren()) {
				if (child.isG3dCustom())
					isParentG3dCustom = true;
			}
			
			if (!isParentG3dCustom) {
				builder.add(item.getProductId(),
						item.getLineup().getCode());
			}
		}
		
		builder.done();
	}
	
	private void insertCatalogProductRelation(Collection<Listing> items) throws Exception {

		StringBuilder sqlBuilder = new StringBuilder();
		List<Object> values = new ArrayList<>();
		
		AbstractSqlBuilder<Object> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT IGNORE INTO ")
						.append(MageDb.table("catalog_product_relation"))
						.append(" (`parent_id`, `child_id`)")
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<Object> getValues() { return values; }

			@Override
			protected Object addItem(Object... item) throws Exception {
				
				getStringBuilder()
					.append(" SELECT ")
						.append(item[0]).append(" AS `parent_id`, `entity_id`")
					.append(" FROM ").append(MageDb.table("catalog_product_entity"))
					.append(" WHERE `sku` LIKE '%-").append(item[1])
						.append("-%' UNION");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 6,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
			
		};

		for (Listing item : items) {
			
			boolean isParentG3dCustom = false;
			for (Listing child : item.getChildren()) {
				if (child.isG3dCustom())
					isParentG3dCustom = true;
			}
			
			if (!isParentG3dCustom) {
				builder.add(item.getProductId(),
						item.getLineup().getCode());
			}
		}
		
		builder.done();
	}
	
	private void insertCatalogInventoryStockItem(Collection<Listing> items) throws Exception {

		StringBuilder sqlBuilder = new StringBuilder();
		List<Object> values = new ArrayList<>();
		
		AbstractSqlBuilder<Object> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT  INTO ").append(MageDb.table("cataloginventory_stock_item"))
						.append(" (`product_id`, `stock_id`, `qty`, `use_config_min_qty`, `max_sale_qty`,")
						.append(" `is_in_stock`, `notify_stock_qty`, `manage_stock`, `qty_increments`) VALUES")
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<Object> getValues() { return values; }

			@Override
			protected Object addItem(Object... param) throws Exception {
				
				 getStringBuilder()
				 	.append(" (")
						.append(param[0])
						.append(", 1, 999, 0, 100, 1, 50, 0, 1),");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 1,
						getStringBuilder().length())
					.append(" ON DUPLICATE KEY UPDATE `qty` = VALUES(`qty`)");
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
			
		};
		
		
		for (Listing item : items) {
			
			builder.add(item.getProductId());
			
			for (Listing child : item.getChildren())
				builder.add(child.getProductId());
		}
		
		builder.done();
	}
	
	private void insertCatalogProductSuperAttributeLabel(Collection<Listing> items) throws Exception {
		
//		StringBuilder sqlBuilder = new StringBuilder();
//		List<String> values = new ArrayList<>();
//		
//		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {
//
//			@Override
//			protected String getInitialSql() {
//				return new StringBuilder("INSERT INTO ")
//						.append(MageDb.table("catalog_product_super_attribute"))
//						.toString();
//			}
//
//			@Override
//			protected StringBuilder getStringBuilder() { return sqlBuilder; }
//
//			@Override
//			protected List<String> getValues() { return values; }
//
//			@Override
//			protected String addItem(Object... param) throws Exception {
//
//				Long pid = (Long) param[0];
//				String attrCode = (String) param[1];
//				int position = Integer.parseInt(param[2].toString());
//				
//				getStringBuilder().append(" SELECT * FROM (")
//						.append("SELECT NULL, ").append(pid).append(" AS `product_id`")
//							.append(", (SELECT `attribute_id` FROM ").append(MageDb.table("eav_attribute"))
//								.append(" WHERE `attribute_code` = '").append(attrCode).append("'")
//								.append(" AND `entity_type_id` = 4) AS `attribute_id`")
//							.append(", ").append(position).append(" AS `position`")
//						.append(") AS `tmp` UNION");
//
//				return null;
//			}
//
//			@Override
//			protected void query() throws Exception {
//
//				getStringBuilder().delete(getStringBuilder().length() - 6,
//						getStringBuilder().length())
//					.append(" ON DUPLICATE KEY UPDATE `position` = VALUES(`position`)");
//				
//				DataQuery dq = MageDb.getDQ();
//				dq.dataQuery(getStringBuilder().toString());
//				dq.close();
//			}
//		
//		};
//
//		for (Listing item : items) {
//
//			Long pid = item.getProductId();
//
//			builder.add(pid, "designs_" + item.getLineup().getCode().toLowerCase(), 0);
//			builder.add(pid, "device", 1);
//			builder.add(pid, "product_kind", 2);
//		}
//		
//		builder.done();
	}
	
	private void insertCatalogProductSuperAttribute(Collection<Listing> items) throws Exception {

		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
						.append(MageDb.table("catalog_product_super_attribute"))
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... param) throws Exception {

				Long pid = (Long) param[0];
				String attrCode = (String) param[1];
				int position = (int) param[2];
				
				getStringBuilder()
					.append(" SELECT * FROM (")
						.append("SELECT NULL, ").append(pid).append(" AS `product_id`")
							.append(", (SELECT `attribute_id` FROM ").append(MageDb.table("eav_attribute"))
								.append(" WHERE `attribute_code` = '").append(attrCode).append("'")
								.append(" AND `entity_type_id` = 4) AS `attribute_id`")
							.append(", ").append(position).append(" AS `position`")
						.append(") AS `tmp` UNION");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 6,
						getStringBuilder().length())
					.append(" ON DUPLICATE KEY UPDATE `position` = VALUES(`position`)");
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
		
		};

		for (Listing item : items) {

			Long pid = item.getProductId();

			builder.add(pid, "designs_" + item.getLineup().getCode().toLowerCase(), 0);
			builder.add(pid, CatalogProductAttribute.DEVICE_CODE, 1);
			builder.add(pid, CatalogProductAttribute.PRODUCT_KIND_CODE, 2);
		}
		
		builder.done();
	}
	
	private void insertCatalogProductWebsite(Collection<Listing> items) throws Exception {
		
		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
						.append(MageDb.table("catalog_product_website"))
						.toString();
			}

			@Override 
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... item) throws Exception {
				
				getStringBuilder().append(" SELECT * FROM (")
				
						.append("SELECT ").append(item[0]).append(" AS `product_id`, ")
								.append(item[1]).append(" AS `website_id`")
								
						.append(" ) AS `tmp`  WHERE NOT EXISTS (")
							.append(" SELECT * FROM ").append(MageDb.table("catalog_product_website"))
							.append(" WHERE `product_id` = ").append(item[0])
						.append(") UNION");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 6,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
		
		};
		
		for (Listing item : items) {
			
			for (Listing child : item.getChildren()) {
				builder.add(child.getProductId(), 1);
				builder.add(child.getProductId(), 2);
				builder.add(child.getProductId(), 3);
				builder.add(child.getProductId(), 4);
				builder.add(child.getProductId(), 5);
				builder.add(child.getProductId(), 6);
			}
			
			builder.add(item.getProductId(), 1);
			builder.add(item.getProductId(), 2);
			builder.add(item.getProductId(), 3);
			builder.add(item.getProductId(), 4);
			builder.add(item.getProductId(), 5);
			builder.add(item.getProductId(), 6);
		}
		
		builder.done();
	}
	
	private void insertCatalogProductEntity(Collection<Listing> items) throws Exception {
		
		StringBuilder sql = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
						.append(MageDb.table("catalog_product_entity"))
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sql; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... item) throws Exception {
				
				getStringBuilder()
					.append(" SELECT * FROM (")
						.append("SELECT NULL, ").append("(SELECT `attribute_set_id` FROM ").append(MageDb.table("eav_attribute_set"))
							.append(" WHERE `attribute_set_name` = '")
							.append(item[2]).append("'), '").append(item[1]).append("', '")
							.append(item[0]).append("', 0 AS `has_options`, 0 AS `required_options`,")
							.append(" NOW() AS `created_at`, NOW() AS `updated_at`")
					.append(") AS `tmp` WHERE NOT EXISTS (")
						.append(" SELECT `sku` FROM ").append(MageDb.table("catalog_product_entity"))
						.append(" WHERE `sku` = '").append(item[0]).append("' LIMIT 1")
					.append(") UNION ");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 6,
						getStringBuilder().length())
					.append(" ON DUPLICATE KEY UPDATE `type_id` = VALUES (`type_id`), `attribute_set_id` = VALUES (`attribute_set_id`), `updated_at` = NOW()");
				
//				JLog.debug(getStringBuilder().toString());
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
			
		};
		
		
		for (Listing item : items) {
			
			String lineupCode = item.getLineup().getCode();
			
			for (Listing child : item.getChildren()) {
				
				builder.add(child.getSku(),
					CatalogProductEntity.TYPE_SIMPLE,
					lineupCode);
			}
			
			builder.add(item.getSku(),
				CatalogProductEntity.TYPE_CONFIGURABLE,
				lineupCode);
		}
		
		builder.done();
	}

}
