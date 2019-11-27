package GoApp.ListingCore.Entities.Mage;

public class CatalogProductEntity {
	
	public static final String TYPE_SIMPLE = "simple";
	public static final String TYPE_CONFIGURABLE = "configurable";

	private Long id;
	private String sku;
	private String type;
	
	public CatalogProductEntity(Long id, String type, String sku) {
		this.id = id;
		this.sku = sku;
		this.type = type;
	}
	
	public CatalogProductEntity(String type, String sku) {
		this(0L, type, sku);
	}
	
	public Long getId() {
		return id;
	}
	
	public String getType() {
		return type;
	}
	
	public String getSku() {
		return sku;
	}
	
	@Override
	public String toString() {
		return getId() + " - " + getType() + " - " + getSku();
	}
}
