# Java Chat-applikation med Databas

Ett skolprojekt där jag vidareutvecklat en befintlig chatt-applikation.
Projektet syftar till att öva på databasanslutning från Java, DAO-designmönster, och enhetstestning med JUnit.

## Syfte
- Ersätta befintliga listbaserade DAO:er med riktiga databasanslutningar (MySQL)
- Hantera användare och meddelanden via `UserDAO` och `MessageDAO`
- Öva på OOP, Singleton-design, filhantering, och JDBC
- Implementera enhetstest med H2 in-memory-databas

## Funktionalitet
- Registrera och logga in användare
- Skicka och lagra meddelanden i databasen
- Visa alla meddelanden för en viss användare
- Server/klient-kommunikation via sockets
- Enhetstest med JUnit som verifierar att meddelanden sparas korrekt

## Struktur
- `User` och `Message` – modellklasser motsvarande databastabeller
- `UserDatabaseDAO` och `MessageDatabaseDAO` – implementerar databaslogik
- `ChatServer`, `ClientHandler`, `ChatClient` – hanterar socket-kommunikation
- `DatabaseUtil` – Singleton som hanterar databasanslutning via `application.properties`
- `UI` interface – hanterar input/output
