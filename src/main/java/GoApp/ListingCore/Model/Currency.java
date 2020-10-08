package GoApp.ListingCore.Model;

import java.io.NotActiveException;

public enum Currency {
	
	GBP(1L), EUR(2L), AUD(3L), USD(4L),
	JPY(5L), CAD(6L), CHF(7L), PLN(8L),
	HKD(9L), MYR(10L), SGD(11L), PHP(12L),
	MXP(13L), SEK(14L);
	
	Long currencyId;
	Currency(Long id) {
		currencyId = id;
	}
	
	public Long getId() {
		return currencyId;
	}
	
	public static Currency byId(Long id) throws NotActiveException {
		
		for (Currency c : Currency.values()) {
			if (c.getId() == id)
				return c;
		}
		
		throw new NotActiveException("Currency with ID is not implemented");
	}
}
