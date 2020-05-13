package GoApp.ListingCore.Entities.Mage.Collection;

import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Collection.AbstractEntityCollection;
import GoApp.ListingCore.Entities.Mage.CaseTypeAttributeOption;
import GoApp.ListingCore.Entities.Mage.CatalogProductAttribute;
import GoApp.ListingCore.Model.Store;

public class CaseTypeAttributeOptionCollection extends AbstractEntityCollection<CaseTypeAttributeOption> {

	public static final String SQL_GET_ATTRIBUTE_ID = "(SELECT `attribute_id` FROM "
			+ MageDb.table("eav_attribute") + " WHERE `attribute_code` = '"
			+ CatalogProductAttribute.PRODUCT_KIND_CODE + "')";
	
	@Override
	public CaseTypeAttributeOption getById(Long id, Map<String, String> options) throws Exception {
		
		for (CaseTypeAttributeOption ctao : getAll()) {
			if (ctao.getOptionId() == id)
				return ctao;
		}
		
		throw new Exception("Case Type Attribute Option with ID - " + id + " - was not found");
	}


	public CaseTypeAttributeOption getByCode(String value) throws Exception {
		
		for (CaseTypeAttributeOption ctao : getAll()) {
			if (ctao.getCode().equalsIgnoreCase(value))
				return ctao;
		}
		
		return null;
	}

	@Override
	public Collection<CaseTypeAttributeOption> getAll(Map<String, String> options) throws Exception {

		String sql = "SELECT * FROM " + MageDb.table("eav_attribute_option")
				+ " LEFT JOIN " + MageDb.table("eav_attribute_option_value") + " USING (`option_id`)"
				+ " WHERE `attribute_id` = " + SQL_GET_ATTRIBUTE_ID + " ORDER BY `store_id`";

		Map<Long, CaseTypeAttributeOption> items = new HashMap<>();

		DataQuery dq = MageDb.getDQ();
		dq.query(sql);
		
		while (dq.next()) {

			CaseTypeAttributeOption ctao = objectify(dq);
			
			if (ctao.getStoreId() == 0L)
				items.put(ctao.getOptionId(), ctao);
			
			else
				items.get(ctao.getOptionId()).addChild(ctao);
			
		}
		
		dq.close();
		
		return items.values();
	}
	

	@Override
	protected String getSql(Collection<String> wheres,
			Map<String, String> options) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected void processData(DataQuery dq,
			Map<String, String> options) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected CaseTypeAttributeOption objectify(DataQuery dq,
			Map<String, String> options) throws SQLException, Exception {

		Long optionId = dq.getLong("option_id");
		Long storeId = dq.getLong("store_id");
		
		return new CaseTypeAttributeOption(
				optionId, dq.getLong("value_id"),
				storeId, dq.getString("value"));
	}

	public void add(String value, String name) throws SQLException, JSchException {
		
		String sql = "INSERT INTO " + MageDb.table("eav_attribute_option")
				+ "(`attribute_id`, `sort_order`) VALUES "
			+ "(" + SQL_GET_ATTRIBUTE_ID + ", 0)";

		DataQuery dq = MageDb.getDQ();
		Collection<Long> generatedKeys = dq.dataQuery(sql, true);
		dq.close();
		
		Long optionId = generatedKeys.iterator().next();
		
		sql = "INSERT INTO " + MageDb.table("eav_attribute_option_value")
				+ "(`option_id`, `store_id`, `value`) VALUES "
			+ "(" + optionId + ", " + 0 + ", '" + value + "')";

		for (Store store : Store.values())
			sql = sql + ", (" + optionId + ", " + store.getId() + ", '" + name + "')";
		
		dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}

}
