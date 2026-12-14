package contollers.view;

import db.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ViewMemberController {

    Connection connection = DBConnection.getInstance().getConnection();


    public ObservableList<Map<String, String>> getAllMembers() {
        ObservableList<Map<String, String>> memberList = FXCollections.observableArrayList();
        String sql = "SELECT member_id, member_name, address, email, birthday, nic, created_at FROM members " +
                "ORDER BY member_id ASC";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                Map<String, String> row = new HashMap<>();
                row.put("member_id", resultSet.getString("member_id") != null ? resultSet.getString("member_id") : "");
                row.put("member_name", resultSet.getString("member_name") != null ? resultSet.getString("member_name") : "");
                row.put("address", resultSet.getString("address") != null ? resultSet.getString("address") : "");
                row.put("email", resultSet.getString("email") != null ? resultSet.getString("email") : "");
                row.put("birthday", resultSet.getString("birthday") != null ? resultSet.getString("birthday") : "");
                row.put("nic", resultSet.getString("nic") != null ? resultSet.getString("nic") : "");
                row.put("created_at", resultSet.getString("created_at") != null ? resultSet.getString("created_at") : "");
                memberList.add(row);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return memberList;
    }

    public ObservableList<String> getRegisterDate(){
        ObservableList<String> yearList = FXCollections.observableArrayList();
        String sql ="SELECT DISTINCT YEAR(created_at) AS reg_year FROM members WHERE created_at IS NOT NULL" +
                " ORDER BY reg_year DESC";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String year = resultSet.getString("reg_year");
                if (year != null && !year.isBlank()) {
                    yearList.add(year);
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not load registration years from DB: " + e.getMessage());
        }
        if (yearList.isEmpty()) {
            yearList.addAll("2025","2026", "2027", "2028","2029","2030");
        }

        return yearList;
    }

}
