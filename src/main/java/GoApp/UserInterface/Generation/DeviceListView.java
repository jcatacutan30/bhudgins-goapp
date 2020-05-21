package GoApp.UserInterface.Generation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;

import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.Mage.CaseTypeAttributeOption;
import GoApp.ListingCore.Entities.Mage.DeviceAttributeOption;
import GoApp.UserInterface.ErrorPopup;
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
						
						try {
							devices = DeviceCase.collection.search(query);
							filterUnset(devices);
						}
						catch (Exception exc) {
							ErrorPopup.show(exc);
							return;
						}

						updateItems(devices);
					}
				};
				
				searchThread.setName("DeviceListView.search() Thread");
				searchThread.start();
			}
		}).start();
		
	}
	
	void updateItems(Collection<DeviceCase> devices) {
		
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
	
	public static void filterUnset(Collection<DeviceCase> devices) throws Exception {

		Collection<String> mageDeviceCodes = new ArrayList<>(); 
		DeviceAttributeOption.collection.getAll().stream()
			.forEach(dao -> {
				if (dao.getId() > 0L) {
					mageDeviceCodes.add(dao.getValue().toUpperCase());
//					JLog.debug("MageDeviceCode: " + dao.getValue().toUpperCase());
				}
			});
		
		Collection<String> mageCaseTypeCodes = new ArrayList<>();
		CaseTypeAttributeOption.collection.getAll().stream()
			.forEach(ctao -> {
				if (ctao.getId() > 0L) {
					mageCaseTypeCodes.add(ctao.getValue().toUpperCase());
//					JLog.debug("MageCaseTypeCode: " + ctao.getValue().toUpperCase());
				}
			});
		
		Collection<DeviceCase> remove = new ArrayList<>();
		for (DeviceCase dc : devices) {
			
//			JLog.debug("Checking: " + dc.getCase().getPhoneProductKind().toUpperCase()
//					+ ", " + dc.getCase().getTabletProductKind().toUpperCase()
//					+ ", " + dc.getDevice().getCode().toUpperCase());
			
			if (!mageDeviceCodes.contains(dc.getDevice().getCode().toUpperCase())
					|| (!mageCaseTypeCodes.contains(dc.getCase().getPhoneProductKind().toUpperCase())
					&& !mageCaseTypeCodes.contains(dc.getCase().getTabletProductKind().toUpperCase())))
				remove.add(dc);
		}
		
		for (DeviceCase dc : remove) {
//			 JLog.debug("Removed " + dc.toString());
			devices.remove(dc);
		}
	}
}
