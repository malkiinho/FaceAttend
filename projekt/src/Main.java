import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = DataBaseConnection.connect()) {

            String sql = "SELECT * FROM students";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String surname = rs.getString("surname");

                System.out.println(id + " " + name + " " + surname);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
