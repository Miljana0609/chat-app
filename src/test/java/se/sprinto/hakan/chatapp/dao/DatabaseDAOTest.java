package se.sprinto.hakan.chatapp.dao;

import org.junit.jupiter.api.*;
import se.sprinto.hakan.chatapp.model.Message;
import se.sprinto.hakan.chatapp.model.User;
import se.sprinto.hakan.chatapp.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DatabaseDAOTest {

    private Connection conn;
    private UserDatabaseDAO userDatabaseDAO;
    private MessageDatabaseDAO messageDatabaseDAO;

    @BeforeAll
    void setUp() throws Exception {

        // Starta H2
        conn = DatabaseUtil.getInstance().getConnection();

        // Skapa tabellerna user och message
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE users (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(200),
                    password VARCHAR(200)
                             );
                    """);

            stmt.execute(
                    """
                     CREATE TABLE message (
                     id INT AUTO_INCREMENT PRIMARY KEY,
                     user_id INT,
                     text TEXT, 
                     timestamp TIMESTAMP,
                     FOREIGN KEY (user_id) REFERENCES users (id)
                          );
                     """);
        }

        // Skapa DAO instanser (MessageDatabaseDAO/UserDatabaseDAO)
        userDatabaseDAO = new UserDatabaseDAO();
        messageDatabaseDAO = new MessageDatabaseDAO();
        }


        @Test
        void testUserAndMessage() throws SQLException {

            // Registrera en ny user med register() i UserDatabaseDAO
            User user = new User("anna", "12345");
            userDatabaseDAO.register(user);
            Assertions.assertTrue(user.getId() > 0, "User ID ska vara > 0");

            // Skapa två meddelande kopplade till användarens id
            Message msg1 = new Message(user.getId(), "Meddelande 1", LocalDateTime.now());
            Message msg2 = new Message(user.getId(), "Meddelande 2", LocalDateTime.now());

            // Spara meddelande i databaser via MessageDatabaseDAO
            messageDatabaseDAO.saveMessage(msg1);
            messageDatabaseDAO.saveMessage(msg2);

            // Hämta meddelanden och verifiera att listans storlek är 2
            List<Message> messages = messageDatabaseDAO.getMessagesByUserId(user.getId());
            Assertions.assertEquals(2, messages.size(), "Det ska finnas exakt 2 meddelanden");
        }
    }

