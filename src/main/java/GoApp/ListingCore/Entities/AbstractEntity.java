package GoApp.ListingCore.Entities;

public abstract class AbstractEntity implements Entity {
	
	protected Long id;
	protected String code;
	protected String name;
	
	public AbstractEntity(long id, String code, String name) {
		this.id = id;
		this.code = code;
		this.name = name;
	}
	
	public Long getId() {
		return id;
	}
	
	public String getCode() {
		return code;
	}
	
	public  String getName() {
		return name;
	}
	
	@Override
	public String toString() {
		return getCode() + " - " + getName();
	}
	
	public abstract void dispose();
}
