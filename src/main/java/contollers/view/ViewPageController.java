package contollers.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;

public class ViewPageController implements Initializable {


    ViewMemberController viewMemberController = new ViewMemberController();

    @FXML
    private Button btnAddBook;

    @FXML
    private Button btnAddMembers;

    @FXML
    private Button btnDashBoard;

    @FXML
    private Button btnHistory;

    @FXML
    private Button btnIssueBook;

    @FXML
    private Button btnReturnBook;

    @FXML
    private Button btnView;

    @FXML
    private TableView<Map<String, String>> tblMembers;

    @FXML
    private ComboBox<String> cmbFilterYear;

    @FXML
    private TableColumn<Map<String, String>, String> colAddress;

    @FXML
    private TableColumn<Map<String, String>, String> colBirthday;

    @FXML
    private TableColumn<Map<String, String>, String> colEmail;

    @FXML
    private TableColumn<Map<String, String>, String> colMemberID;

    @FXML
    private TableColumn<Map<String, String>, String> colMemberName;

    @FXML
    private TableColumn<Map<String, String>, String> colNIC;

    private ObservableList<Map<String, String>> masterMemberList = FXCollections.observableArrayList();

    private void initializeColumns() {
        colMemberID.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOrDefault("member_id", "")));
        colMemberName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOrDefault("member_name", "")));
        colAddress.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOrDefault("address", "")));
        colEmail.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOrDefault("email", "")));
        colBirthday.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOrDefault("birthday", "")));
        colNIC.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOrDefault("nic", "")));
    }

    private void loadData() {
        ObservableList<Map<String, String>> membersFromDb = viewMemberController.getAllMembers();
        masterMemberList.setAll(membersFromDb);
        if (tblMembers != null) {
            tblMembers.setItems(masterMemberList);
        }

    }
    private void loadFilterOption(){
        ObservableList<String> years = FXCollections.observableArrayList();
        years.add("All Years");
        years.addAll(viewMemberController.getRegisterDate());
        cmbFilterYear.setItems(years);
        cmbFilterYear.setValue("All Years");
    }
    @FXML
    void btnAddBookOnAction(ActionEvent event) {


    }

    @FXML
    void btnAddMembersOnAction(ActionEvent event) {

    }

    @FXML
    void btnDashBoardOnAction(ActionEvent event) {

    }

    @FXML
    void btnHistoryOnAction(ActionEvent event) {

    }

    @FXML
    void btnIssueBookOnAction(ActionEvent event) {

    }

    @FXML
    void btnReturnBookOnAction(ActionEvent event) {

    }

    @FXML
    void btnViewOnAction(ActionEvent event) {

    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeColumns();
        loadData();
        loadFilterOption();
    }
}
