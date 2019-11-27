package GoApp.ListingCore.Model;

import java.util.concurrent.atomic.AtomicInteger;

public class ListingProgress {

	/**
	 * 1 - Full Lineup
	 * 1 - Variations
	 * 1 - CatalogProduct
	 * 1 - Data
	 * 1 - Images
	 * 
	 */
	
	public AtomicInteger total = new AtomicInteger(5);
	public AtomicInteger completed = new AtomicInteger();
}
