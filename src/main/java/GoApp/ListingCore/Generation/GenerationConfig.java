package GoApp.ListingCore.Generation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;


public class GenerationConfig {
	
	public static enum DataType {
		
		CATALOG_PRODUCT_SUPER_ATTRIBUTE,
		CATALOG_PRODUCT_SUPER_ATTRIBUTE_LABEL,
		
		CATALOG_PRODUCT_WEBSITE,
		
		CATALOG_CATEGORY_PRODUCT,
		
		CATALOG_PRODUCT_SUPER_LINK,
		CATALOG_PRODUCT_RELATION,
		
		CATALOG_INVENTORY_STOCK_ITEM,
		CATALOG_INVENTORY_STOCK_STATUS_REPLICA,
		CATALOG_INVENTORY_STOCK_STATUS,
		
		CATALOG_PRODUCT_ENTITY,
		
		CATALOG_PRODUCT_ENTITY_MEDIA_GALLERY,
		CATALOG_PRODUCT_ENTITY_VARCHAR_IMAGES,
		CATALOG_PROUCT_ENTITY_MEDIA_GALLERY_VALUE,
		CATALOG_PRODUCT_ENTTY_MEDIA_GALLERY_VALUE_ENTITY,
		
		CPE_VARCHAR_PRICE,
		CPE_VARCHAR_URL_KEY,
		CPE_VARCHAR_ETC,
		CPE_VARCHAR_TITLE,
		
		CPE_DECIMAL_PRICE,
		CPE_DECIMAL_WEIGHT,
		
		CPE_TEXT_DESCRIPTION,
		
		CPE_INT_ETC,
		
		CS_FULLTEXT_TITLE,
		CS_FULLTEXT_DESCRIPTION,
		CS_FULLTEXT_ETC,
	
		EAV_VARIATION,
		EAV_EXTRA_ATTRIBUTES
	};
	
	public static enum Mode {
		ALL, PRICE, VARIATION, IMAGE
	};

	private static Collection<DataType> dataTypes = new ArrayList<>();
	
	static {
		
		Mode[] modes = new Mode[] { Mode.ALL };
		setMode(modes);
		
//		include(DataType.EAV_VARIATION);
//		include(DataType.EAV_EXTRA_ATTRIBUTES);
	}
	
	public static void setAll() {

		include(DataType.CATALOG_PRODUCT_SUPER_ATTRIBUTE);
		include(DataType.CATALOG_PRODUCT_SUPER_ATTRIBUTE_LABEL);
		
		include(DataType.CATALOG_PRODUCT_WEBSITE);
		
		include(DataType.CATALOG_CATEGORY_PRODUCT);
		
		include(DataType.CATALOG_PRODUCT_SUPER_LINK);
		include(DataType.CATALOG_PRODUCT_RELATION);

		include(DataType.CATALOG_INVENTORY_STOCK_ITEM);
		include(DataType.CATALOG_INVENTORY_STOCK_STATUS_REPLICA);
		include(DataType.CATALOG_INVENTORY_STOCK_STATUS);
		
		include(DataType.CATALOG_PRODUCT_ENTITY);
		
		include(DataType.CATALOG_PRODUCT_ENTITY_MEDIA_GALLERY);
		include(DataType.CATALOG_PRODUCT_ENTITY_VARCHAR_IMAGES);
		include(DataType.CATALOG_PROUCT_ENTITY_MEDIA_GALLERY_VALUE);
		include(DataType.CATALOG_PRODUCT_ENTTY_MEDIA_GALLERY_VALUE_ENTITY);
		
		include(DataType.CPE_VARCHAR_PRICE);
		include(DataType.CPE_VARCHAR_URL_KEY);
		include(DataType.CPE_VARCHAR_ETC);
		include(DataType.CPE_VARCHAR_TITLE);
		
		include(DataType.CPE_DECIMAL_PRICE);
		include(DataType.CPE_DECIMAL_WEIGHT);
		
		include(DataType.CPE_TEXT_DESCRIPTION);
		
		include(DataType.CPE_INT_ETC);
		
		include(DataType.CS_FULLTEXT_TITLE);
		include(DataType.CS_FULLTEXT_DESCRIPTION);
		include(DataType.CS_FULLTEXT_ETC);
		
		include(DataType.EAV_VARIATION);
		include(DataType.EAV_EXTRA_ATTRIBUTES);
	}
	
	public static void setMode(Mode[] _modes) {
		
		dataTypes.clear();
		
		List<Mode> modes = Arrays.asList(_modes);
		
		if (modes.contains(Mode.ALL)) {
			setAll();
			return;
		}
		
		else if (modes.contains(Mode.PRICE)) {
			include(DataType.CPE_VARCHAR_PRICE);
			include(DataType.CPE_DECIMAL_PRICE);
		}
		
		else if (modes.contains(Mode.VARIATION)) {
			include(DataType.CATALOG_PRODUCT_SUPER_LINK);
			include(DataType.EAV_VARIATION);
			include(DataType.CATALOG_PRODUCT_RELATION);
			include(DataType.EAV_EXTRA_ATTRIBUTES);
		}
		
		else if (modes.contains(Mode.IMAGE)) {
			include(DataType.CATALOG_PRODUCT_ENTITY_MEDIA_GALLERY);
			include(DataType.CATALOG_PRODUCT_ENTITY_VARCHAR_IMAGES);
			include(DataType.CATALOG_PROUCT_ENTITY_MEDIA_GALLERY_VALUE);
			include(DataType.CATALOG_PRODUCT_ENTTY_MEDIA_GALLERY_VALUE_ENTITY);
		}
	}

	public static boolean isIncluded(DataType dataType) {
		return dataTypes.contains(dataType);
	}
	
	public static void exclude(DataType dataType) {
		dataTypes.remove(dataType);
	}
	
	public static void include(DataType dataType) {
		dataTypes.add(dataType);
	}
}
