package GoApp.UserInterface.Generation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;

import GoApp.Nodes;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.GoApp;
import JLog2.JLog;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;

public class LineupListView extends ListView<Lineup> {
	
	Thread searchThread;

	public LineupListView() {

		getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
		GoApp.onUiLoad.add(getListViewLoader());
		Nodes.setId(this);
	}
	
	public synchronized void search(String query) {
		
		if (searchThread != null) {
			while (searchThread.isAlive())
				searchThread.interrupt();
			searchThread = null;
		}
		
		searchThread = new Thread() {
			Collection<Lineup> lineups = new ArrayList<>();
			public void run() {
				try { lineups = Lineup.collection.search(query); }
				catch (Exception exc) {
					ErrorPopup.show(exc);
					return;
				}
				
				Platform.runLater(new Runnable() {
					public void run() {
						updateItems(lineups);
					}
				});
			}
		};
		
		searchThread.setName("LineupListView.search() Thread");
		searchThread.start();
	}
	
	private void updateItems(Collection<Lineup> lineups) {

		if (!Platform.isFxApplicationThread()) {
			Platform.runLater(new Runnable() {
				public void run() { updateItems(lineups); }
			});
			return;
		}

	    ObservableList<Lineup> oList = FXCollections.observableArrayList();
	    for (Lineup lineup : lineups)
	    	oList.add(lineup);

	    SortedList<Lineup> sortedList = new SortedList<>(oList);
	    Comparator<Lineup> comp = new Comparator<Lineup>() {
			@Override
			public int compare(Lineup o1, Lineup o2) {
				return o1.toString().compareTo(o2.toString());
			}
	    };
	    
		
	    setItems(sortedList.sorted(comp));
	}

	
	private Runnable getListViewLoader() {
		
		return new Runnable() {

			@Override
			public void run() {
				
				JLog.info("Loading Lineups");
				
				Collection<Lineup> lineups = new ArrayList<>();
				try { lineups = Lineup.collection.getAll(); }
				catch (Exception exc) { ErrorPopup.show(exc); }
				
				updateItems(lineups);

				JLog.info(lineups.size() + " lineups found");
			}
			
		};
	}
}
