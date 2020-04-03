package GoApp.ListingCore.Entities;

import org.apache.commons.text.WordUtils;

import GoApp.ListingCore.Entities.Collection.ExtraEntityTypeCollection;

public class ExtraEntityType extends AbstractEntity {
	
	public static final String LINEUP = "lineup";
	public static final String DESIGN = "design";
	public static final String LICENSE = "license";
	public static final String DEVICE_BRAND = "device_brand";
	
	public static ExtraEntityTypeCollection collection = new ExtraEntityTypeCollection();
	
	public ExtraEntityType(Long id, String code) {
		super(id, code, code);
	}
	
	@Override
	public String toString() {
		return WordUtils.capitalizeFully(code.get().replace("_", " "));
	}

	@Override
	public void dispose() {
		/* Nothing */
	}
}
