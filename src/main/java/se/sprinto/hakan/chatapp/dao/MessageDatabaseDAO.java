package se.sprinto.hakan.chatapp.dao;

import se.sprinto.hakan.chatapp.model.Message;
import se.sprinto.hakan.chatapp.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDatabaseDAO implements MessageDAO {



    public MessageDatabaseDAO() {
    }

    @Override
    public void saveMessage(Message message) {
        String sql = """ 
                INSERT INTO message (user_id, text, timestamp)
                VALUES (?, ?, ?)
                """;

            try (   Connection conn = DatabaseUtil.getInstance().getConnection();
                    PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, message.getUserId());
                stmt.setString(2, message.getText());
                stmt.setTimestamp(3, Timestamp.valueOf(message.getTimestamp()));

                stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Kunde inte spara meddelande -  " + e.getMessage());
        }
    }

    @Override
    public List<Message> getMessagesByUserId(int userId) {
        List<Message> messages = new ArrayList<>();
        String sql = """
                     SELECT * FROM message WHERE user_id = ?
                     ORDER BY timestamp ASC
                     """;
           try(    Connection conn = DatabaseUtil.getInstance().getConnection();
                   PreparedStatement stmt = conn.prepareStatement(sql)) {

               stmt.setInt(1, userId);


               try (ResultSet rs = stmt.executeQuery()) {
                   while (rs.next()) {
                       Message msg = new Message();
                       msg.setId(rs.getInt("id"));
                       msg.setUserId(rs.getInt("user_id"));
                       msg.setText(rs.getString("text"));
                       msg.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                       messages.add(msg);
                   }
               }
        } catch (SQLException e) {
            System.err.println("Kunde inte hämta meddelanden - " + e.getMessage());
        }
        return messages;
    }
}
