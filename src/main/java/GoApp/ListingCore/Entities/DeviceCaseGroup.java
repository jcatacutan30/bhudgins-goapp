package GoApp.ListingCore.Entities;

import GoApp.ListingCore.Entities.Collection.DeviceCaseGroupCollection;
import javafx.beans.property.SimpleStringProperty;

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
		name = new SimpleStringProperty(groupDescription);
		this.mainUnitId = mainUnitId;
		this.staticUnitId = staticUnitId;
		
		Case cse = Case.collection.getById(caseId);
		code = new SimpleStringProperty(cse.getCode() + "-" + code);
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
