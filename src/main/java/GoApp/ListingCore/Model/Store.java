package GoApp.ListingCore.Model;

public enum Store {

	ALL(0, Locale.UK),
	UK(1, Locale.UK), DE(3, Locale.DE), IT(4, Locale.IT),
	US(2, Locale.US), FR(5, Locale.FR), JP(6, Locale.JP);

	int id;
	Locale locale;
	Store(int i, Locale l) {
		id = i;
		locale = l;
	}
	
	public int getId() {
		return id;
	}
	
	public Locale getLocale() {
		return locale;
	}
	
	public Language getLanguage() {
		return getLocale().getLanguage();
	}
	
	public static Store getById(int id) throws Exception {
		
		for (Store store : Store.values()) {
			if (store.getId() == id)
				return store;
		}
		
		throw new Exception("Store with id - " + id + " - does not exist");
	}
	
	public static Store getByLanguage(Language lang) throws Exception {
		
		for (Store store : Store.values()) {
			if (store.getLanguage() == lang)
				return store;
		}
		
		throw new Exception("Store with language - " + lang.name() + " - does not exist");
	}
}
