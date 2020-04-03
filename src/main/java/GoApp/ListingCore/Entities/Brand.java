package GoApp.ListingCore.Entities;

import java.util.ArrayList;
import java.util.Collection;

import GoApp.ListingCore.Entities.Collection.BrandCollection;

public class Brand extends ExtraEntity implements AbstractExtraAttribute {
	
	public static BrandCollection collection = new BrandCollection();

	private Boolean hasMaxPackaging;
	private Boolean isCustom;
	private Long featurePhotoBrandId;
	private Boolean isPhoneOnlyPackaging;
	private Long priceCategoryId;
	private Boolean isEnglishOnly;
	
	/**
	 * Creates a new Brand object
	 * 
	 * @param id Brand ID
	 * @param code SKU / code of brand. e.g. LFC
	 * @param name short, non-title name of brand
	 * @param hasMaxPackaging if the brand has available packaging for the largest devices
	 * @param isCustom if the brand is a custom case
	 * @param featurePhotoBrandId the brand id of the brand of which packaging should be used
	 * @param isPhoneOnlyPackaging if the brand is only available for phone packaging
	 * @param priceCategoryId Price category
	 * @param isEnglishOnly indicates whether the brands listings should not be translated
	 * 
	 */
	public Brand(long id, String code, String name,
			Boolean hasMaxPackaging, Boolean isCustom,
			Long featurePhotoBrandId, Boolean isPhoneOnlyPackaging,
			Long priceCategoryId, Boolean isEnglishOnly) {
		
		super(id, code, name);

		this.hasMaxPackaging = hasMaxPackaging;
		this.isCustom = isCustom;
		this.featurePhotoBrandId = featurePhotoBrandId;
		this.isPhoneOnlyPackaging = isPhoneOnlyPackaging;
		this.priceCategoryId = priceCategoryId;
		this.isEnglishOnly = isEnglishOnly;
		
	}
	
	public Boolean hasMaxPackaging() {
		return hasMaxPackaging;
	}
	
	public Boolean isCustom() {
		return isCustom;
	}
	
	public Long getFeaturePhotoBrandId() {
		return featurePhotoBrandId;
	}
	
	public Boolean isPhoneOnlyPackaging() {
		return isPhoneOnlyPackaging;
	}
	
	public Long priceCategoryId() {
		return priceCategoryId;
	}
	
	public Boolean isEnglishOnly() {
		return isEnglishOnly;
	}

	@Override
	public void dispose() {
		
		hasMaxPackaging = isCustom = isPhoneOnlyPackaging = isEnglishOnly = null;
		featurePhotoBrandId = priceCategoryId = null;
	}	
	
	private static Collection<Long> headCaseDesignsId = new ArrayList<>();
	static {
		headCaseDesignsId.add(61L);
		headCaseDesignsId.add(2L);
		headCaseDesignsId.add(16L);
		headCaseDesignsId.add(14L);
		headCaseDesignsId.add(7L);
		headCaseDesignsId.add(10L);
	}
	
	public static Boolean isHeadCaseDesigns(Long brandId) {
		return headCaseDesignsId.contains(brandId);
	}
	
	@Override
	public Long getEntityId() {
		return getId();
	}

	@Override
	public Long getEntityTypeId() {
		return 8L;
	}
}
