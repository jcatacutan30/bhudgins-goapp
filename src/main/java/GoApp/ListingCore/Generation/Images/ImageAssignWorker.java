package GoApp.ListingCore.Generation.Images;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Mage.MediaGallery;
import GoApp.ListingCore.Entities.Mage.MediaGalleryCollection;
import JLog2.JLog;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;

public class ImageAssignWorker extends AbstractWorker<ImageAssignItem> {
		
	public ImageAssignWorker(AbstractFacilitator<ImageAssignItem> facilitator) {
		super(facilitator, true, 20);
	}

	@Override
	protected void process(ImageAssignItem item) throws Exception { }
	

	@Override
	protected void processBatch(Collection<ImageAssignItem> items) throws Exception {

		String nme = "";
		for (ImageAssignItem item : items)
			nme = nme + item.toString() + ", ";
		nme = nme.substring(0, nme.length() - 2);
		
		JLog.debug("Assigning images to " + nme);

		try {
			clearSkuImages(items);
			setSkuImages(items);
		} catch (Exception exc) {
			JLog.printStackTrace(exc);
			throw exc;
		}
	}
	
	private void clearSkuImages(Collection<ImageAssignItem> items) throws SQLException, JSchException {
		
		String skus = "";
		for (ImageAssignItem item : items)
			skus = skus + "'" + item.getSku() + "',";
		skus = skus.substring(0, skus.length() - 1);

		String sql = "DELETE FROM " + MageDb.table("catalog_product_entity_varchar")
				+ " WHERE `entity_id` IN ("
					+ " SELECT `entity_id` FROM " + MageDb.table("catalog_product_entity")
					+ " WHERE `sku` IN (" + skus + ")"
				+ ") AND `attribute_id` IN (48, 87, 88, 89, 90, 96, 133)";
		
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
		

		sql = "DELETE FROM " + MageDb.table("catalog_product_entity_media_gallery_value")
				+ " WHERE `entity_id` IN ("
					+ " SELECT `entity_id` FROM " + MageDb.table("catalog_product_entity")
					+ " WHERE `sku` IN  (" + skus + ")"
				+ ")";
		
		dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}
	
	private void setSkuImages(Collection<ImageAssignItem> items) throws JSchException, SQLException {
		
		try {
		String skus = "";
		for (ImageAssignItem item : items)
			skus = skus + "'" + item.getSku() + "',";
		skus = skus.substring(0, skus.length() - 1);

		List<Long> mediaGalleryAttributes = Arrays.asList(MediaGalleryCollection.mediaGalleryAttributeIds);
		List<Long> varCharAttributes = Arrays.asList(MediaGalleryCollection.varcharAttributeIds);
		
		String sqlSave = "INSERT INTO " + MageDb.table("catalog_product_entity_media_gallery")
			+ " (`attribute_id`, `value`, `media_type`)";
		
		String sqlMgValue = "INSERT INTO " + MageDb.table("catalog_product_entity_media_gallery_value")
			+ " (`value_id`, `store_id`, `entity_id`, `position`) VALUES";
		
		String sqlMgValueEntity = "INSERT IGNORE INTO " + MageDb.table("catalog_product_entity_media_gallery_value_to_entity")
			+ " (`value_id`, `entity_id`) VALUES";
		
		String sqlVarChar = "INSERT IGNORE INTO " + MageDb.table("catalog_product_entity_varchar")
			+ " (`attribute_id`, `store_id`, `entity_id`, `value`) VALUES";
		
		for (ImageAssignItem item : items) {
			
			String sqlGetProductId = "(SELECT `entity_id` FROM " + MageDb.table("catalog_product_entity")
				+ " WHERE `sku` = '" + item.getSku() + "')";
			
			int ctrTmpTableName = 0;
			
			for (Entry<String, String> entry : item.imageUrls.entrySet()) {
				
				Integer position = Integer.parseInt(entry.getKey());
				String url = MediaGallery.validateUrl(entry.getValue());
				
				for (Long attributeId : MediaGalleryCollection.attributeIds) {
					
					String sqlGetMediaGalleryId = "(SELECT `value_id` FROM " + MageDb.table("catalog_product_entity_media_gallery")
						+ " WHERE `value` = '" + url + "' AND `attribute_id` = " + attributeId + ")";
					
					if (mediaGalleryAttributes.contains(attributeId)) {
						
						sqlSave = sqlSave + " SELECT * FROM (SELECT " + attributeId + ", '" + url + "', 'image') AS `tmp_" + ctrTmpTableName++  + "`"
								+ " WHERE NOT EXISTS ("
								+ " SELECT * FROM " + MageDb.table("catalog_product_entity_media_gallery")
										+ " WHERE `attribute_id` = " + attributeId + " AND `value` = '" + url + "'"
									+ " ) UNION";
						
						sqlMgValue = sqlMgValue + " (" + sqlGetMediaGalleryId + ", 0, " + sqlGetProductId + ", " + position + "),";
						sqlMgValueEntity = sqlMgValueEntity  + " (" + sqlGetMediaGalleryId + ", " + sqlGetProductId + "),";
					}
					
					if (varCharAttributes.contains(attributeId)) {
						sqlVarChar = sqlVarChar + " (" + attributeId + ", 0, " + sqlGetProductId + ", '" + url + "'),";
					}
				}
			}
		}
		
		sqlSave = sqlSave.substring(0, sqlSave.length() - 6);
		sqlMgValue = sqlMgValue.substring(0, sqlMgValue.length() - 1);
		sqlMgValueEntity = sqlMgValueEntity.substring(0, sqlMgValueEntity.length() - 1);
		sqlVarChar = sqlVarChar.substring(0, sqlVarChar.length() - 1);
		
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sqlSave);
		dq.close();
		
		dq = MageDb.getDQ();
		dq.dataQuery(sqlMgValue);
		dq.close();
		
		dq = MageDb.getDQ();
		dq.dataQuery(sqlMgValueEntity);
		dq.close();
		
		dq = MageDb.getDQ();
		dq.dataQuery(sqlVarChar);
		dq.close();
		} catch (Exception exc) {
			JLog.printStackTrace(exc);
		}
	}
		
	
}
