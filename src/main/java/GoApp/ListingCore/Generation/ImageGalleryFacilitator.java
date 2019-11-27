package GoApp.ListingCore.Generation;

import java.util.Collection;
import java.util.concurrent.ExecutorService;

import GoApp.ListingCore.Model.Listing;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;
import QueueProcess.ICallback;

public class ImageGalleryFacilitator extends AbstractFacilitator<Listing> {
	
	private AbstractCallback<Listing> individualCallback;

	public ImageGalleryFacilitator(ExecutorService executor, ICallback callback,
			AbstractCallback<Listing> individualCallback) {
		
		super(executor, callback, null);
		this.individualCallback = individualCallback;
		setMaxThreads(1);
	}

	@Override
	protected AbstractWorker<Listing> createQueueWorker() {
		return new ImageGalleryWorker(this);
	}
	
	@Override
	protected void itemsDone(Collection<Listing> items) {
		super.itemsDone(items);
		individualCallback.call(items);
	}
	
	@Override
	protected void itemsError(Collection<Listing> items) {
		super.itemsError(items);
		individualCallback.call(items);
	}

}
