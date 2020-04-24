package GoApp.ListingCore.Generation;

import java.util.Collection;
import java.util.concurrent.ExecutorService;

import GoApp.ListingCore.Model.Listing;
import JLog2.JLog;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;
import QueueProcess.ICallback;

public class CatalogProductFacilitator extends AbstractFacilitator<Listing> {
	
	AbstractCallback<Listing> individualCallback;

	public CatalogProductFacilitator(ExecutorService executor, ICallback callback,
			AbstractCallback<Listing> individualCallback) {
		super(executor, callback, null);
		setMaxThreads(1);
		this.individualCallback = individualCallback;
	}

	@Override
	protected AbstractWorker<Listing> createQueueWorker() {
		return new CatalogProductWorker(this);
	}
	
	@Override
	protected void itemsDone(Collection<Listing> items) {
		super.itemsDone(items);
		individualCallback.call(items);
	}
	
	@Override
	protected void itemsError(Collection<Listing> items, Throwable err) {
		super.itemsError(items, err);
		JLog.error(err);
		JLog.printStackTrace(err);
		individualCallback.call(items);
	}

	@Override
	protected String getFacilitatorName() {
		return "Catalog Product";
	}
}
