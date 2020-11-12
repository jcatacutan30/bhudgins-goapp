package GoApp.ListingCore.Generation;

import java.io.NotActiveException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.MissingDescriptionException;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.ExtraAttribute;
import GoApp.ListingCore.Entities.G3dCustom;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.ListingCore.Entities.Mage.CatalogProductAttribute;
import GoApp.ListingCore.Entities.Mage.LineupAttribute;
import GoApp.ListingCore.Generation.GenerationConfig.DataType;
import GoApp.ListingCore.Model.Currency;
import GoApp.ListingCore.Model.Description;
import GoApp.ListingCore.Model.Language;
import GoApp.ListingCore.Model.Listing;
import GoApp.ListingCore.Model.Price;
import GoApp.ListingCore.Model.Store;
import GoApp.ListingCore.TableBuilder.AbstractSqlBuilder;
import GoApp.ListingCore.TableBuilder.CatalogProductEntityVarchar;
import GoApp.UserInterface.GoApp;
import JLog2.JLog;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;

public class ListingDataWorker extends AbstractWorker<Listing> {

	public ListingDataWorker(AbstractFacilitator<Listing> facilitator) {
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

			List<Future<Object>> futures = new ArrayList<>();
			
			futures.add(GoApp.getExecutor().submit(new Callable<Object>() {
				public Object call() throws Exception {
					
					insertCatalogProductEntityVarchar(items);
					
					for (Listing item : items)
						item.listingProgress.incrementProgress();
					
					return null;
				}
			}));
			
			futures.add(GoApp.getExecutor().submit(new Callable<Object>() {
				public Object call() throws Exception {
					
					insertCatalogProductEntityDecimal(items);
					
					for (Listing item : items)
						item.listingProgress.incrementProgress();
					
					return null;
				}
			}));
			
			futures.add(GoApp.getExecutor().submit(new Callable<Object>() {
				public Object call() throws Exception {
					
					insertCatalogProductEntityInt(items);
					
					for (Listing item : items)
						item.listingProgress.incrementProgress();
					
					return null;
				}
			}));
			
			futures.add(GoApp.getExecutor().submit(new Callable<Object>() {
				public Object call() throws Exception {
					
					insertCatalogProductEntityText(items);
					
					for (Listing item : items)
						item.listingProgress.incrementProgress();
					
					return null;
				}
			}));
			
//			futures.add(GoApp.getExecutor().submit(new Callable<Object>() {
//				public Object call() throws Exception {
//					
//					insertCatalogSearchFullText(items);
//					
//					for (Listing item : items)
//						item.listingProgress.incrementProgress();
//					
//					return null;
//				}
//			}));

			boolean isDone = false;
			while (!isDone) {
				
				try { TimeUnit.SECONDS.sleep(1); }
				catch (Exception exc) { JLog.printStackTrace(exc); }
				
				isDone = true;
				for (Future<Object> future : futures) {
					if (!future.isDone()) isDone = false;
					else future.get();
				}
			}
			
		} catch (Exception exc) {
			JLog.printStackTrace(exc);
		}
	}
	
	
	private void insertCatalogProductEntityVarchar(Collection<Listing> items) throws Exception {
		
		for (Listing item : items) {

			if (GenerationConfig.isIncluded(DataType.CPE_VARCHAR_PRICE)) {
				CatalogProductEntityVarchar.add(item.getProductId(),
						CatalogProductAttribute.getId("msrp_display_actual_price_type"), Store.ALL.getId(), "0");
			}

			if (GenerationConfig.isIncluded(DataType.CPE_VARCHAR_ETC)) {
				CatalogProductEntityVarchar.add(item.getProductId(),
						CatalogProductAttribute.getId("options_container"), Store.ALL.getId(), "container2");
				CatalogProductEntityVarchar.add(item.getProductId(),
						CatalogProductAttribute.getId("gift_message_available"), Store.ALL.getId(), "2");
			}
			
			
			if (GenerationConfig.isIncluded(DataType.CPE_VARCHAR_TITLE)
					|| GenerationConfig.isIncluded(DataType.CPE_VARCHAR_URL_KEY)) {
				
				Lineup lineup = item.getLineup();
				Brand brand = Brand.collection.getById(lineup.getBrandId());
				
				Store defaultStore = Store.UK;
				
				String title = Title.generate(Brand.collection.getTitle(brand.getId(), defaultStore.getLanguage()),
						lineup.getTitles(Store.UK.getLanguage()), null, null, null);
				
				if (GenerationConfig.isIncluded(DataType.CPE_VARCHAR_URL_KEY)) {
					
					String urlKey = Title.urlize(title);
					CatalogProductEntityVarchar.add(item.getProductId(),
							CatalogProductAttribute.getId("url_key"), Store.ALL.getId(), urlKey);
				}
				
				if (GenerationConfig.isIncluded(DataType.CPE_VARCHAR_TITLE)) {
					
					for (Store store : Store.values()) {
					
						Collection<String> lineupTitles = null;
						try { lineupTitles = lineup.getTitles(store.getLanguage()); }
						catch (Exception exc) {
							
							JLog.error("No " + store.getLanguage() + " lineup title found for " + lineup.toString()
									+ System.lineSeparator() + "Using default language.");
							
							lineupTitles = lineup.getTitles(Language.DEFAULT);
						}
							
						title = Title.generate(Brand.collection.getTitle(brand.getId(), store.getLanguage()),
								lineupTitles, null, null, null);
						
						CatalogProductEntityVarchar.add(item.getProductId(), CatalogProductAttribute.getId("name"), store.getId(), title);
						CatalogProductEntityVarchar.add(item.getProductId(), CatalogProductAttribute.getId("meta_title"), store.getId(), title);
						CatalogProductEntityVarchar.add(item.getProductId(), CatalogProductAttribute.getId("meta_description"), store.getId(), title);
					}
				}
			}

			for (Listing child : item.getChildren()) {
				
				Design design = child.getDesign();
				DeviceCase deviceCase = child.getDevice();
				Case caseType = deviceCase.getCase();
				Device device = deviceCase.getDevice();

				if (GenerationConfig.isIncluded(DataType.CPE_VARCHAR_PRICE)) {
					
					CatalogProductEntityVarchar.add(child.getProductId(),
							CatalogProductAttribute.getId("msrp_display_actual_price_type"), Store.ALL.getId(), "0");
				}

				if (GenerationConfig.isIncluded(DataType.CPE_VARCHAR_ETC)) {
					
					CatalogProductEntityVarchar.add(child.getProductId(),
							CatalogProductAttribute.getId("options_container"), Store.ALL.getId(), "container2");
					
					CatalogProductEntityVarchar.add(child.getProductId(),
							CatalogProductAttribute.getId("gift_message_available"), Store.ALL.getId(), "2");
					
					if (child.isG3dCustom()) {
						
						CatalogProductEntityVarchar.add(child.getProductId(),
								CatalogProductAttribute.getId("g3d_create_new_cart_item"), Store.ALL.getId(), "1");
						
						CatalogProductEntityVarchar.add(child.getProductId(),
								CatalogProductAttribute.getId("g3d_is_stock"), Store.ALL.getId(), "0");
						
						CatalogProductEntityVarchar.add(child.getProductId(),
								CatalogProductAttribute.getId("page_layout"), Store.ALL.getId(), "product-custom-3d-layout");
					}
					
				}

				
				
				if (GenerationConfig.isIncluded(DataType.CPE_VARCHAR_TITLE)
						|| GenerationConfig.isIncluded(DataType.CPE_VARCHAR_URL_KEY)) {

					Lineup lineup = item.getLineup();
					Brand brand = Brand.collection.getById(lineup.getBrandId());
					
					for (Store store : Store.values()) {
						
						Collection<String> brandTitles = null;
						try { brandTitles = Brand.collection.getTitle(
								brand.getId(), store.getLanguage()); }
						catch (Exception exc) {
							
							JLog.error("No " + store.getLanguage() + " brand title found for " + brand.toString()
									+ System.lineSeparator() + "Using default language.");
							
							brandTitles = Brand.collection.getTitle(
								brand.getId(), Language.DEFAULT);
						}
						
						Collection<String> lineupTitles = null;
						try { lineupTitles = lineup.getTitles(store.getLanguage()); }
						catch (Exception exc) {
							
							JLog.error("No " + store.getLanguage() + " lineup title found for " + lineup.toString()
									+ System.lineSeparator() + "Using default language.");
							
							lineupTitles = lineup.getTitles(Language.DEFAULT);
						}
						
						Collection<String> designTitles = null;
						try { designTitles = design.getTitles(store.getLanguage()); }
						catch (Exception exc) {
							
							JLog.error("No " + store.getLanguage() + " design title found for " + design.toString()
									+ System.lineSeparator() + "Using default language.");
							
							designTitles = design.getTitles(Language.DEFAULT);
						}
						
						Collection<String> caseTitles = null;
						try { caseTitles = Case.collection.getTitle(caseType.getId(), store.getLanguage()); }
						catch (Exception exc) {
							
							JLog.error("No " + store.getLanguage() + " case type title found for " + caseType.toString()
									+ System.lineSeparator() + "Using default language.");
							
							Case.collection.getTitle(caseType.getId(), Language.DEFAULT);
						}
						
						String title = Title.generate(brandTitles, lineupTitles, designTitles, caseTitles, device.getName());
	
						CatalogProductEntityVarchar.add(child.getProductId(), CatalogProductAttribute.getId("name"), store.getId(), title);
	//					CatalogProductEntityVarchar.add(child.getProductId(), Attribute.MetaTitle, store.getId(), title);
	//					CatalogProductEntityVarchar.add(child.getProductId(), Attribute.MetaDescription, store.getId(), title);
						
					} // for Store : Store.values()
				}
				
			} // for child : item.getChildren()
			
		} // for item : items
		
		CatalogProductEntityVarchar.flush();
	}
	
	private void insertCatalogProductEntityDecimal(Collection<Listing> items) throws Exception {
		
		if (!GenerationConfig.isIncluded(DataType.CPE_DECIMAL_PRICE) &&
				!GenerationConfig.isIncluded(DataType.CPE_DECIMAL_WEIGHT))
			return;
			
		StringBuilder sqlBuilder = new StringBuilder();
		List<Double> values = new ArrayList<>();
		
		AbstractSqlBuilder<Double> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
						.append(MageDb.table("catalog_product_entity_decimal"))
						.append("(`attribute_id`, `store_id`, `entity_id`, `value`) VALUES")
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<Double> getValues() { return values; }

			@Override
			protected Double addItem(Object... item) throws Exception {
				
				Long pid = (Long) item[0];
				Long attrId = (Long) item[1];
				int storeId = (int) item[2];
				Double value = (Double) item[3];

				getStringBuilder()
					.append(" (")
						.append(attrId).append(", ")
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
				dq.preparedQueryDouble(getStringBuilder().toString(),
						getValues());
				dq.close();
				} catch (Exception exc) {
					for (Double value : getValues())
						JLog.error(value);
					JLog.error(getStringBuilder().toString());
					throw exc;
				}
			}
			
		};
		
		for (Store store : Store.values()) {
			
			Currency currency = store.getLocale().getCurrency();
			
			for (Listing item : items) {

				Double lowestPrice = 1_000_000_000D;
				Brand brand = Brand.collection.getById(item.getLineup().getBrandId());
				
				for (Listing child : item.getChildren()) {
					
					if (GenerationConfig.isIncluded(DataType.CPE_DECIMAL_PRICE)) {
						
						String childSku = child.getDevice().getCode() + "-"
								+ child.getLineup().getCode() + "-"  + child.getDesign().getCode();
	
						Double price = null;
						
						try {
							
							price = Price.get(currency, child.getDevice().getCase().getId(),
								child.getDevice().getDevice().getDisplayCategoryId(), brand.priceCategoryId());
						}
						catch (Exception exc) {
							JLog.error("Cannot find price for " + childSku + " for " + currency.name()
									+ " under price category " + brand.priceCategoryId());
							throw exc;
						}
	
						builder.add(child.getProductId(), CatalogProductAttribute.getId("price"), store.getId(), price);
						
	//					lowestPrice = price;
						if (price < lowestPrice)
							lowestPrice = price;
					}
					
					if (store == Store.ALL)
						builder.add(child.getProductId(), CatalogProductAttribute.getId("weight"), store.getId(), 0.1200);
				}

				if (GenerationConfig.isIncluded(DataType.CPE_DECIMAL_PRICE))
					builder.add(item.getProductId(), CatalogProductAttribute.getId("price"), store.getId(), lowestPrice);

				if (GenerationConfig.isIncluded(DataType.CPE_DECIMAL_WEIGHT)) {
					if (store == Store.ALL)
						builder.add(item.getProductId(), CatalogProductAttribute.getId("weight"), store.getId(), 0.1200);
				}
			}
		}
		
		builder.done();
	}
	
	private void insertCatalogProductEntityText(Collection<Listing> items) throws NotActiveException, MissingDescriptionException, SQLException, Exception {
		
		if (!GenerationConfig.isIncluded(DataType.CPE_TEXT_DESCRIPTION))
			return;
		
		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				
				return new StringBuilder("INSERT INTO ")
						.append(MageDb.table("catalog_product_entity_text"))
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
				Long attrId = (Long) item[1];
				int storeId = (int) item[2];
				String value = (String) item[3];

				getStringBuilder()
					.append(" (")
						.append(attrId).append(", ")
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
				
				DataQuery dq = MageDb.getDQ();
				dq.preparedQueryString(getStringBuilder()
						.toString(), getValues());
				dq.close();
			}
			
		};
		
		for (Listing item : items) {
			
			for (Store store : Store.values()) {
				
				Description desc = Description.get(item.getLineup().getBrandId(),
					Case.collection.getByCodes("HC", "CR").getId(), store.getLanguage());
			
				builder.add(item.getProductId(), CatalogProductAttribute.getId("description"),
						store.getId(), desc.getDescription());
				
				for (Listing child : item.getChildren()) {
					
					if (child.isG3dCustom()) {
						
						String g3Id = G3dCustom.collection.getBySku(child.getSku()).getCode();
						
						builder.add(child.getProductId(), CatalogProductAttribute.getId("g3d_app_url_default"),
								store.getId(), "https://g3d-app.com/s/app/flow/en_ECELL/d1pqcvwcv80d1tz.html#p="
										+ g3Id + "&r=2d-canvas&_usePs=1&_pav=3&guid=172647");
					}
					
				}
			}
		}

		builder.done();
	}
	
	private void insertCatalogProductEntityInt(Collection<Listing> items) throws Exception {
		
		if (!GenerationConfig.isIncluded(DataType.CPE_INT_ETC))
			return;

		StringBuilder sqlBuilderCustomInt = new StringBuilder();
		List<String> valuesCustomInt = new ArrayList<>();
		
		AbstractSqlBuilder<String> builderCustomInt = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
					.append(MageDb.table("catalog_product_entity_int"))
					.append(" (`attribute_id`, `store_id`, `entity_id`, `value`) VALUES")
					.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilderCustomInt; }

			@Override
			protected List<String> getValues() { return valuesCustomInt; }

			@Override
			protected String addItem(Object... item) throws Exception {
				
				Long pid = (Long) item[0];
				Long attrId = (Long) item[1];
				String attrValue = (String) item[2];
				
				getStringBuilder()
					.append(" (")
						.append(attrId).append(", ")
						.append("0, ").append(pid).append(", ")
						.append("(SELECT `option_id` FROM ").append(MageDb.table("eav_attribute_option"))
							.append(" LEFT JOIN ").append(MageDb.table("eav_attribute_option_value"))
								.append(" USING (`option_id`)")
							.append(" WHERE `attribute_id` = ").append(attrId)
								.append(" AND `value` = '").append(attrValue)
							.append("' LIMIT 1")
						.append(")")
					.append("),");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 1,
						getStringBuilder().length())
					.append(" ON DUPLICATE KEY UPDATE `value` = VALUES(`value`)");
				
				try {
					DataQuery dq = MageDb.getDQ();
					dq.dataQuery(getStringBuilder().toString());
					dq.close();
				}
				catch (Exception exc) {
//					JLog.debug(getStringBuilder().toString());
					throw exc;
				}
			}
			
		};
		

		StringBuilder sqlBuilderInt = new StringBuilder();
		List<Integer> valuesInt = new ArrayList<>();
		
		AbstractSqlBuilder<Integer> builderInt = new AbstractSqlBuilder<>() {

			@Override
			protected String getInitialSql() {
				
				return new StringBuilder("INSERT INTO ")
						.append(MageDb.table("catalog_product_entity_int"))
						.append(" (`attribute_id`, `store_id`, `entity_id`, `value`) VALUES")
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilderInt; }

			@Override
			protected List<Integer> getValues() { return valuesInt; }

			@Override
			protected Integer addItem(Object... item) throws Exception {
				
				Long pid = (Long) item[0];
				Long attrId = (Long) item[1];
				int storeId = (int) item[2];
				int value = Integer.parseInt(item[3].toString());

				getStringBuilder()
					.append(" (")
						.append(attrId).append(", ")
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
				
				DataQuery dq = MageDb.getDQ();
				dq.preparedQueryInt(getStringBuilder()
						.toString(), getValues());
				dq.close();
			}
			
		};
		
		for (Listing item : items) {
			
			Lineup lineup = item.getLineup();
			Brand brand = Brand.collection.getById(lineup.getBrandId());
			
			Collection<ExtraAttribute> lineupEA = lineup.getExtraAttributes();
			Collection<ExtraAttribute> brandEA = brand.getExtraAttributes();
			
			String designsAttribCode = LineupAttribute.getLineupAttributeCode(item.getLineup().getCode());
			
			int status = 1;
			if (brand.isCustom()) {
				for (Listing child : item.getChildren()) {
					if (child.isG3dCustom())
						status = 2;
				}
			}
			
			builderInt.add(item.getProductId(), CatalogProductAttribute.getId("status"), 0, status);
			builderInt.add(item.getProductId(), CatalogProductAttribute.getId("visibility"), 0, 2);
			builderInt.add(item.getProductId(), CatalogProductAttribute.getId("quantity_and_stock_status"), 0, 1);
			builderInt.add(item.getProductId(), CatalogProductAttribute.getId("tax_class_id"), 0, 2);
			
			/*
			 * Add Sports here
			 */
			
			for (Listing child : item.getChildren()) {
				
				Device device = child.getDevice().getDevice();
				Design design = child.getDesign();
				
				Collection<ExtraAttribute> childEA = new ArrayList<>();
				childEA.addAll(design.getExtraAttributes());
				childEA.addAll(device.getExtraAttributes());
				childEA.addAll(brandEA);
				childEA.addAll(lineupEA);
				
				builderInt.add(child.getProductId(), CatalogProductAttribute.getId("status"), 0, 1);
				builderInt.add(child.getProductId(), CatalogProductAttribute.getId("visibility"), 0, 3);
				builderInt.add(child.getProductId(), CatalogProductAttribute.getId("quantity_and_stock_status"), 0, 1);
				builderInt.add(child.getProductId(), CatalogProductAttribute.getId("tax_class_id"), 0, 2);
				
				builderCustomInt.add(child.getProductId(), CatalogProductAttribute.getId(
						CatalogProductAttribute.DEVICE_CODE), child.getDevice().getDevice().getCode());
				builderCustomInt.add(child.getProductId(), CatalogProductAttribute.getId(
						CatalogProductAttribute.PRODUCT_KIND_CODE), child.getDevice().getProductKindCode());
				builderCustomInt.add(child.getProductId(), CatalogProductAttribute.getId(designsAttribCode), child.getDesign().getCode());
				
				for (ExtraAttribute ea : childEA) {
					builderCustomInt.add(child.getProductId(),
							CatalogProductAttribute.getId(
								ea.getAttributeCode()), ea.getValueCode());
				}
			}
		}
		
		builderInt.done();
		builderCustomInt.done();
	}
	
	private void insertCatalogSearchFullText(Collection<Listing> items) throws Exception {

		if (!GenerationConfig.isIncluded(DataType.CS_FULLTEXT_TITLE) &&
				!GenerationConfig.isIncluded(DataType.CS_FULLTEXT_DESCRIPTION) &&
				!GenerationConfig.isIncluded(DataType.CS_FULLTEXT_ETC))
			return;
		
		for (Store store : Store.values()) {
			
			if (store.getId() == 0)
				continue;
			
			String tableName = "catalogsearch_fulltext_scope"
					+ Integer.toString(store.getId());

			StringBuilder sqlBuilder = new StringBuilder();
			List<String> values = new ArrayList<>();
			
			AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<>() {
				
				@Override
				protected String getInitialSql() {
					return new StringBuilder("INSERT INTO ")
							.append(MageDb.table(tableName))
							.append(" (`entity_id`, `attribute_id`, `data_index`) VALUES")
							.toString();
				}

				@Override
				protected StringBuilder getStringBuilder() { return sqlBuilder; }

				@Override
				protected List<String> getValues() { return values; }

				@Override
				protected String addItem(Object... item) {
					
					Long pid = (Long) item[0];
					Long attrId = (Long) item[1];
					String dataIndex = (String) item[2];

//					String attr = Integer.toString(attrId);
//					if (attribute.equals(Attribute.Device)
//							|| attribute.equals(Attribute.CaseType)) {
//						
//						attr = new StringBuilder("(SELECT `attribute_id` FROM ")
//								.append(MageDb.table("eav_attribute"))
//								.append(" WHERE `attribute_code` = '")
//								.append(attribute.code()).append("')") .toString();
//					}

					getStringBuilder()
						.append(" (")
							.append(pid).append(", ")
							.append(attrId).append(", ?")
						.append("),");
				
					return dataIndex;
				}

				@Override
				protected void query() throws Exception {

					getStringBuilder().delete(getStringBuilder().length() - 1,
							getStringBuilder().length())
						.append(" ON DUPLICATE KEY UPDATE `data_index` = VALUES(`data_index`)");
					
					DataQuery dq = MageDb.getDQ();
					dq.preparedQueryString(getStringBuilder()
							.toString(), getValues());
					dq.close();
				}
			};
			
			for (Listing item : items) {

				Lineup lineup = item.getLineup();
				Brand brand = Brand.collection.getById(lineup.getBrandId());

				Collection<String> lineupTitles = new ArrayList<>();
				
				
				String title = "";
				if (GenerationConfig.isIncluded(DataType.CS_FULLTEXT_TITLE)) {

					try { lineupTitles = lineup.getTitles(store.getLanguage()); }
					catch (Exception exc) {
						
						JLog.error("No " + store.getLanguage() + " lineup title found for " + lineup.toString()
								+ System.lineSeparator() + "Using default language.");
						
						lineupTitles = lineup.getTitles(Language.DEFAULT);
					}
					
					Title.generate(Brand.collection.getTitle(brand.getId(), store.getLanguage()),
							lineupTitles, null, null, null);
				}
				
				Description desc = null;
				if (GenerationConfig.isIncluded(DataType.CS_FULLTEXT_DESCRIPTION)) {
					Description.get(item.getLineup().getBrandId(),
						Case.collection.getByCodes("HC", "CR").getId(), store.getLanguage());
				}
				
				StringBuilder names = new StringBuilder(title);
				StringBuilder descriptions = new StringBuilder(desc != null ? desc.getDescription() : "");
				StringBuilder status = new StringBuilder("Enabled");
				StringBuilder taxClassId = new StringBuilder("Taxable Goods");
				StringBuilder devices = new StringBuilder();
				StringBuilder caseTypes = new StringBuilder();
				
				for (Listing child : item.getChildren()) {
					
					Design design = child.getDesign();
					DeviceCase deviceCase = child.getDevice();
					Case caseType = deviceCase.getCase();
					Device device = deviceCase.getDevice();

					String childSku = deviceCase.getCode() + "-"
							+ lineup.getCode() + "-"  + design.getCode();
					
					if (GenerationConfig.isIncluded(DataType.CS_FULLTEXT_TITLE)) {
						
						title = Title.generate(Brand.collection.getTitle(brand.getId(), store.getLanguage()),
								lineupTitles, null, null, null);
						names.append(" | ").append(title);
					}

					if (GenerationConfig.isIncluded(DataType.CS_FULLTEXT_DESCRIPTION))
						descriptions.append(" | ").append(childSku);
					
					if (GenerationConfig.isIncluded(DataType.CS_FULLTEXT_ETC)) {
						status.append(" | ").append("Enabled");
						taxClassId.append(" | ").append("Taxable Goods");
						devices.append(" | ").append(device.getName());
						caseTypes.append(" | ").append(caseType.getName());
					}
					
				}
			
				if (GenerationConfig.isIncluded(DataType.CS_FULLTEXT_TITLE))
					builder.add(item.getProductId(), CatalogProductAttribute.getId("name"), names.toString());

				if (GenerationConfig.isIncluded(DataType.CS_FULLTEXT_DESCRIPTION))
					builder.add(item.getProductId(), CatalogProductAttribute.getId("description"), descriptions.toString());
				
				if (GenerationConfig.isIncluded(DataType.CS_FULLTEXT_ETC)) {
					builder.add(item.getProductId(), CatalogProductAttribute.getId("sku"), lineup.getCode());
					builder.add(item.getProductId(), CatalogProductAttribute.getId("status"), status.toString());
					builder.add(item.getProductId(), CatalogProductAttribute.getId("tax_class_id"), taxClassId.toString());
					
					builder.add(item.getProductId(), CatalogProductAttribute.getId(
							CatalogProductAttribute.DEVICE_CODE), devices.toString());
					
					builder.add(item.getProductId(), CatalogProductAttribute.getId(
							CatalogProductAttribute.PRODUCT_KIND_CODE), item.getDevice().getProductKindCode());
				}
			}

			builder.done();
		}
	}

}
