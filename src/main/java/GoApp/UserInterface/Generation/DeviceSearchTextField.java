package GoApp.UserInterface.Generation;

import GoApp.Nodes;
import GoApp.UserInterface.ErrorPopup;
import GoApp.UserInterface.Identity;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TextField;

public class DeviceSearchTextField extends TextField implements ChangeListener<String> {
	
	public DeviceSearchTextField() {
		// this("Apple|Samsung|Huawei ");
		this("HP40PRO|NOVA6|A012020|G9880|G985F|G980F|G9780|S20ULTRA|S20PLUS|GXYS20|K302019|A2141PRO|A1707PRO|A1932AIR|ONEMACRO|MOTOG8PLS|ENJOY10|MOTOE6PLY|NOTE8T|NOVA5Z|LGK40S|LGK50S|K202019|NOVA6SE|NOVA65G|A512019|HNV30|A712019|NOTE10LT|HNV30PR|REDMK30|A1706PRO|A1369AIR|PADT310|PADT308|NOKIA62|T720|AIRPDPRO|O7TPRO|REDMI8|MI9PRO|MI9LITE|REDMI8A|A905G2019|A70S2019|CC9PRO|G8XTHINQ|G8STHINQ|SFACEP6|ONEPLUS7T|MOTOE6|LGW10|LGW30|A50S2019|NOKIA72|PIXEL4XL|PIXEL4|IPAD102|P205|P302018|LGQ60|LGK50|NOKIA22|XPRXZ5|MATE30PRO|MATE30|MATE30LT|T860|M30S2019|A10E|A10S2019|A20S2019|IPH11|IPH11PMAX|IPH11PRO|IPH7|IPHXR|IPH6|IPH7P|IPHX|A502019|A102019|A402019 ");
	}
	
	public DeviceSearchTextField(String text) {
		
		super(text);
		textProperty().addListener(this);
	}

	@Override
	public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
		
		try {
			
			DeviceListView dlv = (DeviceListView)
					Nodes.getById(Identity.GENERATION_DEVICE_LIST_VIEW);

			dlv.search(newValue);
			
		} catch (Exception exc) {
			
			ErrorPopup.show(new Exception("Cannot find #generation_DeviceListView node"));
			return;
		}
		
	}
}
