package GoApp.ListingCore.Entities.Mage;

public enum Attribute {

	DummyDevice(-1, "device"),
	DummyCaseType(-2, "case_type"),
	
	Name(73, "name"),
	Sku(74, "sku"),
	Description(75, "description"),
	ShortDescription(76, "short_description"),
	Price(77, "price"),
	Weight(82, "weight"),
	MetaTitle(84, "meta_title"),
	MetaKeyword(85, "meta_keyword"),
	MetaDescription(86, "meta_description"),
	Image(87, "image"), // varchar
	SmallImage(88, "small_image"), // varchar
	Thumbnail(89, "thumbnail"), // varchar
	MediaGallery(90, "media_gallery"), // mediaGallery
	Gallery(96, "gallery"), // mediaGallery ?
	Status(97, "status"),
	Visibility(99, "visibility"),
	OptionContainer(106, "option_container"),
	QuantityAndStockStatus(115, "quantity_and_stock_status"),
	MsrpDisplayActualPrice(118, "msrp_display_actual_price"),
	UrlKey(121, "url_key"),
	GiftMessage(127, "gift_message"),
	SwatchImage(134, "swatch_image"), // mediaGallery
	TaxClassId(135, "tax_class_id")
	;
	
	int id;
	String code;
	Attribute(int i, String c) {
		id = i;
		code = c;
	}
	
	public String code() {
		return code;
	}
	
	public int id() {
		return id;
	}
	
	@Override
	public String toString() {
		return Integer.toString(id());
	}
}
