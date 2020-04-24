package GoApp.ListingCore.Generation;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.ListingCore.Entities.Mage.CatalogProductAttribute;
import GoApp.ListingCore.Generation.GenerationConfig.DataType;
import GoApp.ListingCore.Model.Listing;
import GoApp.ListingCore.TableBuilder.AbstractSqlBuilder;
import GoApp.ListingCore.TableBuilder.CatalogProductEntityVarchar;
import GoApp.UserInterface.ErrorPopup;
import JLog2.JLog;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;

public class ImageGalleryWorker extends AbstractWorker<Listing> {

	private static Collection<Long> mediaGalleryAttributes = new ArrayList<>();
	private static Collection<Long> varCharAttributes = new ArrayList<>();
	
	static {
		
		try {
			
			mediaGalleryAttributes.add(CatalogProductAttribute.getId("media_gallery"));
			mediaGalleryAttributes.add(CatalogProductAttribute.getId("swatch_image"));
			mediaGalleryAttributes.add(CatalogProductAttribute.getId("gallery"));
			mediaGalleryAttributes.add(CatalogProductAttribute.getId("image"));
			
			varCharAttributes.add(CatalogProductAttribute.getId("image"));
			varCharAttributes.add(CatalogProductAttribute.getId("small_image"));
			varCharAttributes.add(CatalogProductAttribute.getId("thumbnail"));
			
		} catch (Exception exc) {
			
			JLog.printStackTrace(exc);
			ErrorPopup.show(exc);
		}
	}
		
	public ImageGalleryWorker(AbstractFacilitator<Listing> facilitator) {
		super(facilitator, true, 10);
	}

	@Override
	protected void process(Listing item) throws Exception { }

