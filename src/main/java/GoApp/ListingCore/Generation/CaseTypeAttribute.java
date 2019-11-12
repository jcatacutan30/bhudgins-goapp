package GoApp.ListingCore.Generation;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.MageDb;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.Mage.CaseTypeAttributeOption;
import GoApp.ListingCore.Entities.Mage.Collection.DeviceAttributeOptionCollection;
import JLog2.JLog;

public class CaseTypeAttribute {

	public static void update() throws Exception {
		
		Collection<DeviceCase> tmp = DeviceCase.collection.getAll();
		Collection<Case> localCaseTypes = new ArrayList<>();
		for (DeviceCase dc : tmp) {
			if (!localCaseTypes.contains(dc.getCase()))
				localCaseTypes.add(dc.getCase());
		}
		
		Collection<CaseTypeAttributeOption> mageCaseTypes
			= CaseTypeAttributeOption.collection.getAll();
		
		Collection<Case> forUpdate = new ArrayList<>();
		
		for(Case localCaseType : localCaseTypes) {
			
			boolean found = false;
			for (CaseTypeAttributeOption ctao : mageCaseTypes) {
				if (localCaseType.getCode().equalsIgnoreCase(ctao.getValue())) {
					found = true;
					break;
				}
			}
			
			if (!found)
				forUpdate.add(localCaseType);
		}
		
		JLog.info(forUpdate.size() + " case types to add");
		for (Case caseType : forUpdate)
			add(caseType);
	}
	
	private static void add(Case caseType) throws Exception {
		
		JLog.debug("Adding " + caseType.toString());
		new CaseTypeAttributeOption(caseType.getCode(), caseType.getName()).save();
	}

	public static void sort() throws SQLException, JSchException {

		String sql = "SELECT * FROM " + MageDb.table("eav_attribute_option")
				+ " LEFT JOIN " + MageDb.table("eav_attribute_option_value") + " USING (`option_id`)"
				+ " WHERE `attribute_id` = " + DeviceAttributeOptionCollection.SQL_GET_ATTRIBUTE_ID
				+ " AND `store_id` = 1 ORDER BY `value`";
		
		Collection<String> queries = new ArrayList<>();
		int ctr = 0;
		
		DataQuery dq = MageDb.getDQ();
		dq.query(sql);
		
		while (dq.next()) {
			
			queries.add("UPDATE " + MageDb.table("eav_attribute_option")
				+ " SET `sort_order` = " + ctr++ + " WHERE `option_id` = "
				+ dq.getLong("option_id"));
		}
		
		dq.close();
		
		dq = MageDb.getDQ();
		dq.dataQuery(queries);
		dq.close();
	}
}
