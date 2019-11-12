package GoApp.ListingCore.Entities.Mage;

import GoApp.ListingCore.Entities.Mage.Collection.CatalogProductEntityCollection;

public class CatalogProductEntity {
	
	public static CatalogProductEntityCollection collection = new CatalogProductEntityCollection();

	private Long id;
	private String sku;
	
	public CatalogProductEntity(Long id, String sku) {
		this.id = id;
		this.sku = sku;
	}
	
	public Long getId() {
		return id;
	}
	
	public String getSku() {
		return sku;
	}
	
//	public void clearAttachedImages() throws SQLException, JSchException {
//		
//		String sql = "DELETE FROM " + MageDb.table("catalog_product_entity_varchar")
//				+ " WHERE `entity_id` = " + getId()
//				+ " AND `attribute_id` IN (48, 87, 88, 89, 90, 96, 133)";
//		
//		DataQuery dq = MageDb.getDQ();
//		dq.dataQuery(sql);
//		dq.close();
//		
//
//		sql = "DELETE FROM " + MageDb.table("catalog_product_entity_media_gallery_value")
//				+ " WHERE `entity_id` = " + getId();
//		
//		dq = MageDb.getDQ();
//		dq.dataQuery(sql);
//		dq.close();
//	}

//	public void setImages(Map<String, String> urls) throws Exception {
//		
//		clearAttachedImages();
//		
//		Long pid = getId();
//		
//		for (Entry<String, String> entry : urls.entrySet()) {
//			
//			Integer position = Integer.parseInt(entry.getKey());
//			String url = entry.getValue();
//			
//
//			new Insistor<Object> (new InsistAction<Object>(url, position, pid) {
//				@Override
//				protected Object action(Object... param) throws Exception {
//					
//					List<Long> mediaGalleryAttributes = Arrays.asList(MediaGalleryCollection.mediaGalleryAttributeIds);
//					List<Long> varCharAttributes = Arrays.asList(MediaGalleryCollection.varcharAttributeIds);
//					
//					String uri = (String) param[0];
//					int pos = (int) param[1];
//					long prodId = (long) param[2];
//					
//					for (Long attributeId : MediaGalleryCollection.attributeIds) {
//						
//						MediaGallery img = new MediaGallery(uri, attributeId);
//						
//						if (mediaGalleryAttributes.contains(attributeId)) {
//							img.save();
//							img.attachMediaGalleryToProduct(pos, prodId);
//						}
//						
//						if (varCharAttributes.contains(attributeId))
//							img.attachVarCharToProduct(prodId);
//					}
//					
//					return null;
//				}
//			} , 2, 0, "Attach " + url + " to " + getSku()).run();
//		}
//	}
	
	@Override
	public String toString() {
		return getId() + " - " + getSku();
	}
}
