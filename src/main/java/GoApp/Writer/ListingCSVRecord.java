package GoApp.Writer;

import java.util.HashMap;

import GoApp.ListingCore.Model.Listing;

public class ListingCSVRecord {

	HashMap<ListingCSVHeader, Object> record;
	
	public ListingCSVRecord(Listing listing) {
		
		record = new HashMap<>();
		
		for (ListingCSVHeader head : ListingCSVHeader.values()) {
			
			if (listing.getProperty(head.label) != null)
				record.put(head, listing.getProperty(head.label));
			
			else if (head.defaultValue != null)
				record.put(head, head.defaultValue);
			
			else {
				throw new NullPointerException("Unable to get " + head.label + " listing property");
			}
		}
	}
	
	public Object get(ListingCSVHeader head) {
		return record.get(head);
	}
}
