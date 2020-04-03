package GoApp.ListingCore.Entities;

import GoApp.ListingCore.Entities.Collection.ExtraEavCollection;

public class ExtraEav extends AbstractEntity {
	
	public static ExtraEavCollection collection = new ExtraEavCollection();
	
	Long entityTypeId;
	Long entityId;
	Long attributeValueId;

	public ExtraEav(long eavId, Long etId, Long eId, Long avId) {
		
		super(eavId, etId + "-" + eId + "-" + avId,
				etId + "-" + eId + "-" + avId);
		
		entityTypeId = etId;
		entityId = eId;
		attributeValueId = avId;
	}
	
	public Long getEntityTypeId() {
		return entityTypeId;
	}
	
	public Long getEntityId() {
		return entityId;
	}
	
	public Long getAttributeValueId() {
		return attributeValueId;
	}
	
	public ExtraEntityType getEntityType() throws Exception {
		return ExtraEntityType.collection.getById(getEntityTypeId());
	}
	
	public ExtraEntity getEntity() throws Exception {
		
		if (getEntityType().getCode().equals(ExtraEntityType.LINEUP))
			return Lineup.collection.getById(getEntityId());

		else if (getEntityType().getCode().equals(ExtraEntityType.DESIGN))
			return Design.collection.getById(getEntityId());
			
		else if (getEntityType().getCode().equals(ExtraEntityType.LICENSE))
			return Brand.collection.getById(getEntityId());
			
		else if (getEntityType().getCode().equals(ExtraEntityType.DEVICE_BRAND))
			return Device.collection.getById(getEntityId());
		
		else
			throw new Exception("Invalid ExtraEntityType: " + getEntityType().getCode());
	}
	
	public ExtraAttribute getAttributeValue() throws Exception {
		return ExtraAttribute.collection.getById(getAttributeValueId());
	}

	@Override
	public void dispose() {	}
	
}
