package GoApp.ListingCore.Entities.Mage;

import GoApp.ListingCore.Entities.Mage.Collection.CatalogProductEntityCollection;

public class CatalogProductEntity {
	
	public static CatalogProductEntityCollection collection = new CatalogProductEntityCollection();
	
	public static final String TYPE_SIMPLE = "simple";
	public static final String TYPE_CONFIGURABLE = "configurable";

	private Long id;
	private String sku;
	
	public CatalogProductEntity(Long id, String sku) {
		this.id = id;
		this.sku = sku;
	}
	
	public CatalogProductEntity() {
		
	}
	
	public Long getId() {
		return id;
	}
	
	public String getSku() {
		return sku;
	}
	
	@Override
	public String toString() {
		return getId() + " - " + getSku();
	}
}
