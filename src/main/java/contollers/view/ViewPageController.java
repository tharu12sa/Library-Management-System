package contollers.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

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
    private Label lblMemberCount;

    @FXML
    private TableView<Map<String, String>> tblMembers;

    @FXML
    private ComboBox<String> cmbFilterYear;

    @FXML
    private TextField txtSearch;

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
    private FilteredList<Map<String, String>> filteredMemberList;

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

    private void setupFiltering() {
        filteredMemberList = new FilteredList<>(masterMemberList, p -> true);

        Runnable applyFilter = () -> {
            String searchText = txtSearch != null ? txtSearch.getText() : "";
            String selectedYear = cmbFilterYear != null ? cmbFilterYear.getValue() : "All Years";

            filteredMemberList.setPredicate(member -> {
                // 1. Text filter (Member ID, Name, NIC)
                if (searchText != null && !searchText.trim().isEmpty()) {
                    String lower = searchText.trim().toLowerCase();
                    String id = member.getOrDefault("member_id", "").toLowerCase();
                    String name = member.getOrDefault("member_name", "").toLowerCase();
                    String nic = member.getOrDefault("nic", "").toLowerCase();

                    if (!id.contains(lower) && !name.contains(lower) && !nic.contains(lower)) {
                        return false;
                    }
                }

                // 2. Registration Year filter
                if (selectedYear != null && !selectedYear.equals("All Years") && !selectedYear.trim().isEmpty()) {
                    String regDate = member.getOrDefault("register_date", "").trim();
                    if (!regDate.startsWith(selectedYear.trim())) {
                        return false;
                    }
                }

                return true;
            });

            updateCountLabel();
        };

        if (txtSearch != null) {
            txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilter.run());
        }
        if (cmbFilterYear != null) {
            cmbFilterYear.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter.run());
        }

        if (tblMembers != null) {
            tblMembers.setItems(filteredMemberList);
        }
    }

    private void updateCountLabel() {
        if (lblMemberCount == null) return;
        int visibleCount = filteredMemberList != null ? filteredMemberList.size() : masterMemberList.size();
        int totalCount = masterMemberList.size();
        if (visibleCount == totalCount) {
            lblMemberCount.setText("Total: " + totalCount + " Members");
        } else {
            lblMemberCount.setText("Showing: " + visibleCount + " of " + totalCount + " Members");
        }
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
        setupFiltering();
    }
}