	private AbstractSqlBuilder<String> caProEnMeGa() {

		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<String>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
					.append(MageDb.table("catalog_product_entity_media_gallery"))
					.append(" (`attribute_id`, `value`, `media_type`) VALUES")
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
						.append("?, 'image'),");
				
				getValues().add(item[1].toString());
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 1,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.preparedQueryString(getStringBuilder()
						.toString(), getValues());
				dq.close();
			}
			
		};
		
		builder.setSqlBytesLimit(100_000L);
		return builder;
	}
	
	
	@Override
	protected void processBatch(Collection<Listing> items) throws Exception {
		
		try { _processBatch(items); }
		catch (Exception exc) {
			for (Listing item : items)
				item.addError(exc);
			throw exc;
		}
	}
	
	private void unassignImages(Collection<Long> productIds) throws JSchException, SQLException {
		
		Collection<String> pids = new ArrayList<>();
		productIds.forEach(pid -> pids.add(pid.toString()));
		
		StringBuilder sql = new StringBuilder("DELETE FROM ")
				.append(MageDb.table("catalog_product_entity_media_gallery_value"))
				.append(" WHERE `entity_id` IN (").append(String.join(",", pids))
				.append(")");

		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql.toString());
		dq.close();
		
		sql = new StringBuilder("DELETE FROM ")
				.append(MageDb.table("catalog_product_entity_media_gallery_value_to_entity"))
				.append(" WHERE `entity_id` IN (").append(String.join(",", pids))
				.append(")");

		dq = MageDb.getDQ();
		dq.dataQuery(sql.toString());
		dq.close();
	}
	
	private void _processBatch(Collection<Listing> items) throws Exception {
		
		JLog.debug("Image Gallery Worker Process Batch Entry");
		
		if (!GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_ENTITY_VARCHAR_IMAGES)
				&& !GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_ENTITY_MEDIA_GALLERY)
				&& !GenerationConfig.isIncluded(DataType.CATALOG_PROUCT_ENTITY_MEDIA_GALLERY_VALUE)
				&& !GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_ENTTY_MEDIA_GALLERY_VALUE_ENTITY)) {
			return;
		}
		
		AbstractSqlBuilder<String> builderMediaGalleryValueDelete = builderMediaGalleryValueDelete();
		AbstractSqlBuilder<String> builderMediaGalleryValue = builderMediaGalleryValue(builderMediaGalleryValueDelete);
		AbstractSqlBuilder<String> builderMediaGalleryValueToEntity = builderMediaGalleryValueToEntity();

		JLog.debug("Image Gallery Worker Process Batch Loop");
		
		for (Listing item : items) {
			
			if (GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_ENTITY_VARCHAR_IMAGES)
					&& GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_ENTITY_MEDIA_GALLERY)
					&& GenerationConfig.isIncluded(DataType.CATALOG_PROUCT_ENTITY_MEDIA_GALLERY_VALUE)
					&& GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_ENTTY_MEDIA_GALLERY_VALUE_ENTITY)) {
				
				Collection<Long> productIds = new ArrayList<>();
				
				productIds.add(item.getProductId());
				item.getChildren().forEach(
					i -> productIds.add(i.getProductId()));

				JLog.debug("Removing image assignments: " + item.getLineup().toString());
				unassignImages(productIds);
				JLog.debug("Removed image assignments: " + item.getLineup().toString());
			}

			AbstractSqlBuilder<String> caproenmega = caProEnMeGa();
			HashMap<Long, HashMap<Integer, String>> images = new HashMap<>();
			
			HashMap<Integer, String> imgs = Image.get(Brand.collection.getById(
					item.getLineup().getBrandId()), item.getLineup(), item.getChildren());
			
			images.put(item.getProductId(), imgs);

			if (GenerationConfig.isIncluded(DataType
					.CATALOG_PRODUCT_ENTITY_VARCHAR_IMAGES)) {
				
				if (imgs.containsKey(1)) {
					String url = imgs.get(1);
					for (Long attrId : varCharAttributes)
						CatalogProductEntityVarchar.add(item.getProductId(), attrId, 0, url);
				}
			}
			
			
			if (GenerationConfig.isIncluded(DataType
					.CATALOG_PRODUCT_ENTITY_MEDIA_GALLERY)) {

				for (String url : imgs.values()) {
					for (Long attrId : mediaGalleryAttributes) {
						caproenmega.add(attrId, url);
					}
				}
			}

			JLog.debug("Processing children images: " + item.getLineup().toString());
			
			for (Listing child : item.getChildren()) {

				HashMap<Integer, String> childImgs = Image.get(
						child.getDesign(), child.getDevice().getCase(),
						child.getDevice().getDevice());
				
				images.put(child.getProductId(), childImgs);
				
				if (GenerationConfig.isIncluded(DataType
						.CATALOG_PRODUCT_ENTITY_VARCHAR_IMAGES)) {
					if (childImgs.containsKey(1)) {
						String url = childImgs.get(1);
						for (Long attrId : varCharAttributes)
							CatalogProductEntityVarchar.add(child.getProductId(), attrId, 0, url);
					}
				}

				if (GenerationConfig.isIncluded(DataType
						.CATALOG_PRODUCT_ENTITY_MEDIA_GALLERY)) {
					for (String url : childImgs.values()) {
						for (Long attrId : mediaGalleryAttributes)
							caproenmega.add(attrId, url);
					}
				}
				
			}

			if (GenerationConfig.isIncluded(DataType
					.CATALOG_PRODUCT_ENTITY_MEDIA_GALLERY))
				caproenmega.done();
				
			item.listingProgress.incrementProgress();
			
			if (GenerationConfig.isIncluded(DataType.CATALOG_PROUCT_ENTITY_MEDIA_GALLERY_VALUE) ||
					GenerationConfig.isIncluded(DataType.CATALOG_PRODUCT_ENTTY_MEDIA_GALLERY_VALUE_ENTITY)) {
				
				// Map<url, Map<attributeId, valueId>>
				Map<String, Map<Long, Long>> savedImages = new HashMap<>();
				
				Lineup lineup = item.getLineup();
				Brand brand = Brand.collection.getById(lineup.getBrandId());
				
				try { savedImages = loadProductImageCache(lineup.getCode(), brand.getCode()); }
				catch (Exception exc) { JLog.printStackTrace(exc); }
			
	
				for (Entry<Long, HashMap<Integer, String>> entry : images.entrySet()) {
					
					Long pid = entry.getKey();
					
					for (Entry<Integer, String> entry1 : entry.getValue().entrySet()) {
						
						int position = entry1.getKey();
						String url = entry1.getValue();
						
						for (Long attrId : mediaGalleryAttributes) {
							
							if (!savedImages.containsKey(url)) {
								JLog.error(new StringBuilder("IMAGE NOT FOUND _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _ _")
										.append(System.lineSeparator()).append(url));
								
								for (String tmpUrl : savedImages.keySet())
									JLog.debug(tmpUrl);
								
								throw new Exception("Image not saved: " + url);
							}
							
							if (!savedImages.get(url).containsKey(attrId)) {
								throw new Exception(url + " not set for attribute: "
										+ attrId + " (" + CatalogProductAttribute.getCode(attrId) + ")");
							}
							
							builderMediaGalleryValueDelete.add(pid);
							
							if (GenerationConfig.isIncluded(DataType
									.CATALOG_PROUCT_ENTITY_MEDIA_GALLERY_VALUE)) {
								builderMediaGalleryValue.add(pid,
										savedImages.get(url).get(attrId),
										position, url);
							}
	
							if (GenerationConfig.isIncluded(DataType
									.CATALOG_PRODUCT_ENTTY_MEDIA_GALLERY_VALUE_ENTITY)) {
								builderMediaGalleryValueToEntity.add(pid,
										savedImages.get(url).get(attrId));
							}
						}
							
					}
				}

			}
		}


		if (GenerationConfig.isIncluded(DataType
				.CATALOG_PRODUCT_ENTITY_VARCHAR_IMAGES))
			CatalogProductEntityVarchar.flush();

		if (GenerationConfig.isIncluded(DataType
				.CATALOG_PROUCT_ENTITY_MEDIA_GALLERY_VALUE) ||
				GenerationConfig.isIncluded(DataType
				.CATALOG_PRODUCT_ENTTY_MEDIA_GALLERY_VALUE_ENTITY)) {
			
			builderMediaGalleryValueDelete.done();

			if (GenerationConfig.isIncluded(DataType
					.CATALOG_PROUCT_ENTITY_MEDIA_GALLERY_VALUE))
				builderMediaGalleryValue.done();
			
			if (GenerationConfig.isIncluded(DataType
					.CATALOG_PRODUCT_ENTTY_MEDIA_GALLERY_VALUE_ENTITY))
				builderMediaGalleryValueToEntity.done();
		}

		for (Listing item : items)
			item.listingProgress.incrementProgress();
	}
	
	private Map<String, Map<Long, Long>> loadProductImageCache(String lineupCode, String brandCode) throws JSchException, SQLException {
		
		Map<String, Map<Long, Long>> images = new HashMap<>();
		
		StringBuilder sqlBuilder = new StringBuilder("SELECT * FROM ")
				.append(MageDb.table("catalog_product_entity_media_gallery"))
				.append(" WHERE `value` LIKE '/").append(lineupCode).append("/%'")
				.append(" OR `value` LIKE '/staticimages/features/")
					.append(brandCode.toLowerCase()).append("/%'")
				.append("GROUP BY `value`, `attribute_id`, `value_id` ORDER BY `value_id` DESC");
		
		JLog.debug(sqlBuilder.toString());
		DataQuery dq = MageDb.getDQ();
		dq.query(sqlBuilder.toString());
		
		while (dq.next()) {
			
			String url = dq.getString("value");
			long attributeId = dq.getInt("attribute_id");
			Long valueId = dq.getLong("value_id");
			
			if (!images.containsKey(url))
				images.put(url, new HashMap<>());
			
			if (!images.get(url).containsKey(attributeId))
				images.get(url).put(attributeId, valueId);
			else if (valueId < images.get(url).get(attributeId))
				images.get(url).put(attributeId, valueId);
		}
		
		dq.close();
		
		return images;
	}
	
	private AbstractSqlBuilder<String> builderMediaGalleryValueDelete() {

		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		return new AbstractSqlBuilder<String>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("DELETE FROM ")
					.append(MageDb.table("catalog_product_entity_media_gallery_value"))
					.append(" WHERE `entity_id` IN (")
					.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... item) throws Exception {
				
				getStringBuilder()
					.append(item[0])
					.append(", ");
			
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 2,
						getStringBuilder().length())
						.append(")");
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
			
		};
	}

	private AbstractSqlBuilder<String> builderMediaGalleryValue(AbstractSqlBuilder<String> deleter) {
		
		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		return new AbstractSqlBuilder<String>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
					.append(MageDb.table("catalog_product_entity_media_gallery_value"))
					.append(" (`value_id`, `store_id`, `entity_id`, `position`) VALUES")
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
						.append(item[1]).append(", 0, ")
						.append(item[0]).append(", ")
						.append(item[2]).append("),");
			
				return null;
			}

			@Override
			protected void query() throws Exception {
				
				deleter.done();

				getStringBuilder().delete(getStringBuilder().length() - 1,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			}
			
		};
	}
	
	private AbstractSqlBuilder<String> builderMediaGalleryValueToEntity() {

		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<String>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT IGNORE INTO ")
						.append(MageDb.table("catalog_product_entity_media_gallery_value_to_entity"))
						.append(" (`value_id`, `entity_id`) VALUES")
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
						.append(item[1]).append(", ")
						.append(item[0]).append("),");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 1,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			};
		
		};
		
		return builder;
	}
	
}
