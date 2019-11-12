package GoApp.ListingCore.Generation.Images;

import java.util.Map;

public class ImageAssignItem {
	
	String sku;
	Map<String, String> imageUrls;

	public ImageAssignItem(String sku, Map<String, String> imageUrls) {
		
		this.sku = sku;
		this.imageUrls = imageUrls;
	}
	
	public String getSku() {
		return sku;
	}
	
	public Map<String, String> getImageUrls() {
		return imageUrls;
	}
	
	@Override
	public String toString() {
		return sku + " - " + imageUrls.size() + " images";
	}
}
