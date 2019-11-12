package GoApp.ListingCore.Entities.Mage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import Insistor.InsistAction;
import Insistor.Insistor;

public class MediaGalleryCollection {
	
	// Unsure of 48 and 96
	public static final Long[] attributeIds = new Long[] { 48L, 87L, 88L, 89L, 90L, 96L, 134L };
	
	public static final Long[] mediaGalleryAttributeIds = new Long[] { 90L, 134L, 48L, 96L };
	public static final Long[] varcharAttributeIds = new Long[] { 87L, 88L, 89L };
	
	// Map<Url, Map<AttributeId, ValueId>>
	private static Map<String, Map<Long, Long>> cache = new HashMap<>();

	
	public Collection<MediaGallery> get(String url, Long attributeId) throws Exception {

		return new Insistor<Collection<MediaGallery>>(
			new InsistAction<Collection<MediaGallery>>(url, attributeId) {
				protected Collection<MediaGallery> action(Object ...args) throws Exception {
					return _get((String) args[0], (Long) args[1]);
				}
			},
			2, 3, "Fetch MediaGallery by URL - " + url
		).run();
	}

	
	private Collection<MediaGallery> _get(String url, Long attributeId) throws SQLException, JSchException {
		
		Collection<MediaGallery> items = new ArrayList<>();

		if (cache.containsKey(url)) {
			if (cache.get(url).containsKey(attributeId)) {
				items.add(new MediaGallery(cache.get(url)
						.get(attributeId), attributeId, url));
				return items;
			}
		}

		url = MediaGallery.validateUrl(url);
		
		String sql = "SELECT * FROM " + MageDb.table("catalog_product_entity_media_gallery")
				+ " WHERE `value` = '" + url + "'"
					+ " AND `media_type` = 'image'"
					+ " AND `attribute_id` = " + attributeId;
		
		DataQuery dq = MageDb.getDQ();
		
		dq.query(sql);
		
		while (dq.next()) {
			
			MediaGallery mg = new MediaGallery(
					dq.getLong("value_id"),
					dq.getLong("attribute_id"),
					dq.getString("value"));
			
			items.add(mg);
			addToCache(mg.getUrl(), mg.getAttributeId(), mg.getId());
		}
		
		dq.close();
		
		return items;
	}
	
	public static void addToCache(String url, Long attributeId, Long valueId) {
		
		if (!cache.containsKey(url))
			cache.put(url, new HashMap<>());
		
		cache.get(url).put(attributeId, valueId);
	}
}
