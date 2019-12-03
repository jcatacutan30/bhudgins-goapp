package GoApp.UserInterface.Generation;

import GoApp.Nodes;
import GoApp.UserInterface.ErrorPopup;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TextField;

public class DeviceSearchTextField extends TextField implements ChangeListener<String> {
	
	public DeviceSearchTextField() {
		this("HC-IPH|TPCR-IPH|LBWH-IPH");
	}
	
	public DeviceSearchTextField(String text) {
		
		super(text);
		Nodes.setId(this);
		textProperty().addListener(this);
	}

	@Override
	public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
		
		try {
			
			DeviceListView dlv = (DeviceListView)
					Nodes.getByClass(DeviceListView.class);

			dlv.search(newValue);
			
		} catch (Exception exc) {
			
			ErrorPopup.show(new Exception("Cannot find #generation_DeviceListView node"));
			return;
		}
		
	}
}
