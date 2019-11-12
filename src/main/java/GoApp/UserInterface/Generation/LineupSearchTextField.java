package GoApp.UserInterface.Generation;

import GoApp.Nodes;
import GoApp.UserInterface.ErrorPopup;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TextField;

public class LineupSearchTextField extends TextField implements ChangeListener<String> {
	
	public LineupSearchTextField() {
		this("");
	}
	
	public LineupSearchTextField(String text) {
		
		super(text);
		Nodes.setId(this);
		textProperty().addListener(this);
	}

	@Override
	public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
		
		try {
			
			LineupListView llv = (LineupListView)
					Nodes.getByClass(LineupListView.class);
			
			llv.search(newValue);
			
		} catch (Exception exc) {
			
			ErrorPopup.show(exc);
			return;
		}
	}
}
