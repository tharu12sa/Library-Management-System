
package contollers.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import scene.SceneManager;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class ViewPageController implements Initializable {

    private final ViewMemberController viewMemberController = new ViewMemberController();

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

    @FXML
    private TableColumn<Map<String, String>, Void> colActions;

    private final ObservableList<Map<String, String>> masterMemberList = FXCollections.observableArrayList();

    private FilteredList<Map<String, String>> filteredMemberList;

    private String editingMemberId = null;

    private final Map<String, TextField> editFields = new HashMap<>();



    private void initializeColumns() {

        colMemberID.setCellValueFactory(cell -> new SimpleStringProperty
                (cell.getValue().getOrDefault("member_id", "")));
        colMemberName.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getOrDefault("member_name", "")));
        colAddress.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getOrDefault("address", "")));
        colEmail.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getOrDefault("email", "")));
        colBirthday.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getOrDefault("birthday", "")));
        colNIC.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getOrDefault("nic", "")));

        // Editable cells
        colMemberName.setCellFactory(col -> createEditableCell("member_name"));
        colAddress.setCellFactory(col -> createEditableCell("address"));
        colEmail.setCellFactory(col -> createEditableCell("email"));
        colBirthday.setCellFactory(col -> createEditableCell("birthday"));
        colNIC.setCellFactory(col -> createEditableCell("nic"));
    }

    // Create editable table cell
    private TableCell<Map<String, String>, String> createEditableCell(String fieldName) {
        return new TableCell<Map<String, String>, String>() {

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                Map<String, String> member = getTableRow().getItem();
                String memberId = member.get("member_id");

                if (editingMemberId != null && editingMemberId.equals(memberId)) {
                    TextField textField = editFields.get(fieldName);
                    setText(null);
                    setGraphic(textField);
                } else {
                    setGraphic(null);
                    setText(item);
                }
            }
        };
    }


    private void loadData() {
        ObservableList<Map<String, String>> membersFromDb = viewMemberController.getAllMembers();
        masterMemberList.setAll(membersFromDb);
        updateCountLabel();
    }


    private void loadFilterOption() {

        ObservableList<String> years = FXCollections.observableArrayList();
        years.add("Register Years");
        years.addAll(viewMemberController.getRegisterDate());
        cmbFilterYear.setItems(years);
        cmbFilterYear.setValue("Register Years");
    }


    private void setupFiltering() {

        filteredMemberList = new FilteredList<>(masterMemberList, member -> true);

        Runnable applyFilter = () -> {
            String searchText = txtSearch.getText();
            String selectedYear = cmbFilterYear.getValue();

            filteredMemberList.setPredicate(member -> {

                if (searchText != null && !searchText.trim().isEmpty()) {
                    String lower = searchText.trim().toLowerCase();
                    String id = member.getOrDefault("member_id", "").toLowerCase();
                    String name = member.getOrDefault("member_name", "").toLowerCase();
                    String nic = member.getOrDefault("nic", "").toLowerCase();

                    if (!id.contains(lower) && !name.contains(lower) && !nic.contains(lower)) {
                        return false;
                    }
                }

                if (selectedYear != null && !selectedYear.equals("Register Years") && !selectedYear.trim().isEmpty()) {
                    String regDate = member.getOrDefault("created_at", "");
                    if (!regDate.startsWith(selectedYear.trim())) {
                        return false;
                    }
                }

                return true;
            });

            updateCountLabel();
        };

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilter.run());
        cmbFilterYear.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter.run());
        tblMembers.setItems(filteredMemberList);
    }


    private void updateCountLabel() {

        int totalCount = masterMemberList.size();
        int visibleCount = filteredMemberList != null ? filteredMemberList.size() : totalCount;
        if (visibleCount == totalCount) {
            lblMemberCount.setText("Total: " + totalCount + " Members");
        } else {
            lblMemberCount.setText("Showing: " + visibleCount + " of " + totalCount + " Members");
        }
    }

    // Initialize Edit and Delete buttons
    private void initializeActionColumn() {

        colActions.setCellFactory(column -> new TableCell<Map<String, String>, Void>() {

            private final Button btnEdit = new Button("✎ Edit");
            private final Button btnDelete = new Button("✕ Delete");

            private final Button btnSave = new Button("✓ Save");
            private final Button btnCancel = new Button("✕ Cancel");

            private final HBox normalButtons = new HBox(8, btnEdit, btnDelete);
            private final HBox editButtons = new HBox(8, btnSave, btnCancel);

            {
                // Button alignment
                normalButtons.setAlignment(Pos.CENTER);
                editButtons.setAlignment(Pos.CENTER);

                // Button styling
                styleButton(btnEdit, "#2563EB", "#1D4ED8");
                styleButton(btnDelete, "#DC2626", "#B91C1C");

                styleButton(btnSave, "#16A34A", "#15803D");
                styleButton(btnCancel, "#64748B", "#475569");

                // Edit button
                btnEdit.setOnAction(event -> {
                    Map<String, String> member = getTableRow().getItem();

                    if (member != null && editingMemberId == null) {
                        startEditing(member);
                    }
                });

                // Delete button
                btnDelete.setOnAction(event -> {
                    Map<String, String> member = getTableRow().getItem();

                    if (member != null) {
                        deleteMember(member);
                    }
                });

                // Save button
                btnSave.setOnAction(event -> {
                    Map<String, String> member = getTableRow().getItem();

                    if (member != null) {
                        saveMember(member);
                    }
                });

                // Cancel button
                btnCancel.setOnAction(event -> cancelEditing());
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }

                Map<String, String> member = getTableRow().getItem();
                String memberId = member.get("member_id");

                if (editingMemberId != null && editingMemberId.equals(memberId)) {

                    setGraphic(editButtons);

                } else {

                    btnEdit.setDisable(editingMemberId != null);
                    btnDelete.setDisable(editingMemberId != null);

                    setGraphic(normalButtons);
                }
            }
        });
    }


    // Button styling method
    private void styleButton(Button button, String normalColor, String hoverColor) {

        button.setMinWidth(68);
        button.setMinHeight(29);
        button.setStyle(
                "-fx-background-color: " + normalColor + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 7px;" +
                        "-fx-border-radius: 7px;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 5 9 5 9;"
        );

        button.setOnMouseEntered(event -> {
            if (!button.isDisabled()) {
                button.setStyle(
                        "-fx-background-color: " + hoverColor + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 11px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 7px;" +
                                "-fx-border-radius: 7px;" +
                                "-fx-cursor: hand;" +
                                "-fx-padding: 5 9 5 9;"
                );
            }
        });

        button.setOnMouseExited(event -> {
            if (!button.isDisabled()) {
                button.setStyle(
                        "-fx-background-color: " + normalColor + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 11px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 7px;" +
                                "-fx-border-radius: 7px;" +
                                "-fx-cursor: hand;" +
                                "-fx-padding: 5 9 5 9;"
                );
            }
        });
    }


    // Start editing selected row
    private void startEditing(Map<String, String> member) {
        editingMemberId = member.get("member_id");
        editFields.clear();

        editFields.put("member_name", new TextField(member.getOrDefault("member_name", "")));
        editFields.put("address", new TextField(member.getOrDefault("address", "")));
        editFields.put("email", new TextField(member.getOrDefault("email", "")));
        editFields.put("birthday", new TextField(member.getOrDefault("birthday", "")));
        editFields.put("nic", new TextField(member.getOrDefault("nic", "")));
        tblMembers.refresh();
    }

    // Save updated member
    private void saveMember(Map<String, String> member) {

        String memberId = member.get("member_id");
        String name = editFields.get("member_name").getText().trim();
        String address = editFields.get("address").getText().trim();
        String email = editFields.get("email").getText().trim();
        String birthday = editFields.get("birthday").getText().trim();
        String nic = editFields.get("nic").getText().trim();

        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Member name cannot be empty.");
            return;
        }

        boolean updated = viewMemberController.updateMember(
                memberId,
                name,
                address,
                email,
                birthday,
                nic
        );

        if (updated) {
            member.put("member_name", name);
            member.put("address", address);
            member.put("email", email);
            member.put("birthday", birthday);
            member.put("nic", nic);

            editingMemberId = null;
            editFields.clear();
            tblMembers.refresh();
            updateCountLabel();

            showAlert(Alert.AlertType.INFORMATION,
                    "Success",
                    "Member updated successfully!");

        } else {
            showAlert(Alert.AlertType.ERROR,
                    "Update Failed",
                    "Could not update member. Please check the database.");
        }
    }

    // Cancel editing
    private void cancelEditing() {
        editingMemberId = null;
        editFields.clear();
        tblMembers.refresh();
    }

    // Delete member
    private void deleteMember(Map<String, String> member) {

        String memberId = member.get("member_id");
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Member");
        alert.setHeaderText("Are you sure?");
        alert.setContentText(
                "Do you want to delete member ID: " + memberId + "?"
        );

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean deleted = viewMemberController.deleteMember(memberId);

                if (deleted) {
                    masterMemberList.remove(member);
                    updateCountLabel();
                    showAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            "Member deleted successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR,
                            "Delete Failed",
                            "Could not delete member. It may be linked to other records.");
                }
            }
        });
    }

    // Common alert method
    private void showAlert(Alert.AlertType type, String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    @FXML
    void btnAddBookOnAction(ActionEvent event) {
        SceneManager.switchPage("/view/book_page.fxml");
    }

    @FXML
    void btnAddMembersOnAction(ActionEvent event) {
        SceneManager.switchPage("/view/member_page.fxml");
    }

    @FXML
    void btnDashBoardOnAction(ActionEvent event) {
        SceneManager.switchPage("/view/dashBoard_page.fxml");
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
        initializeActionColumn();
        setupFiltering();
        loadFilterOption();
        loadData();
    }
}
