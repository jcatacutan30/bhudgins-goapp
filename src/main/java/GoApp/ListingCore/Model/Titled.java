package GoApp.ListingCore.Model;

import java.io.NotActiveException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import javax.naming.NameNotFoundException;

import DataQuery.DataQuery;
import GoApp.Configuration;

public interface Titled {
	
	class TitleTableConfig {
		
		public String languageIdField;
		public String titleField;
		public String sql;
		
		/**
		 * @param languageIdField
		 * @param titleField
		 * @param sql
		 */
		public TitleTableConfig (String languageIdField, String titleField, String sql) {
			this.languageIdField = languageIdField;
			this.titleField = titleField;
			this.sql = sql;
		}
	}

	
	TitleTableConfig getTitleTableConfig();
	HashMap<Language, Collection<String>> getTitles();
	
	
	default void loadTitles() throws NotActiveException, SQLException {
		
		TitleTableConfig conf = getTitleTableConfig();

		DataQuery dq = new DataQuery(Configuration.getString("database.local.host"),
				Configuration.getString("database.local.user"), Configuration.getString("database.local.password"));
			
		dq.query(conf.sql);
		
		while (dq.next()) {
			
			Language lang = Language.byId(
					dq.getLong(conf.languageIdField));
			
			if (!getTitles().containsKey(lang))
				getTitles().put(lang, new ArrayList<>());
			
			getTitles().get(lang).add(dq.getString(conf.titleField));
		}

		dq.close();
	}
	
	/**
	 * @param Language
	 * @return {@code Collection<String>}
	 * @throws NameNotFoundException
	 * @throws NotActiveException
	 * @throws SQLException
	 */
	default Collection<String> getTitles(Language lang) throws NameNotFoundException, NotActiveException, SQLException {
		
		if (getTitles() == null || getTitles().isEmpty())
			loadTitles();
		
		if (!getTitles().containsKey(lang) || getTitles().get(lang).size() == 0)
			throw new NameNotFoundException("Lineup title for " + lang.name() + " does not exist");
		
		return getTitles().get(lang);
	}
	
	/**
	 * 
	 * @param locale
	 * @return {@code Collection<String>}
	 * @throws SQLException 
	 * @throws NameNotFoundException 
	 * @throws NotActiveException 
	 */
	default Collection<String> getTitles(Locale locale) throws NotActiveException, NameNotFoundException, SQLException {
		return getTitles(locale.getLanguage());
	}
	
	default void clearTitles() {
		getTitles().clear();
	}
}
