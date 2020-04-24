package GoApp;

import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.stage.Window;

public class Nodes {

	public static Node getById(String id) throws Exception {
			
		Window window = getPrimaryWindow();
		Node node = window.getScene().lookup("#" + id);
		
		if (node == null)
			throw new Exception("Node #" + id + " was not found");
		
		return node;
	}
	
//	public static Node getByClass(Class<?> cls) throws Exception {
//		return getById(cls.getCanonicalName().replace(".", "_"));
//	}
		
	public static Window getPrimaryWindow() throws Exception {

		Window primaryWindow = null;
		for (Window window : Stage.getWindows()) {
			
			if (window.getProperties().containsKey("StageName")
					&& window.getProperties().get("StageName") != null
					&& window.getProperties().get("StageName").equals("Primary"))
				primaryWindow = window;
		}
		
		if (primaryWindow == null)
			throw new Exception("Primary Stage is not set");
		
		return primaryWindow;
	}

	public static void setId(Node node) {
		node.setId(node.getClass().getCanonicalName().replace(".", "_"));
	}
}
