package GoApp.ListingCore.Generation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import GoApp.Configuration;
import GoApp.ListingCore.Progress;
import GoApp.ListingCore.Entities.Mage.LineupAttribute;
import GoApp.ListingCore.Model.Listing;
import JLog2.JLog;

public class ListingDataFacilitator implements Callable<Object> {
	
	private static Future<Object> processorFuture;
	private static Progress progress;
	private static ListingListener listingListener;
	private static Runnable callback;
	
	private static ConcurrentLinkedQueue<Listing> queue = new ConcurrentLinkedQueue<>();
	private static Collection<Future<Object>> generatorFutures = new ArrayList<>();
	private static Collection<Throwable> errors = new ArrayList<>();

	public static synchronized void addToQueue(Listing listing) {
		
		if (progress == null) {
			throw new NullPointerException("Please set progress before adding to queue."
					+ " Use ListingDataGenerator.setProgressObject(Progress p);");
		}
		
		queue.add(listing);
		progress.incrementTotal();
		
		startProcessor();
	}
	
	public static Boolean isDone() {
		return (queue.isEmpty() && generatorFutures.size() == 0);
	}
	
	public static void setProgressObject(Progress p) {
		progress = p;
	}
	
	private static synchronized void startProcessor() {
		
		if (processorFuture != null && !processorFuture.isDone())
			return;
		
		int maxGenerationThreads = Configuration.getInt("threads.generation.max");
		
		processorFuture = Generation.getExecutor().submit(new Callable<Object>() {
			public Object call() throws Exception {
				
				while (!isDone()) {
					
					checkGeneratorFutures();
					
					if (generatorFutures.size() == maxGenerationThreads) {
						TimeUnit.SECONDS.sleep(1);
						continue;
					}
					
					if (!queue.isEmpty()) {
						generatorFutures.add(Generation.getExecutor()
								.submit(new ListingDataFacilitator()));
					}
				}
				
				if (callback != null) {
					Generation.getExecutor().submit(new Runnable() {
						public void run() {
							try { TimeUnit.SECONDS.sleep(2); }
							catch (Exception exc) { JLog.printStackTrace(exc); }
							callback.run();
						}
					});
				}
				
				return null;
			}
		});
	}
	
 	private static void checkGeneratorFutures() {
		
		Collection<Future<Object>> forRemoval = new ArrayList<>();
		
		for (Future<Object> f : generatorFutures) {
			
			if (!f.isDone())
				continue;
			
			try { f.get(); }
			catch (Exception exc) {
				errors.add(exc);
			}
			
			forRemoval.add(f);
		}
		
		for (Future<Object> f : forRemoval)
			generatorFutures.remove(f);
	}
	
	public Object call() throws Exception {
		
		while (!queue.isEmpty()) {
			
			Listing item = null;
			try { item = queue.remove(); }
			catch (NoSuchElementException nse) { continue; }
			
			try { processListing(item); }
			catch (Exception exc) {
				JLog.printStackTrace(exc);
				errors.add(exc);
			}
			
			progress.increment();
		}
		
		return null;
	}
	
	private void processListing(Listing item) throws Exception {

		JLog.debug("Processing " + item);
		
		item.populateData();
		LineupAttribute.create(item.getLineup());
		
		listingListener.listingGenerated(item);
		item.clear();
	}

	public static void setCallback(Runnable runnable) {
		callback = runnable;
	}

	public static void setErrorCollection(ArrayList<Throwable> errs) {
		errors = errs;
	}

	public static void setListingListener(ListingListener ll) {
		listingListener = ll;
	}
}
