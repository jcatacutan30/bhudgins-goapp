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
import GoApp.ListingCore.Entities.Mage.Attribute;
import GoApp.ListingCore.Model.Listing;
import GoApp.ListingCore.TableBuilder.AbstractSqlBuilder;
import GoApp.ListingCore.TableBuilder.CatalogProductEntityVarchar;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;

public class ImageGalleryWorker extends AbstractWorker<Listing> {

//	private static final Attribute[] mediaGalleryAttributes = { Attribute.MediaGallery,
//			Attribute.Gallery, Attribute.SwatchImage };
	private static final Attribute[] mediaGalleryAttributes = { Attribute.Gallery };
	
	private static final Attribute[] varCharAttributes = { Attribute.Image,
			Attribute.SmallImage, Attribute.Thumbnail };
		
	public ImageGalleryWorker(AbstractFacilitator<Listing> facilitator) {
		super(facilitator, true, 10);
	}

	@Override
	protected void process(Listing item) throws Exception { }

	private AbstractSqlBuilder<String> caProEnMeGa() {

		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		return new AbstractSqlBuilder<String>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
					.append(MageDb.table("catalog_product_entity_media_gallery"))
					.append(" (`attribute_id`, `value`, `media_type`)")
					.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... item) throws Exception {
				
				getStringBuilder()
					.append(" SELECT * FROM (")
						.append(" SELECT ")
							.append(item[0]).append(" AS `attribute_id`, ")
							.append("? AS `value`, 'image'")
					.append(" ) AS `tmp` WHERE NOT EXISTS (")
						.append("SELECT * FROM ").append(MageDb.table("catalog_product_entity_media_gallery"))
						.append(" WHERE `attribute_id` = ").append(item[0])
						.append(" AND `value` = ?")
					.append(") UNION");
				
				getValues().add(item[1].toString());
				getValues().add(item[1].toString());
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 6,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.preparedQueryString(getStringBuilder()
						.toString(), getValues());
				dq.close();
			}
			
		};
	}
	
	
	@Override
	protected void processBatch(Collection<Listing> items) throws Exception {
		
		AbstractSqlBuilder<String> caproenmega = caProEnMeGa();
	
		HashMap<Long, HashMap<Integer, String>> images = new HashMap<>();
		
		for (Listing item : items) {
			
			HashMap<Integer, String> imgs = Image.get(Brand.collection.getById(
					item.getLineup().getBrandId()), item.getLineup());
			
			images.put(item.getProductId(), imgs);
			
			for (String url : imgs.values()) {
				
				for (Attribute attr : varCharAttributes)
					CatalogProductEntityVarchar.add(item.getProductId(), attr, 0, url);
				
				for (Attribute attr : mediaGalleryAttributes)
					caproenmega.add(attr.id(), url);
			}
			
			for (Listing child : item.getChildren()) {

				HashMap<Integer, String> childImgs = Image.get(
						child.getDesign(), child.getDevice().getCase(),
						child.getDevice().getDevice());
				
				images.put(child.getProductId(), childImgs);

				for (String url : childImgs.values()) {
					
					for (Attribute attr : varCharAttributes)
						CatalogProductEntityVarchar.add(child.getProductId(), attr, 0, url);
					
					for (Attribute attr : mediaGalleryAttributes)
						caproenmega.add(attr.id(), url);
				}
				
			}
		}
		
		CatalogProductEntityVarchar.flush();
		caproenmega.done();
		
		
		AbstractSqlBuilder<String> builderMediaGalleryValue = builderMediaGalleryValue();
		AbstractSqlBuilder<String> builderMediaGalleryValueToEntity = builderMediaGalleryValueToEntity();

		for (Listing item : items) {
			
			Lineup lineup = item.getLineup();
			Brand brand = Brand.collection.getById(lineup.getBrandId());
			
			// Map<url, Map<attributeId, valueId>>
			Map<String, Map<Integer, Long>> savedImages = loadProductImageCache(lineup.getCode(), brand.getCode());
	
			for (Entry<Long, HashMap<Integer, String>> entry : images.entrySet()) {
				
				Long pid = entry.getKey();
				
				for (Entry<Integer, String> entry1 : entry.getValue().entrySet()) {
					
					int position = entry1.getKey();
					String url = entry1.getValue();
					
					for (Attribute attr : mediaGalleryAttributes) {
						
						if (!savedImages.containsKey(url))
							throw new Exception("Image not saved: " + url);
						
						if (!savedImages.get(url).containsKey(attr.id())) {
							throw new Exception(url + " not set for attribute: "
									+ attr.name() + " (" + attr.id() + ")");
						}
						
						builderMediaGalleryValue.add(pid,
								savedImages.get(url).get(attr.id()),
								position, url);

						builderMediaGalleryValueToEntity.add(pid,
								savedImages.get(url).get(attr.id()));
					}
						
				}
			}
		}
		
		builderMediaGalleryValue.done();
		builderMediaGalleryValueToEntity.done();
	}
	
	private Map<String, Map<Integer, Long>> loadProductImageCache(String lineupCode, String brandCode) throws JSchException, SQLException {
		
		// Map<url, Map<attributeId, valueId>>
		Map<String, Map<Integer, Long>> images = new HashMap<>();
		
		StringBuilder sqlBuilder = new StringBuilder("SELECT * FROM ")
				.append(MageDb.table("catalog_product_entity_media_gallery"))
				.append(" WHERE `value` LIKE '/").append(lineupCode).append("/%'")
				.append(" OR `value` LIKE '/staticimages/features/")
					.append(brandCode.toLowerCase()).append("/%'");
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sqlBuilder.toString());
		
		while (dq.next()) {
			
			String url = dq.getString("value");
			int attributeId = dq.getInt("attribute_id");
			Long valueId = dq.getLong("value_id");
			
			if (!images.containsKey(url))
				images.put(url, new HashMap<>());
			
			images.get(url).put(attributeId, valueId);
		}
		
		dq.close();
		
		return images;
	}

	private AbstractSqlBuilder<String> builderMediaGalleryValue() {
		
		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		return new AbstractSqlBuilder<String>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT INTO ")
					.append(MageDb.table("catalog_product_entity_media_gallery_value"))
					.append(" (`value_id`, `store_id`, `entity_id`, `position`)")
					.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... item) throws Exception {
				
				getStringBuilder()
					.append(" SELECT * FROM (")
						.append(" SELECT ")
							.append(item[1]).append(" AS `value_id`, 0 AS `store_id`, ")
							.append(item[0]).append(" AS `entity_id`, ")
							.append(item[2]).append(" AS `position`")
					.append(" ) AS `tmp` WHERE NOT EXISTS (")
							.append("SELECT * FROM ").append(MageDb.table("catalog_product_entity_media_gallery_value"))
							.append(" WHERE `value_id` = ").append(item[1])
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
	}
	
	private AbstractSqlBuilder<String> builderMediaGalleryValueToEntity() {

		StringBuilder sqlBuilder = new StringBuilder();
		List<String> values = new ArrayList<>();
		
		AbstractSqlBuilder<String> builder = new AbstractSqlBuilder<String>() {

			@Override
			protected String getInitialSql() {
				return new StringBuilder("INSERT IGNORE INTO ")
						.append(MageDb.table("catalog_product_entity_media_gallery_value_to_entity"))
						.append(" (`value_id`, `entity_id`) ")
						.toString();
			}

			@Override
			protected StringBuilder getStringBuilder() { return sqlBuilder; }

			@Override
			protected List<String> getValues() { return values; }

			@Override
			protected String addItem(Object... item) throws Exception {
				
				getStringBuilder()
					.append(" SELECT * FROM (")
						.append(" SELECT ")
							.append(item[1]).append(" AS `value_id`, ")
							.append(item[0]).append(" AS `entity_id`")
					.append(") AS `tmp` UNION");
				
				return null;
			}

			@Override
			protected void query() throws Exception {

				getStringBuilder().delete(getStringBuilder().length() - 6,
						getStringBuilder().length());
				
				DataQuery dq = MageDb.getDQ();
				dq.dataQuery(getStringBuilder().toString());
				dq.close();
			};
		
		};
		
		builder.setSqlBytesLimit(100_000L);
		
		return builder;
	}
	
}
