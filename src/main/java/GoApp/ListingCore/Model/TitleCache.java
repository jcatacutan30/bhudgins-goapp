package GoApp.ListingCore.Model;

import java.io.NotActiveException;
import java.rmi.NoSuchObjectException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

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
	default void addTitle(Long entityId, Language language, String title) throws NullPointerException {
		
		if (!getTitleCache().containsKey(entityId))
			getTitleCache().put(entityId, new HashMap<>());
		
		if (!getTitleCache().get(entityId).containsKey(language))
			getTitleCache().get(entityId).put(language, new ArrayList<>());
		
		if (title == null)
			throw new NullPointerException("Title cannot be null");
		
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
	default void addTitle(Long entityId, Long languageId, String title) throws NotActiveException, NullPointerException {
		addTitle(entityId, Language.byId(languageId), title);
	}

	/**
	 * Fetches all applicable title from a cache specified by and entityId and locale
	 * @param entityId
	 * @param locale
	 * @return Returns a collection of strings {@code Collection<String>} 
	 * @throws NoSuchObjectException
	 */
	default Collection<String> getTitle(Long entityId, Locale locale) throws NoSuchObjectException {
		return getTitle(entityId, locale.getLanguage());
	}
	
	/**
	 * Fetches all applicable title from a cache specified by and entityId and language
	 * @param entityId
	 * @param lang
	 * @return Returns a collection of strings {@code Collection<String>} 
	 * @throws NoSuchObjectException
	 */
	default Collection<String> getTitle(Long entityId, Language lang) throws NoSuchObjectException {
		
		if (!getTitleCache().containsKey(entityId)
				|| !getTitleCache().get(entityId).containsKey(lang))
			throw new NoSuchObjectException("Title for " + entityId + " was not found");
		
		return getTitleCache().get(entityId).get(lang);
	}
	
	/**
	 * Clears the cache
	 */
	default void clearTitleCache() {
		getTitleCache().clear();
	}
}
