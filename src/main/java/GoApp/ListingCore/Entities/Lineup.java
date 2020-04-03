package GoApp.ListingCore.Entities;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import GoApp.ListingCore.Entities.Collection.LineupCollection;
import GoApp.ListingCore.Model.Language;
import GoApp.ListingCore.Model.Titled;

public class Lineup extends ExtraEntity implements Titled, AbstractExtraAttribute {
	
	public static LineupCollection collection = new LineupCollection();
	private HashMap<Language, Collection<String>> titlesCache = new HashMap<>();
	
	private Long brandId;	
	
	public Lineup(long id, String code, String name, Long brandId) {
		
		super(id, code, name);
		this.brandId = brandId;
	}
	
	public Long getBrandId() {
		return brandId;
	}

	@Override
	public TitleTableConfig getTitleTableConfig() {
		return new TitleTableConfig("LanguageID", "Title",
				"SELECT `LanguageID`, `Title` FROM `cfxb2b_db`.`lineup_titles`"
				+ " WHERE `LineupID` = " + getId());
	}

	@Override
	public void dispose() {
		brandId = null;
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
		return 4L;
	}
}
