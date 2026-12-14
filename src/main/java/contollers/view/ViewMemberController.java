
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
        String sql = "SELECT member_id, member_name, address, email, " +
                "birthday, nic, created_at FROM members ORDER BY member_id ASC";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, String> row = new HashMap<>();

                row.put("member_id", rs.getString("member_id"));
                row.put("member_name", rs.getString("member_name"));
                row.put("address", rs.getString("address"));
                row.put("email", rs.getString("email"));
                row.put("birthday", rs.getString("birthday"));
                row.put("nic", rs.getString("nic"));
                row.put("created_at", rs.getString("created_at"));

                row.replaceAll((key, value) -> value == null ? "" : value);
                memberList.add(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return memberList;
    }


    public ObservableList<String> getRegisterDate() {
        ObservableList<String> yearList = FXCollections.observableArrayList();
        String sql = "SELECT DISTINCT YEAR(created_at) AS reg_year " +
                "FROM members WHERE created_at IS NOT NULL ORDER BY reg_year DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String year = rs.getString("reg_year");
                if (year != null && !year.isBlank()) {
                    yearList.add(year);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return yearList;
    }

    // Update member
    public boolean updateMember(
            String memberId,
            String name,
            String address,
            String email,
            String birthday,
            String nic) {

        String sql = "UPDATE members SET member_name = ?, " +
                "address = ?, email = ?, birthday = ?, nic = ? WHERE member_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, address);
            ps.setString(3, email);
            ps.setString(4, birthday);
            ps.setString(5, nic);
            ps.setString(6, memberId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete member
    public boolean deleteMember(String memberId) {

        String sql = "DELETE FROM members WHERE member_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, memberId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
