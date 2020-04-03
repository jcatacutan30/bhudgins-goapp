package GoApp.ListingCore.Entities;

import javafx.beans.property.LongProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public abstract class AbstractEntity implements Entity {
	
	protected LongProperty id;
	protected StringProperty code;
	protected StringProperty name;
	
	public AbstractEntity(long id, String code, String name) {
		
		this.id = new SimpleLongProperty(id);
		
		if (code != null)
			this.code = new SimpleStringProperty(code);
		
		if (name != null)
			this.name = new SimpleStringProperty(name);
	}
	
	public Long getId() {
		return id.get();
	}
	
	public String getCode() {
		return code.get();
	}
	
	public  String getName() {
		return name.get();
	}

	public StringProperty codeProperty() {
		return code;
	}
	
	public  StringProperty nameProperty() {
		return name;
	}
	
	@Override
	public String toString() {
		if (getCode().length() == 0)
			return getName();
		return getCode() + " - " + getName();
	}
	
	public abstract void dispose();
}
