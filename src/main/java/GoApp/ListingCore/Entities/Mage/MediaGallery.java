package GoApp.ListingCore.Entities.Mage;

public class MediaGallery {
	
	public static MediaGalleryCollection collection = new MediaGalleryCollection();
	
	private Long id;
	private Long attributeId;
	private String url;
	
	public MediaGallery(String url, Long attributeId) {
		this(0L, attributeId, url);
	}
	
	public MediaGallery(Long id, Long attributeId, String url) {
		this.id = id;
		this.attributeId = attributeId;
		this.url = validateUrl(url);
	}
	
	public Long getId() {
		return id;
	}
	
	public String getUrl() {
		return url;
	}
	
	public Long getAttributeId() {
		return attributeId;
	}
	
	public boolean isSaved() {
		
		if (id != null && id > 0L)
			return true;
		
//		refresh();
//		
//		if (id != null && id > 0L)
//			return true;
		
		return false;
	}
	
//	private void refresh() throws Exception {
//
//		Collection<MediaGallery> mgs = MediaGallery.collection.get(url, attributeId);
//		
//		if (mgs.size() > 0) {
//			MediaGallery mg = mgs.iterator().next();
//			id = mg.getId();
//			attributeId = mg.getAttributeId();
//			this.url = mg.getUrl();
//		}
//	}
	
//	public void save() throws Exception {
//		
//		if (isSaved())
//			return;
//
//		new Insistor<Object>(new InsistAction<Object>(url) {
//			protected Object action(Object ...args) throws Exception {
//				_save((String) args[0]);
//				return null;
//			}
//		}, 2, 3, "Save MediaGallery - " + url).run();
//	}
	
	public static String validateUrl(String url) {
		if (!url.startsWith("/"))
			url = "/" + url;
		return url;
	}
	
//	private void _save(String url) throws Exception {
//				
//		String sql = "INSERT IGNORE INTO " + MageDb.table("catalog_product_entity_media_gallery")
//				+ " (`attribute_id`, `value`, `media_type`) VALUES"
//				+ " (" + getAttributeId() + ", '" + getUrl() + "', 'image')";
//		
//		DataQuery dq = MageDb.getDQ();
//		
//		dq.dataQuery(sql);
//		dq.close();
//		
//		refresh();
//	}
	
//	public void attachVarCharToProduct(Long catalogProductEntityId) throws SQLException, JSchException {
//		
//		String sql = "INSERT IGNORE INTO " + MageDb.table("catalog_product_entity_varchar")
//				+ " (`attribute_id`, `store_id`, `entity_id`, `value`) VALUES"
//				+ " (" + getAttributeId() + ", 0, " + catalogProductEntityId + ", '" + getUrl() + "')";
//		
//		DataQuery dq = MageDb.getDQ();
//		
//		dq.dataQuery(sql);
//		dq.close();
//	}

//	public void attachMediaGalleryToProduct(int position, Long catalogProductEntityId) throws Exception {
//		
//		// Return if already assigned
//		Collection<CatalogProductEntity> assignedTo = getProductsAssigned();
//		if (assignedTo.stream().filter(cpe -> cpe.getId() == catalogProductEntityId).count() > 0)
//			return;
//		
//		String sql = "INSERT INTO " + MageDb.table("catalog_product_entity_media_gallery_value")
//				+ " (`value_id`, `store_id`, `entity_id`, `position`) VALUES"
//				+ " (" + getId() + ", 0, " + catalogProductEntityId + ", " + position + ")";
//		
//		DataQuery dq = MageDb.getDQ();
//		
//		dq.dataQuery(sql);
//		dq.close();
//
//		
//		sql = "INSERT IGNORE INTO " + MageDb.table("catalog_product_entity_media_gallery_value_to_entity")
//				+ " (`value_id`, `entity_id`) VALUES"
//				+ " (" + getId() + ", " + catalogProductEntityId + ")";
//		
//		dq = MageDb.getDQ();
//		dq.dataQuery(sql);
//		dq.close();
//	}
	
//	public Collection<CatalogProductEntity> getProductsAssigned() throws Exception {
//		
//		Collection<CatalogProductEntity> prods = new ArrayList<>();
//		
//		if (!isSaved())
//			return prods;
//		
//		String sql = "SELECT `cpemgv`.*, `cpe`.`sku`"
//				+ " FROM " + MageDb.table("catalog_product_entity_media_gallery_value") + " AS `cpemgv`"
//				+ " LEFT JOIN " + MageDb.table("catalog_product_entity") + " AS `cpe` USING (`entity_id`)"
//				+ " WHERE `cpemgv`.`value_id` = " + getId();
//
//		DataQuery dq = MageDb.getDQ();
//		
//		dq.query(sql);
//		
//		while (dq.next()) {
//			prods.add(new CatalogProductEntity(
//					dq.getLong("entity_id"), dq.getString("sku")));
//		}
//		
//		dq.close();
//		
//		return prods;
//	}
}
