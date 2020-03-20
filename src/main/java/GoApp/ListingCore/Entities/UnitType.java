package GoApp.ListingCore.Entities;

import GoApp.ListingCore.Entities.Collection.UnitTypeCollection;

public class UnitType extends AbstractEntity {
	
	public static final UnitTypeCollection collection =
			new UnitTypeCollection();

	public UnitType(long id, String name) {
		super(id, name, name);
	}

	@Override
	public void dispose() {
		
	}

}
