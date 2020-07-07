package GoApp.ListingCore.Model;

import java.io.NotActiveException;
import java.sql.SQLException;
import java.util.HashMap;

import DataQuery.DataQuery;
import GoApp.Configuration;
import JLog2.JLog;

public class Price {
	
	private static HashMap<Currency, HashMap<Long, HashMap<Long, HashMap<Long, Double>>>> cache;

	private static Boolean loadAllCurrencies = true;
	public static void setLoadAllCurrencies(Boolean loadAll) {
//		loadAllCurrencies = loadAll;
	}
	
	public static Double get(Currency currency, Long caseId, Long deviceDisplayId, Long priceCategoryId) throws Exception {
		
		try {
			
			return cache.get(currency)
					.get(caseId)
					.get(deviceDisplayId)
					.get(priceCategoryId);
			
		} catch (NullPointerException exc) {

			cacheAll();
		}
		
		try {
			
			if (cache.get(currency)
					.get(caseId)
					.get(deviceDisplayId)
					.get(priceCategoryId) == null)
				throw new NullPointerException();
			
			return cache.get(currency)
					.get(caseId)
					.get(deviceDisplayId)
					.get(priceCategoryId);
			
		} catch (NullPointerException exc) {
			
			throw new Exception("Price not found - " + currency.name() + "(" + currency.getId() + ")"
					+ "caseId: " + caseId + ", deviceDisplayId: "
					+ deviceDisplayId + ", priceCategoryId: " + priceCategoryId);
		}
	}
	
	private static void cacheAll() throws SQLException, NotActiveException {
		
		JLog.debug("Loading prices");
		JLog.debug("Using " + Configuration.getString("database.local.host"));
		
		DataQuery dq = new DataQuery(Configuration.getString("database.local.host"),
				Configuration.getString("database.local.user"), Configuration.getString("database.local.password"));
		
		String sql = "SELECT `CurrencyID`, `ProductColorID`, `UnitDisplayCategoryID`, `PriceCategoryID`, `Price` FROM `cfxb2b_db`.`prices_v2`"
				+ " WHERE IsCoupleCase = 0 AND IsSpecialPrint = 0 AND IsEOL = 0"
				+ (loadAllCurrencies ? "" : " AND CurrencyID = 1")
				+ " GROUP BY PriceCategoryID, UnitDisplayCategoryID, ProductColorID, CurrencyID";
		
		dq.query(sql);
		cache = new HashMap<>();
		
		while (dq.next()) {
			
			Currency currency = Currency.byId(dq.getLong("CurrencyID"));
			Long caseType = dq.getLong("ProductColorID");
			Long deviceDisplay = dq.getLong("UnitDisplayCategoryID");
			Long priceCategory = dq.getLong("PriceCategoryID");
			Double price = dq.getDouble("Price");
			
			if (!cache.containsKey(currency))
				cache.put(currency, new HashMap<>());
			
			if (!cache.get(currency).containsKey(caseType))
				cache.get(currency).put(caseType, new HashMap<>());
			
			if (!cache.get(currency).get(caseType)
					.containsKey(deviceDisplay)) {
				cache.get(currency).get(caseType)
						.put(deviceDisplay, new HashMap<>());
			}
			
			cache.get(currency).get(caseType)
				.get(deviceDisplay).put(priceCategory, price);
		}
		
		dq.close();
	}
}
