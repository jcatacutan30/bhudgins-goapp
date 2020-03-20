package GoApp.ListingCore.Entities;

import GoApp.ListingCore.Entities.Collection.DeviceCaseGroupCollection;

public class DeviceCaseGroup extends AbstractEntity {

	public static DeviceCaseGroupCollection collection = new DeviceCaseGroupCollection();
	
	private Long caseId;
	private Long productId;
	private Long mainUnitId;
	private Long staticUnitId;
	
	public DeviceCaseGroup(Long groupId, Long caseId, Long productId, String groupCode,
			String groupDescription, Long mainUnitId, Long staticUnitId) throws Exception {
		
		super(groupId, groupCode, null);

		this.caseId = caseId;
		this.productId = productId;
		name = groupDescription;
		this.mainUnitId = mainUnitId;
		this.staticUnitId = staticUnitId;
		
		Case cse = Case.collection.getById(caseId);
		code = cse.getCode() + "-" + code;
	}
	
	@Override
	public String getCode() {
		return code;
	}
	
	public Long getCaseId() {
		return caseId;
	}
	
	public Long getProductId() {
		return productId;
	}
	
	public Long getMainUnitId() {
		return mainUnitId;
	}
	
	public Long getStaticUnitId() {
		return staticUnitId;
	}

	@Override
	public void dispose() {
	}
}
