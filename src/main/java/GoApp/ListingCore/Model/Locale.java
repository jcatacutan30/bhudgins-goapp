package GoApp.ListingCore.Model;

public enum Locale {
	
	UK(Currency.GBP, Language.EN_UK),
	US(Currency.USD, Language.EN_US),
	DE(Currency.EUR, Language.DE),
	FR(Currency.EUR, Language.FR),
	IT(Currency.EUR, Language.IT),
	JP(Currency.JPY, Language.JA);
	
	Currency currency;
	Language language;
	Locale(Currency c, Language l) {
		currency = c;
		language = l;
	}
	
	public Currency getCurrency() {
		return currency;
	}

	public Language getLanguage() {
		return language;
	}
}
