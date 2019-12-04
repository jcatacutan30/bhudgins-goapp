package GoApp.ListingCore.Generation;

import java.util.Collection;

import GoApp.ListingCore.Entities.Mage.LineupAttribute;
import GoApp.ListingCore.Model.Listing;
import JLog2.JLog;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;

public class ListingVariationWorker extends AbstractWorker<Listing> {

	public ListingVariationWorker(AbstractFacilitator<Listing> facilitator) {
		super(facilitator);
	}

	@Override
	protected void process(Listing item) throws Exception {
		
		JLog.fine("Fetching " + item.getLineup().getCode() + " designs");
		item.populateChildren();
		
		if (item.getChildren().size() == 0)
			return;
		
		JLog.fine("Creating " + item.getLineup().getCode() + " attribute");
		LineupAttribute.create(item.getLineup(), item.getChildren());
	}

	@Override
	protected void processBatch(Collection<Listing> item) throws Exception { }

}
