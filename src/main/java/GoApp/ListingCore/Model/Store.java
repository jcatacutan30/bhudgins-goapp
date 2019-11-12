package GoApp.ListingCore.Model;

public enum Store {

	UK(1, Language.EN_UK), DE(2, Language.DE), IT(3, Language.IT),
	US(4, Language.EN_US), FR(5, Language.FR), JP(6, Language.JA);

	int id;
	Language language;
	Store(int i, Language lang) {
		id = i;
		language = lang;
	}
	
	public int getId() {
		return id;
	}
	
	public Language getLanguage() {
		return language;
	}
	
	public static Store getByLanguage(Language lang) throws Exception {
		for (Store store : Store.values()) {
			if (store.getLanguage() == lang)
				return store;
		}
		throw new Exception("Store with language - " + lang.name() + " - does not exist");
	}
}
