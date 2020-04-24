package GoApp.ListingCore.Generation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import GoApp.Nodes;
import GoApp.ListingCore.Progress;
import GoApp.ListingCore.ProgressListener;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.ListingCore.Model.Listing;
import GoApp.UserInterface.GoApp;
import GoApp.UserInterface.Identity;
import GoApp.UserInterface.Generation.DeviceListView;
import GoApp.UserInterface.Generation.LineupListView;
import JLog2.JLog;
import QueueProcess.ICallback;

public class Generation {
	
	private static Progress _progress;
    private static ExecutorService executor;
    private static Future<Object> genFuture;
    private static ArrayList<Throwable> errors;
    
    private static ListingVariationFacilitator livafac;
    private static CatalogProductFacilitator caprofac;
    private static ListingDataFacilitator lidafac;
    private static ImageGalleryFacilitator imgafac;
    
    /*
    public static void monitor() {
    	
    	executor.submit(new Callable<Object>() {

			public Object call() throws Exception {
    		
				while (true) {
					
			    	JLog.debug("Listing Variation Facilitator");
			    	livafac.logDetails();
			
			    	JLog.debug("Catalog Product Facilitator");
			    	caprofac.logDetails();
			
			    	JLog.debug("Listing Data Facilitator");
			    	lidafac.logDetails();
			
			    	JLog.debug("Image Gallery Facilitator");
			    	imgafac.logDetails();
			    	
			    	TimeUnit.SECONDS.sleep(5);
				}
			}
    	});
    }*/
    

	public static void generate(ProgressListener pl) {
		
		_progress = new Progress(pl);
		_progress.addListener(new ProgressListener() {

			@Override
			public void progressed(int total, int progress) { }

			@Override
			public void done() {
				Generation.clean();
			}
			
		});
		
		stopAndReset();
		startGeneration();
	}
	public static void clean() {
		
		Brand.collection.clearCache();
		Brand.collection.clearTitleCache();
		Lineup.collection.clearCache();
		Design.collection.clearCache();
		DeviceCase.collection.clearCache();
		Device.collection.clearCache();
		Case.collection.clearCache();
		Case.collection.clearTitleCache();
	}
	
	public static ArrayList<Throwable> getErrors() {
		
		if (genFuture != null && genFuture.isDone()) {
			try { genFuture.get(); }
			catch (Exception exc) { errors.add(exc); }
		}
		
		return errors;
	}
	
	public static void stopAndReset() {
		
		if (genFuture != null) {
			while (!genFuture.isDone())
				genFuture.cancel(true);
			genFuture = null;
		}
		
//		if (executor != null) {
//			while (!executor.isShutdown())
//				executor.shutdownNow();
//			executor = null;
//		}

		executor = GoApp.getExecutor();
		
		if (errors != null)
			errors.clear();
		errors = new ArrayList<>();
		
		if (_progress != null)
			_progress.reset();
	}
	
	private static void startGeneration() {
		
		genFuture = executor.submit(new Callable<Object>() {
			
			public Object call() throws Exception {
				
				try { contained(); }
				catch(Exception exc) {
					(new Thread() {
						public void run() {
							_progress.reset();
							_progress.done();
						}
					}).start();
					throw exc;
				}
				return null;
			}
			
			protected void contained() throws Exception {

				createListingVariationFacilitator();
				createCatalogProductFacilitator();
				createListingDataFacilitator();
				createImageGalleryFacilitator();
				
				process();
//				monitor();
			}
		});
	}
	
	private static void itemDone(Listing item) {
		
		item.listingProgress.incrementProgress();
		JLog.info(item.getLineup() + " - Generation completed");
		item.dispose();
	}
	
