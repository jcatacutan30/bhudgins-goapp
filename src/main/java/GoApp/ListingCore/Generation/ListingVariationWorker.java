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
		try { _process(item); }
		catch(Exception exc) {
			item.addError(exc);
			throw exc;
		}
	}
	
	private void _process(Listing item) throws Exception {
		
		JLog.fine("Fetching " + item.getLineup().getCode() + " designs");
		item.populateChildren();
		item.listingProgress.incrementProgress();
		
		if (item.getChildren().size() == 0)
			throw new Exception("No variation available for " + item.getLineup());
		
		JLog.fine("Creating " + item.getLineup().getCode() + " attribute");
		LineupAttribute.create(item.getLineup(), item.getChildren());
		item.listingProgress.incrementProgress();
	}

	@Override
	protected void processBatch(Collection<Listing> item) throws Exception { }

}
