package GoApp.ListingCore.Entities;

import GoApp.ListingCore.Entities.Collection.CaseCollection;

public class Case extends AbstractEntity {
	
	public static CaseCollection collection = new CaseCollection();

	String typeCode;
	String colorCode;
	Integer featureImageCount;
	String description;
	
	public Case(long caseId, String type, String color, String desc, int fpImgCount) {
		
		super(caseId, ("H" + type + color).replace("HHCCR", "HC"), desc);
		
		typeCode = type;
		colorCode = color;
		featureImageCount = fpImgCount;
		description = desc;
	}
	
	public String getTypeCode() {
		return typeCode;
	}
	
	public String getColorCode() {
		return colorCode;
	}
	
	public String getPhoneProductKind() {
		return "phone_" + getCode();
	}
	
	public String getTabletProductKind() {
		return "tablet_" + getCode();
	}
	
	public int getfeatureImageCount() {
		return featureImageCount;
	}

	@Override
	public void dispose() {
		typeCode = colorCode = null;
	}
}