	private static void createImageGalleryFacilitator() {
		
		if (imgafac != null)
			return;
		
		ICallback callback = new ICallback() {
			@Override
			public void done(Collection<Throwable> errs) { }
		};
		
		AbstractCallback<Listing> individualCallback = new AbstractCallback<>() {
			@Override
			public void call(Collection<Listing> items) {
				for (Listing item : items) {

					if (item.errors.size() == 0) {

						itemDone(item);						
					}
					else {
						
						errors.addAll(item.errors);
						
						JLog.error(item.getLineup()
								+ "Image Gallery Error");

						int rem = item.listingProgress.getRemaining();
						item.listingProgress.incrementProgress(rem);
					}
				}
			}
		};
		
		imgafac = new ImageGalleryFacilitator(
				GoApp.getExecutor(), callback, individualCallback);
	}
	
	private static void createListingDataFacilitator() {
		
		if (lidafac != null)
			return;
		
		ICallback callback = new ICallback() {
			@Override
			public void done(Collection<Throwable> errs) { }
		};
		
		AbstractCallback<Listing> individualCallback = new AbstractCallback<>() {
			@Override
			public void call(Collection<Listing> items) {
				for (Listing item : items) {

					if (item.errors.size() == 0) {

						imgafac.addToQueue(item);
						JLog.info(item.getLineup() + " Queued to catalog image setting");
						
					}
					else {
						
						errors.addAll(item.errors);
						
						JLog.error(item.getLineup()
								+ " - Listing Data Error");

						int rem = item.listingProgress.getRemaining();
						item.listingProgress.incrementProgress(rem);
					}
				}
			}
		};
		
		lidafac = new ListingDataFacilitator(
				GoApp.getExecutor(), callback, individualCallback);
	}
	
	private static void createListingVariationFacilitator() {
		
		if (livafac != null)
			return;
		
		ICallback callback = new ICallback() {
			@Override
			public void done(Collection<Throwable> errs) { }
		};
		
		AbstractCallback<Listing> individualCallback = new AbstractCallback<>() {
			@Override
			public void call(Collection<Listing> items) {
				
				for (Listing item : items) {
					
					if (item.errors.size() == 0) {
						
						caprofac.addToQueue(item);
						JLog.info(item.getLineup() + " Queued  to catalog product creation");
						
					}
					else {
						
						errors.addAll(item.errors);
						
						JLog.error(item.getLineup()
								+ " - Variant Creation Error");

						int rem = item.listingProgress.getRemaining();
						item.listingProgress.incrementProgress(rem);
						
					}
					
				}
			}
		};
		
		livafac = new ListingVariationFacilitator(
				GoApp.getExecutor(), callback,
				individualCallback);
	}
	
	private static void createCatalogProductFacilitator() {
		
		if (caprofac != null)
			return;
		
		ICallback callback = new ICallback() {
			@Override
			public void done(Collection<Throwable> errs) { }
		};
		
		AbstractCallback<Listing> individualCallback = new AbstractCallback<>() {
			@Override
			public void call(Collection<Listing> items) {
				
				for (Listing item : items) {
					
					if (item.errors.size() == 0) {

						lidafac.addToQueue(item);
						JLog.info(item.getLineup() + " - Queued to data setting");
						
					}
					else {
						
						errors.addAll(item.errors);
						
						JLog.error(item.getLineup()
								+ " - Catalog Product Error");

						int rem = item.listingProgress.getRemaining();
						item.listingProgress.incrementProgress(rem);
					}
				}
			}
		};
		
		caprofac = new CatalogProductFacilitator(
				GoApp.getExecutor(), callback, individualCallback);
	}
	
	private static void process() throws Exception {
		
		LineupListView llv = (LineupListView) Nodes.getById(Identity.GENERATION_LINEUP_LIST_VIEW);
		Collection<Lineup> lineups = llv.getSelectionModel().getSelectedItems();
		
		DeviceListView dlv = (DeviceListView) Nodes.getById(Identity.GENERATION_DEVICE_LIST_VIEW);
		Collection<DeviceCase> devices = dlv.getSelectionModel().getSelectedItems();
		
		for (Lineup lineup : lineups) {
			
			Listing listing = new Listing(lineup.getId(), _progress);
			
			for (DeviceCase device : devices)
				listing.addDevice(device.getId());
				
			livafac.addToQueue(listing);
			JLog.info(lineup.toString() + " - Added to generation queue");
		}
	}
	
}