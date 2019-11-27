package GoApp.UserInterface.Generation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;

import GoApp.Nodes;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.GoApp;
import JLog2.JLog;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;

public class DeviceListView extends ListView<DeviceCase> {
	
	Thread searchThread;
	Object searchThreadLock = new Object();

	public DeviceListView() {

		getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
		GoApp.onUiLoad.add(getListViewLoader());
		Nodes.setId(this);
	}
	
	public synchronized void search(String query) {
		
		(new Thread() {
			public void run() {

				synchronized(searchThreadLock) {
					if (searchThread != null) {
						while (searchThread.isAlive())
							searchThread.interrupt();
						searchThread = null;
					}
				}
				
				searchThread = new Thread() {
					Collection<DeviceCase> devices = new ArrayList<>();
					public void run() {
						
						try { TimeUnit.MILLISECONDS.sleep(300); }
						catch (InterruptedException exc) { return; }
						
						try { devices = DeviceCase.collection.search(query); }
						catch (Exception exc) {
							ErrorPopup.show(exc);
							return;
						}
						
						Platform.runLater(new Runnable() {
							public void run() {
								updateItems(devices);
							}
						});
					}
				};
				
				searchThread.setName("DeviceListView.search() Thread");
				searchThread.start();
			}
		}).start();
		
	}
	
	private void updateItems(Collection<DeviceCase> devices) {
		
		if (!Platform.isFxApplicationThread()) {
			Platform.runLater(new Runnable() {
				public void run() { updateItems(devices); }
			});
			return;
		}

	    ObservableList<DeviceCase> oList = FXCollections.observableArrayList();
	    for (DeviceCase device : devices)
	    	oList.add(device);

	    SortedList<DeviceCase> sortedList = new SortedList<>(oList);
	    Comparator<DeviceCase> comp = new Comparator<DeviceCase>() {
			@Override
			public int compare(DeviceCase o1, DeviceCase o2) {
				return o1.toString().compareTo(o2.toString());
			}
	    };
	    
	    setItems(sortedList.sorted(comp));
	}

	
	private Runnable getListViewLoader() {
		
		return new Runnable() {

			@Override
			public void run() {
				
				// preload
				try {
					
					JLog.fine("Preloading cases & devices");
					Case.collection.getAll();
					Device.collection.getAll();
				}
				catch (Exception exc) {
					ErrorPopup.show(exc);
				}
				
				Collection<DeviceCase> devices = new ArrayList<>();
				try {
					
					JLog.fine("Loading deviceCases");
					devices = DeviceCase.collection.getAll();
				}
				catch (Exception exc) {
					ErrorPopup.show(exc);
				}
				
				updateItems(devices);
				JLog.info(devices.size() + " devices found");
			}
			
		};
	}
}
