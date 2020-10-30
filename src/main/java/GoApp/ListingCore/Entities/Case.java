package GoApp.ListingCore.Entities;

import GoApp.ListingCore.Entities.Collection.CaseCollection;

public class Case extends AbstractEntity {
	
	public static CaseCollection collection = new CaseCollection();

	String typeCode;
	String colorCode;
	Integer featureImageCount;
	Boolean hasStrawberry;
	String description;
	
	public Case(long caseId, String type, String color, String desc, int fpImgCount, boolean hasStraw) {
		
		super(caseId, ("H" + type + color).replace("HHCCR", "HC"), desc);
		
		typeCode = type;
		colorCode = color;
		featureImageCount = fpImgCount;
		description = desc;
		hasStrawberry = hasStraw;
	}
	
	public String getTypeCode() {
		return typeCode;
	}
	
	public String getColorCode() {
		return colorCode;
	}
	
	public Boolean hasStrawberry() {
		return hasStrawberry;
	}
	
	public String _getPhoneProductKind() {
		if (getCode().length() == 5)
			return "phone_" + getCode();
		return "phone_" + getCode();
	}
	
	public String _getTabletProductKind() {
		if (getCode().length() == 5)
			return "tablet_" + getCode();
		return "tablet" + getCode();
	}
	
	public int getfeatureImageCount() {
		return featureImageCount;
	}

	@Override
	public void dispose() {
		typeCode = colorCode = null;
	}
}
