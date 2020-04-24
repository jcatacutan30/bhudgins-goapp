package GoApp.ListingCore.Entities;

import java.sql.SQLException;
import java.util.Collection;

import DataQuery.DataQuery;
import GoApp.Configuration;

public abstract class ExtraEntity extends AbstractEntity {
	
	abstract Long getEntityTypeId();
	abstract Long getEntityId();
	
	public Collection<ExtraAttribute> getExtraAttributes() throws Exception {
		return ExtraAttribute.collection
			.get(getEntityTypeId(), getEntityId());
	}
	
	public ExtraEntity(Long id, String code, String name) {
		super(id, code, name);
	}
	
	public void assignAttributes(Collection<ExtraAttribute> attrs) throws SQLException {
		
		StringBuilder query = new StringBuilder("INSERT INTO `cfxb2b_db`.`magento_entity_attribute_value`")
				.append(" (`EntityTypeID`, `EntityID`, `AttributeValueID`) VALUES");
		
		for (ExtraAttribute ea : attrs) {
			query.append(" (").append(getEntityTypeId()).append(", ")
				.append(getEntityId()).append(", ")
				.append(ea.getId()).append("),");
		}

		DataQuery dq = new DataQuery(Configuration.getString("database.local.host"),
				Configuration.getString("database.local.user"),
				Configuration.getString("database.local.password"));
		
		dq.dataQuery(query.substring(0, query.length() - 1));
		dq.close();
	}
}
