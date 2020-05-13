package GoApp.ListingCore.Entities.Collection;

import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import DataQuery.DataQuery;
import GoApp.Configuration;
import GoApp.ListingCore.Entities.AbstractEntity;

public abstract class AbstractEntityCollection<T extends AbstractEntity> {

	protected Boolean enableCache = true;
	protected HashMap<Long, T> cache = new HashMap<>();
	
	protected Collection<T> get(Collection<String> wheres) throws Exception {
		return get(wheres, new HashMap<>());
	}
	
	protected Collection<T> get(Collection<String> wheres,
			Map<String, String> options) throws Exception {
		String sql = getSql(wheres, options);
		return query(sql, options);
	}
	
	public T getById(Long id) throws Exception {
		return getById(id, new HashMap<>());
	}
	
	public abstract T getById(Long id, Map<String, String> options) throws Exception;
	
	public Collection<T> getAll() throws Exception {
		return getAll(new HashMap<>());
	}
	
	public abstract Collection<T> getAll(Map<String, String> options) throws Exception;
	
	protected String getSql(Collection<String> wheres) {
		return getSql(wheres, new HashMap<>());
	}

	protected abstract String getSql(Collection<String> wheres, Map<String, String> options);
	
	protected void processData(DataQuery dq) throws Exception {
		processData(dq, new HashMap<>());
	}
	
	protected abstract void processData(DataQuery dq, Map<String, String> options) throws Exception;
	
	protected T objectify(DataQuery dq) throws SQLException, Exception {
		return objectify(dq, new HashMap<>());
	}
	
	protected abstract T objectify(DataQuery dq, Map<String, String> options) throws SQLException, Exception;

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
	
	private Collection<T> query(String sql, Map<String, String> options) throws Exception {
		
		DataQuery dq = getConnection();
		
		HashMap<Long, T> items = new HashMap<>();
			
		dq.query(sql);
		
		while (dq.next()) {
			
			processData(dq, options);
			T item = objectify(dq, options);
			addToCache(item);
			items.put(item.getId(), item);
		}

		dq.close();
		
		return items.values();
	}
}
