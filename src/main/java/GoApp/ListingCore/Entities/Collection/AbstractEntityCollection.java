package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;

import DataQuery.DataQuery;
import GoApp.Configuration;
import GoApp.ListingCore.Entities.AbstractEntity;

public abstract class AbstractEntityCollection<T extends AbstractEntity> {

	protected Boolean enableCache = true;
	protected HashMap<Long, T> cache = new HashMap<>();
	
	protected Collection<T> get (Collection<String> wheres) throws Exception {
		return query(getSql(wheres));
	}
	
	public abstract T getById(Long id) throws Exception;
	
	public abstract Collection<T> getAll() throws Exception;

	protected abstract String getSql(Collection<String> wheres);
	
	protected abstract void processData(DataQuery dq) throws Exception;
	
	protected abstract T objectify(DataQuery dq) throws SQLException, Exception;

	protected void setCacheEnabled(Boolean e) {
	
		enableCache = e;
		if (!e) cache.clear();
	}
	
	private void addToCache(T item) {
		if (!enableCache)
			return;
		cache.put(item.getId(), item);
	}
	
	public void clearCache() {
		cache.clear();
	}
	
	protected DataQuery getConnection() throws Exception {
		
		DataQuery dq = new DataQuery(Configuration.getString("database.local.host"),
				Configuration.getString("database.local.user"),
				Configuration.getString("database.local.password"));
		dq.setTimeout(30);
		return dq;
	}
	
	private Collection<T> query(String sql) throws Exception {
		
		DataQuery dq = getConnection();
		
		HashMap<Long, T> items = new HashMap<>();
			
		dq.query(sql);
		
		while (dq.next()) {
			
			processData(dq);
			T item = objectify(dq);
			addToCache(item);
			items.put(item.getId(), item);
		}

		dq.close();
		
		return items.values();
	}
}
