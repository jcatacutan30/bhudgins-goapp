package GoApp.ListingCore.Generation;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.google.gson.Gson;

import GoApp.Nodes;
import GoApp.Setup;
import GoApp.ListingCore.Progress;
import GoApp.ListingCore.ProgressListener;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.ListingCore.Model.Listing;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.Generation.DeviceListView;
import GoApp.UserInterface.Generation.LineupListView;
import GoApp.Writer.ListingCSVHeader;
import JLog2.JLog;

public class Generation {
	
	private static Progress progress;
	private static ListingListener listingListener;
    private static ExecutorService executor;
    private static Future<Object> genFuture;
    private static ArrayList<Throwable> errors;
    
    private static HashMap<String, HashMap<Integer, String>> skuImages = new HashMap<>();

	public static void generate(ProgressListener pl, ListingListener ll) {
		
		listingListener = new ListingListener() {

			@Override
			public void listingGenerated(Listing listing) {
				
				// Get Images and pass to original ListingListener
				
				String sku = (String) listing.getProperty(ListingCSVHeader.Sku.label);
				
				@SuppressWarnings("unchecked")
				HashMap<Integer, String> parentImages = (HashMap<Integer, String>)
						listing.getProperty(ListingCSVHeader.CustomImagesHashMap.label);
				listing.setProperty(ListingCSVHeader.CustomImagesHashMap.label, "");
				
				if (!skuImages.containsKey(sku))
					skuImages.put(sku, new HashMap<>());
				
				for (Entry<Integer, String> entry : parentImages.entrySet())
					skuImages.get(sku).put(entry.getKey(), entry.getValue());
				
				
				Collection<Listing> children = new ArrayList<>();
				try { children = listing.getChildren(); }
				catch (Exception exc) {
					JLog.printStackTrace(exc);
					ErrorPopup.show(exc);
				}
				
				for (Listing childListing : children) {

					sku = (String) childListing.getProperty(ListingCSVHeader.Sku.label);
					
					@SuppressWarnings("unchecked")
					HashMap<Integer, String> childImages = (HashMap<Integer, String>)
							childListing.getProperty(ListingCSVHeader.CustomImagesHashMap.label);

					
					if (!skuImages.containsKey(sku))
						skuImages.put(sku, new HashMap<>());
					
					for (Entry<Integer, String> entry : childImages.entrySet())
						skuImages.get(sku).put(entry.getKey(), entry.getValue());
				}
			
				
				ll.listingGenerated(listing);
			}
			
		};
		
		progress = new Progress(pl);
		progress.addListener(new ProgressListener() {

			@Override
			public void progressed(int total, int progress) { }

			@Override
			public void done() {
				
				try { writeImageJson(); }
				catch (Exception exc) { JLog.printStackTrace(exc); }
				
				Generation.clean();
			}
			
		});
		
		stopAndReset();
		startGeneration();
	}
	
	public static void writeImageJson() throws IOException {
		
		Path outputPath = Paths.get(Setup.getPath().toString(), "output.imgs");
		FileWriter writer = new FileWriter(outputPath.toString());
		
		Gson gson = new Gson();
		gson.toJson(skuImages, writer);
		
		writer.close();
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
	
	public static synchronized ExecutorService getExecutor() {
		
		if (executor != null && !executor.isShutdown())
			return executor;
		
		executor = Executors.newWorkStealingPool();
		return executor;
	}
	
	public static void stopAndReset() {
		
		if (genFuture != null) {
			while (!genFuture.isDone())
				genFuture.cancel(true);
			genFuture = null;
		}
		
		if (executor != null) {
			while (!executor.isShutdown())
				executor.shutdownNow();
			executor = null;
		}

		executor = getExecutor();
		
		if (errors != null)
			errors.clear();
		errors = new ArrayList<>();
		
		if (progress != null)
			progress.reset();
	}
	
	private static void startGeneration() {
		
//		progress.incrementTotal();
		
		genFuture = executor.submit(new Callable<Object>() {
			
			public Object call() throws Exception {
				
				try { contained(); }
				catch(Exception exc) {
					(new Thread() {
						public void run() {
							progress.reset();
							progress.done();
						}
					}).start();
					throw exc;
				}
				return null;
			}
			
			protected void contained() throws Exception {
				
				JLog.debug("Fetching listings data");
				
				progress.incrementTotal();
				ListingDataFacilitator.setProgressObject(progress);
				ListingDataFacilitator.setErrorCollection(errors);
				ListingDataFacilitator.setListingListener(listingListener);
				ListingDataFacilitator.setCallback(new Runnable() {
					public void run() {
						try { progress.increment(); }
						catch (Exception exc) { errors.add(exc); }
						JLog.fine("Generation Completed!");
					}
				});
				
				LineupListView llv = (LineupListView) Nodes.getByClass(LineupListView.class);
				Collection<Lineup> lineups = llv.getSelectionModel().getSelectedItems();
				
				DeviceListView dlv = (DeviceListView) Nodes.getByClass(DeviceListView.class);
				Collection<DeviceCase> devices = dlv.getSelectionModel().getSelectedItems();
				
				for (Lineup lineup : lineups) {
					
					Listing listing = new Listing(lineup.getId());
					JLog.debug("Added to Generation Queue: " + lineup.toString());
					
					for (DeviceCase device : devices)
						listing.addDevice(device.getId());
						
					ListingDataFacilitator.addToQueue(listing);
				}
				
				JLog.debug("Listings data ok");
				progress.increment();
			}
		});
	}
	
}