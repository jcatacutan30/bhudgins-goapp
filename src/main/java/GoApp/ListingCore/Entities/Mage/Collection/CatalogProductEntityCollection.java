package GoApp.ListingCore.Entities.Mage.Collection;

public class CatalogProductEntityCollection {
	
//	private HashMap<Long, CatalogProductEntity> cache = new HashMap<>();
	
//	public CatalogProductEntity getBySku(String sku) throws Exception {
//		
//		CatalogProductEntity cpe = getBySkuFromCache(sku);
//		
//		if (cpe != null)
//			return cpe;
//		
//		return new Insistor<CatalogProductEntity> (new InsistAction<CatalogProductEntity>(sku) {
//			@Override
//			protected CatalogProductEntity action(Object... param) throws Exception {
//				return queryBySku((String) param[0]);
//			}
//		} , 2, 0, "Fetch catalog_product_entity by sku - " + sku).run();
//	}
	
//	private CatalogProductEntity getBySkuFromCache(String sku) {
//		
//		Stream<CatalogProductEntity> stream = cache.values()
//				.stream().filter(cpe -> cpe.getSku().equals(sku));
//		
//		if (stream.count() == 0) {
//			stream.close();
//			return null;
//		}
//		
//		return stream.findFirst().get();
//	}
	
//	private CatalogProductEntity queryBySku(String sku) throws Exception {
//		
//		String sql = "SELECT * FROM " + MageDb.table("catalog_product_entity")
//				+ " WHERE `sku` = '" + sku + "'";
//		
//		CatalogProductEntity catProdEntity = null;
//		
//		DataQuery dq = MageDb.getDQ();
//		dq.query(sql);
//		
//		while (dq.next()) {
//			
//			catProdEntity = new CatalogProductEntity(
//					dq.getLong("entity_id"), dq.getString("sku"));
//			cache.put(catProdEntity.getId(), catProdEntity);
//		}
//		
//		dq.close();
//		
//		if (catProdEntity == null)
//			throw new Exception("Catalog Product Entity with SKU - " + sku + " - was not found");
//		
//		return catProdEntity;
//	}
}
