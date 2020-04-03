package GoApp.ListingCore.Entities;

import java.util.Collection;

public interface AbstractExtraAttribute {
	
	Long getEntityTypeId();
	Long getEntityId();
	
	default Collection<ExtraAttribute> getExtraAttributes() throws Exception {
		return ExtraAttribute.collection
			.get(getEntityTypeId(), getEntityId());
	}
}
