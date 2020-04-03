package GoApp.UserInterface;

import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.control.Tab;

public abstract class AbstractMainTab extends Tab {

	abstract public void onTabInit();
	abstract public void onTabDisplay() throws Exception;
	
	abstract public String getLabel();
	abstract public Node getContentPane();
	
	public AbstractMainTab() {
		
		setText(getLabel());
		setContent(getContentPane());
		onTabInit();

		setOnSelectionChanged(new EventHandler<Event>() {
			@Override
			public void handle(Event event) {
				event.consume();
				if (((Tab) event.getSource()).isSelected()) {
					try { onTabDisplay(); }
					catch(Exception exc) {
						ErrorPopup.show(exc);
					}
				}
					
			}
		});
	}
	
}
