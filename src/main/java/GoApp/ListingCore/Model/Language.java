package GoApp.ListingCore.Model;

import java.io.NotActiveException;

public enum Language {

	ADMIN(0L), EN_UK(1L), EN_US(2L), DE(3L),
	FR(4L), IT(5L), JA(11L), ES(6L),
	NL(7L), SV(8L);
	
	public static final Language DEFAULT = EN_UK;
	
	Long languageId;
	Language(Long id) {
		languageId = id;
	}
	
	public Long getId() {
		return languageId;
	}
	
	public static Language byId(Long id) throws NotActiveException {
		
		for (Language l : Language.values()) {
			if (l.getId() == id)
				return l;
		}
		
		throw new NotActiveException("Language with ID - " + id + " is not implemented");
	}
}
