package GoApp.ListingCore.Entities;

import GoApp.ListingCore.Entities.Collection.G3dCustomCollection;

public class G3dCustom extends AbstractEntity {
	
	public static G3dCustomCollection collection = new G3dCustomCollection();

	public G3dCustom(Long id, Long g3dId, String sku) {
		super(id, Long.toString(g3dId), sku);
	}

	@Override
	public void dispose() { }
}
