package GoApp.ListingCore.Model;

import java.io.NotActiveException;
import java.rmi.NoSuchObjectException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * <h1>Title Cache</h1>
 * <p>An interface for enabling title caching</p>
 * <p>Used with {@code AbstractEntityCollection} for titles queried with entities</p>
 * <p>Use {@code addTitle()} to add to cache
 * and {@code getTitle()} to fetch from cache</p>
 * 
 * @author Bobby D. Hudgins
 * @since October 2, 2019
 * @version 1.0.0
 */
public interface TitleCache {
	
	HashMap<Long, HashMap<Language, Collection<String>>> getTitleCache();
	
	/**
	 * Adds a title to the cache
	 * @param entityId
	 * @param language
	 * @param title
	 * @throws NullPointerException
	 */
	default void addTitle(Long entityId, Language language,
			String title, Map<String, String> options) throws NullPointerException {

		if (options.containsKey("requireTitle")
				&& options.get("requireTitle") == "true" && title == null)
			throw new NullPointerException("Title cannot be null");
		
		if (!getTitleCache().containsKey(entityId))
			getTitleCache().put(entityId, new HashMap<>());
		
		if (!getTitleCache().get(entityId).containsKey(language))
			getTitleCache().get(entityId).put(language, new ArrayList<>());
		
		getTitleCache().get(entityId).get(language).add(title);
	}
	
	/**
	 * Adds a title to the cache
	 * @param entityId
	 * @param languageId
	 * @param title
	 * @throws NotActiveException
	 * @throws NullPointerException
	 */
	default void addTitle(Long entityId, Long languageId, String title,
			Map<String, String> options) throws NotActiveException, NullPointerException {
		addTitle(entityId, Language.byId(languageId), title, options);
	}
	
	/**
	 * Get the name of the entity
	 * @return Returns the name of entity
	 */
	default String getEntityName() {
		return "entity";
	}

	/**
	 * Fetches all applicable title from a cache specified entityId and locale
	 * @param entityId
	 * @param locale
	 * @return Returns a collection of strings {@code Collection<String>} 
	 * @throws NoSuchObjectException
	 */
	default Collection<String> getTitle(Long entityId, Locale locale) throws NoSuchObjectException {
		return getTitle(entityId, locale.getLanguage());
	}
	
	/**
	 * Fetches all applicable title from a cache specified by entityId
	 * @param entityId
	 * @return Returns a hashMap of Language (key) and Collection<String> of titles
	 * @throws NoSuchObjectException
	 */
	default HashMap<Language, Collection<String>> getTitles(Long entityId) throws NoSuchObjectException  {

		if (!getTitleCache().containsKey(entityId))
			throw new NoSuchObjectException("Title for " + getEntityName() + ": " + entityId + " was not found");
		
		return getTitleCache().get(entityId);
	}
	
	/**
	 * Fetches all applicable title from a cache specified by and entityId and language
	 * @param entityId
	 * @param lang
	 * @return Returns a collection of strings {@code Collection<String>} 
	 * @throws NoSuchObjectException
	 */
	default Collection<String> getTitle(Long entityId, Language lang) throws NoSuchObjectException {
		
		HashMap<Language, Collection<String>> entityTitles = getTitles(entityId);
		
		if (!entityTitles.containsKey(lang))
			throw new NoSuchObjectException("Title for " + getEntityName() + ": " + entityId + " was not found");
		
		return entityTitles.get(lang);
	}
	
	/**
	 * Clears the cache
	 */
	default void clearTitleCache() {
		getTitleCache().clear();
	}
}
