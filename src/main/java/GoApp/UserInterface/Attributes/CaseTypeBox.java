package GoApp.UserInterface.Attributes;

import java.util.Collection;

import GoApp.ListingCore.Entities.Mage.CaseTypeAttributeOption;
import GoApp.ListingCore.Generation.CaseTypeAttribute;
import GoApp.UserInterface.ErrorPopup;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;

public class CaseTypeBox extends HBox {

	public CaseTypeBox() {
		
		Label lblCase = new Label("Case Types");
		
		Button btnCaseStatus = new Button("Status");
		btnCaseStatus.setId("btnCaseTypeStatus");
		btnCaseStatus.setOnAction(getCaseTypeHandler());
		setMargin(btnCaseStatus, new Insets(0, 10, 0, 10));
		
		Button btnCaseUpdate = new Button("Update");
		btnCaseUpdate.setId("btnCaseTypeUpdate");
		btnCaseUpdate.setOnAction(getCaseTypeHandler());

		Button btnCaseSort = new Button("Sort");
		btnCaseSort.setId("btnCaseTypeSort");
		btnCaseSort.setOnAction(getCaseTypeHandler());
		setMargin(btnCaseSort, new Insets(0, 10, 0, 10));
		
		setAlignment(Pos.CENTER_LEFT);
		getChildren().add(lblCase);
		getChildren().add(btnCaseStatus);
		getChildren().add(btnCaseUpdate);
		getChildren().add(btnCaseSort);
	}
	
	private static EventHandler<ActionEvent> getCaseTypeHandler() {
		return new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				
				String id = ((Button)event.getSource()).getId();
				 
				if (id.equalsIgnoreCase("btnCaseTypeSort")) {
					try { CaseTypeAttribute.sort(); }
					catch (Exception exc) { ErrorPopup.show(exc); }
				}
				
				else if (id.equalsIgnoreCase("btnCaseTypeUpdate")) {
					try { CaseTypeAttribute.update(); }
					catch (Exception exc) { ErrorPopup.show(exc); }
				}
				
				else if (id.equalsIgnoreCase("btnCaseTypeStatus")) {
					
					Collection<CaseTypeAttributeOption> caseTypes;
					try { caseTypes = CaseTypeAttributeOption.collection.getAll(); }
					catch (Exception exc) {
						ErrorPopup.show(exc);
						return;
					}
					
					String caseTypesStr = "";
					for (CaseTypeAttributeOption ctao : caseTypes) {
						caseTypesStr = caseTypesStr
								+ ctao.getValue()
								+ System.lineSeparator();
					}
					
					Alert alert = new Alert(AlertType.INFORMATION,
							null, ButtonType.CLOSE);
					alert.setHeaderText("CaseTypes (" + caseTypes.size() + ")");
					alert.setContentText(caseTypesStr);
					alert.show();
				}
				
			}
		};
	}
}
