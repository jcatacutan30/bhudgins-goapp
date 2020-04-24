package GoApp.ListingCore.Entities.Mage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;

import com.jcraft.jsch.JSchException;

import GoApp.ListingCore.Entities.AbstractEntity;
import GoApp.ListingCore.Entities.Mage.Collection.CaseTypeAttributeOptionCollection;
import JLog2.JLog;

public class CaseTypeAttributeOption extends AbstractEntity {
	
	public static final CaseTypeAttributeOptionCollection collection = new CaseTypeAttributeOptionCollection();
	
	private Long valueId;
	private Long storeId;
	private String value;
	private String name;
	
	private Collection<CaseTypeAttributeOption> children = new ArrayList<>();
	
	public CaseTypeAttributeOption(String value, String name) throws Exception {
		
		super(0L, "attribute.productType", value);
		this.value = value;
		this.name = name;
		refresh();
	}
	
	private void refresh() throws Exception {
		
		CaseTypeAttributeOption ctao = collection.getByCode(value);
		if (ctao == null)
			return;
		
		this.id = ctao.id;
		this.valueId = ctao.getValueId();
		this.storeId = ctao.getStoreId();
		this.value = ctao.getValue();
		this.children = ctao.getChildren();
		this.name = null;
	}
	
	public void save() throws SQLException, JSchException {
		
		if (getId() > 0L)
			return;

		collection.add(getValue(), getName());
		JLog.debug("Saved " + getValue() + " - " + getName());
	}
	
	public CaseTypeAttributeOption(Long optionId, Long valueId, Long storeId, String value) {
		
		super(optionId, "attribute.productType", value);
		
		this.valueId = valueId;
		this.storeId = storeId;
		this.value = value;
	}
	
	public Long getOptionId() {
		return getId();
	}
	
	public Long getValueId() {
		return valueId;
	}

	public Long getStoreId() {
		return storeId;
	}

	public String getValue() {
		return value;
	}
	
	public String getName() {
		return name;
	}
	
	public void addChild(CaseTypeAttributeOption dao) {
		children.add(dao);
	}
	
	public boolean haveChildren() {
		return children.size() > 0;
	}
	
	public Collection<CaseTypeAttributeOption> getChildren() {
		return children;
	}

	@Override
	public void dispose() {
		
		children.clear();
		valueId = null;
		storeId = null;
		value = null;
	}
	
}
