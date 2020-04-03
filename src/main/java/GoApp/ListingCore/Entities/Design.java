package GoApp.ListingCore.Entities;

import java.util.Collection;
import java.util.HashMap;

import GoApp.ListingCore.Entities.Collection.DesignCollection;
import GoApp.ListingCore.Model.Language;
import GoApp.ListingCore.Model.Titled;

public class Design extends ExtraEntity implements Titled, AbstractExtraAttribute {
	
	public static DesignCollection collection = new DesignCollection();
	private HashMap<Language, Collection<String>> titlesCache = new HashMap<>();
	
	private Long lineupId;
	private Boolean isFloating = false;
	
	// <ProductColorId, IsApproved>
	private HashMap<Long, Boolean> availableProducts = new HashMap<>();

	public Design(Long designId, String code, String name,
			Boolean isFloating, Long lineupId) throws Exception {
		
		super(designId, code, name);
		
		this.lineupId = lineupId;
		this.isFloating = isFloating;
	} 
	
	public void addAvailableProduct(Long caseTypeColorId, Boolean isApproved) {
		availableProducts.put(caseTypeColorId, isApproved);
	}
	
	public Long getLineupId() {
		return lineupId;
	}
	
	public Boolean isFloating() {
		return isFloating;
	}
	
	public HashMap<Long, Boolean> getAvailableProducts() {
		return availableProducts;
	}
	
	public Boolean isApproved(Long caseId) {
		if (!availableProducts.containsKey(caseId))
			return false;
		return availableProducts.get(caseId);
	}

	@Override
	public TitleTableConfig getTitleTableConfig() {
		return new TitleTableConfig("LanguageID", "Title",
				"SELECT `LanguageID`, `Title` FROM `cfxb2b_db`.`design_titles`"
				+ " WHERE `DesignID` = " + getId());
	}

	@Override
	public void dispose() {
		availableProducts.clear();
		clearTitles();
	}

	@Override
	public HashMap<Language, Collection<String>> getTitles() {
		return titlesCache;
	}
	
	@Override
	public Long getEntityId() {
		return getId();
	}

	@Override
	public Long getEntityTypeId() {
		return 2L;
	}
}
