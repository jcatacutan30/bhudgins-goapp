package GoApp.ListingCore.Entities;

import org.apache.commons.text.WordUtils;

import GoApp.ListingCore.Entities.Collection.ExtraAttributeCollection;

public class ExtraAttribute extends AbstractEntity {
	
	private Long attributeId;
	private String attributeCode;
	private String valueCode;
	
	public static ExtraAttributeCollection collection = new ExtraAttributeCollection();
	
	public ExtraAttribute(Long ai, Long vi, String ac, String vc) {
		super(vi, ac + "-" + vc, ac + "-" + vc);
		
		attributeId = ai;
		attributeCode = ac;
		valueCode = vc;
	}
	
	public Long getAttributeId() { return attributeId; }
	public String getAttributeCode() { return attributeCode; }
	
	public Long getValueId() { return getId(); }
	public String getValueCode() { return valueCode; }
	
	@Override
	public String toString() {
		return WordUtils.capitalizeFully(getCode()
				.replace("-", " > ").replace("_", " "));
	}

	@Override
	public void dispose() {
		/* Nothing */
	}
}
