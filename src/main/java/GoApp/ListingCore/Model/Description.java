package GoApp.ListingCore.Model;

import java.io.NotActiveException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import DataQuery.DataQuery;
import GoApp.Configuration;
import GoApp.ListingCore.MissingDescriptionException;
import JLog2.JLog;

public class Description {	
	
	Long id;
	String description;
	Collection<String> features;
	String supplied;
	String save;

	public Description(Long id, String description, 
			String features, String supplied, String save) {
		
		this.id = id;
		this.description = description;
		this.features = new ArrayList<>();
		this.supplied = supplied;
		this.save = save;
		
		for (String feature : features.split(";"))
			this.features.add(feature);
		
		cleanDescription();
	}
	
	private void cleanDescription() {
		
		description = description.replaceAll("%0d%0a", "");
	}
	
	public Long getId() {
		return id;
	}
	
	public String getDescription() {
		return description;
	}
	
	public Collection<String> getFeatures() {
		return features;
	}
	
	public String getSupplied() {
		return supplied;
	}
	
	public String getSave() {
		return save;
	}
	

	/**
	 * <h1>Description Cache</h1>
	 * {@code Description} cache.get(brandId)
	 * 		.get(caseId).get(language);
	 */
	private static HashMap<Long, HashMap<Long, HashMap<Language, Description>>>
			cache = new HashMap<>();

	/**
	 * Preload all descriptions in cache
	 * @throws SQLException
	 * @throws NotActiveException 
	 */
	private static void loadDescriptions(Long brandId, Long caseId) throws SQLException, NotActiveException {
		
		JLog.debug("Loading descriptions");

		String sql = "SELECT * FROM `cfxb2b_db`.`description_template_content`"
				+ " WHERE `BrandID` = " + brandId + " AND `ProductColorID` = " + caseId;

		DataQuery dq = new DataQuery(Configuration.getString("database.local.host"),
				Configuration.getString("database.local.user"),
				Configuration.getString("database.local.password"));
			
		dq.query(sql);
		
		while (dq.next()) {
			
			brandId = dq.getLong("BrandID");
			caseId = dq.getLong("ProductColorID");
			Language language = Language.byId(dq.getLong("LanguageID"));
			
			Description description = new Description(dq.getLong("BrandDescriptionID"),
					dq.getString("Description"), dq.getString("Features"),
					dq.getString("Supplied"), dq.getString("Save"));
			
			if (!cache.containsKey(brandId))
				cache.put(brandId, new HashMap<>());
			
			if (!cache.get(brandId).containsKey(caseId))
				cache.get(brandId).put(caseId, new HashMap<>());
			
			cache.get(brandId).get(caseId).put(language, description);
		}
		
		dq.close();
	}
	
	/**
	 * @param brandId
	 * @param caseId
	 * @param language
	 * @return
	 * @throws MissingDescriptionException
	 * @throws SQLException 
	 * @throws NotActiveException 
	 */
	public static synchronized Description get(Long brandId, Long caseId, Language language) throws MissingDescriptionException, SQLException, NotActiveException {
		
		if (!cache.containsKey(brandId) || !cache.get(brandId).containsKey(caseId)
				|| !cache.get(brandId).get(caseId).containsKey(language))
			loadDescriptions(brandId, caseId);

		if (!cache.containsKey(brandId) || !cache.get(brandId).containsKey(caseId)
				|| !cache.get(brandId).get(caseId).containsKey(language))
			throw new MissingDescriptionException(brandId, caseId, language);
		
		return cache.get(brandId).get(caseId).get(language);
	}
	
	/**
	 * 
	 * @param brandId
	 * @param caseId
	 * @param locale
	 * @return
	 * @throws SQLException 
	 * @throws MissingDescriptionException 
	 * @throws NotActiveException 
	 */
	public static Description get(Long brandId, Long caseId, Locale locale) throws NotActiveException, MissingDescriptionException, SQLException {
		return get(brandId, caseId, locale.language);
	}
}
