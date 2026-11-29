package contollers.member;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import scene.SceneManager;

import java.time.LocalDate;

public class MemberPageController {

    AddMemberController addMemberController = new AddMemberController();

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
    private DatePicker dateBirth;

    @FXML
    private TextArea txtAddress;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtMemberID;

    @FXML
    private TextField txtNIC;

    @FXML
    private TextField txtName;

    @FXML
    void btnAddBookOnAction(ActionEvent event) {
        SceneManager.switchPage("/view/book_page.fxml");

    }

    @FXML
    void btnAddMembersOnAction(ActionEvent event) {
        SceneManager.switchPage("/view/member_page.fxml");

    }

    @FXML
    void btnClearOnAction(ActionEvent event) {
        clearFields();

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
    void btnSaveMemberOnAction(ActionEvent event) {
        String memberID= txtMemberID.getText();
        String name = txtName.getText();
        String NIC = txtNIC.getText();
        String email = txtEmail.getText();
        LocalDate birthday = dateBirth.getValue();
        String address = txtAddress.getText();

        if (name == null || name.trim().isEmpty() ||
                NIC == null || NIC.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                birthday == null || address == null || address.trim().isEmpty()){
            new Alert(Alert.AlertType.WARNING, "Please fill in all required fields!").show();
            return;
        }

        if (memberID == null || memberID.trim().isEmpty()) {
            memberID = addMemberController.generateMemberID(NIC);
            txtMemberID.setText(memberID);
        }

        try {
            boolean isAdded = addMemberController.addMember(
                    memberID.trim(),
                    name.trim(),
                    NIC.trim(),
                    email.trim(),
                    birthday.toString(),
                    address.trim()
            );

            if (isAdded) {
                new Alert(Alert.AlertType.INFORMATION, "Member Added Successfully!\nMember ID: " + memberID).show();
                clearFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to Add member!").show();
            }
        }catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Error: " + e.getMessage()).show();
        }

    }

    private void clearFields() {
        txtMemberID.clear();
        txtName.clear();
        txtNIC.clear();
        dateBirth.setValue(null);
        txtAddress.clear();
        txtEmail.clear();
    }



    @FXML
    void btnViewOnAction(ActionEvent event) {
        SceneManager.switchPage("/view/view_page.fxml");

    }

    @FXML
    public void btnGenerateIDOnAction(ActionEvent actionEvent) {
        String NIC = txtNIC.getText();

        if (NIC == null || NIC.trim().isEmpty()){
            new Alert(Alert.AlertType.WARNING, "Please add NIC Number!").show();
            return;
        }
        try {
            String memberID = addMemberController.generateMemberID(NIC);
            txtMemberID.setText(memberID);
        }catch (Exception e){
            new Alert(Alert.AlertType.ERROR, "Failed to generate Member ID: " + e.getMessage()).show();
        }
    }
}

