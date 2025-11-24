package se.sprinto.hakan.chatapp.dao;

import se.sprinto.hakan.chatapp.model.Message;
import se.sprinto.hakan.chatapp.model.User;
import se.sprinto.hakan.chatapp.util.DatabaseUtil;

import java.sql.*;

public class UserDatabaseDAO implements UserDAO {

    public UserDatabaseDAO() {
    }

    @Override
    public User login(String username, String password) {
        String sql = """
                     SELECT u.id AS user_id, u.username, u.password,
                            m.id AS message_id, m.text, m.timestamp
                            FROM users u
                            LEFT JOIN `message` m ON u.id = m.user_id
                            WHERE u.username = ? AND u.password = ?
                     """;

        User user = null;
            try(    Connection conn = DatabaseUtil.getInstance().getConnection();
                    PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, username);
                stmt.setString(2, password);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        if (user == null) {
                            int id = rs.getInt("user_id");
                            user = new User(id, rs.getString("username"), rs.getString("password"));
                        }
                        int messageId = rs.getInt("message_id");
                        if (messageId > 0) {
                            Message msg = new Message(
                                    messageId,
                                    user.getId(),
                                    rs.getString("text"),
                                    rs.getTimestamp("timestamp").toLocalDateTime()
                            );
                            user.getMessages().add(msg);
                        }
                    }
                }
        } catch (SQLException e) {
            System.err.println("Fel vid inloggning: " + e.getMessage());
        }
        return user;
    }

    @Override
    public User register(User user) {

        String sql = """
                     INSERT INTO users (username, password)
                     VALUES (?, ?)
                     """;
            try (   Connection conn = DatabaseUtil.getInstance().getConnection();
                    PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                stmt.setString(1, user.getUsername());
                stmt.setString(2, user.getPassword());
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        user.setId(id);
                    }
                }
        } catch (SQLException e) {
            System.err.println("Fel vid registrering - " + e.getMessage());
        }
        return user;
    }
}


