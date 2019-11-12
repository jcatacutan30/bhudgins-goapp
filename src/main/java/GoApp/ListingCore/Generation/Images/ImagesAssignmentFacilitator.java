package GoApp.ListingCore.Generation.Images;

import java.util.concurrent.ExecutorService;

import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;
import QueueProcess.ICallback;
import QueueProcess.IProgressListener;

public class ImagesAssignmentFacilitator extends AbstractFacilitator<ImageAssignItem> {

	public ImagesAssignmentFacilitator(ExecutorService executor, ICallback callback,
			IProgressListener progressListener) {
		super(executor, callback, progressListener);
		setMaxThreads(1);
	}

	@Override
	protected AbstractWorker<ImageAssignItem> createQueueWorker() {
		return new ImageAssignWorker(this);
	}

	public void setTotalProgress(int size) {
		totalItems.set(size);
		progressed();
	}

}
