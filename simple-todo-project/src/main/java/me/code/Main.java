package me.code;

// Vi importerar de klasser vi behöver för att jobba med databaser
import java.sql.*;
// Scanner används för att läsa in data från användaren via terminalen
import java.util.Scanner;

public class Main {

    // Här sparar vi vår databasanslutning så vi kan använda den i hela programmet
    // "static" betyder att alla delar av programmet delar på samma anslutning
    private static Connection connection;

    // Vi skapar en Scanner som läser från terminalen (System.in)
    // "final" betyder att vi inte kan byta ut scannern senare
    private final static Scanner scanner = new Scanner(System.in);

    // main är programmets startpunkt - här börjar allt!
    public static void main(String[] args) {
        // try-catch används för att fånga upp eventuella fel
        // Om något går fel när vi ansluter till databasen vill vi inte att programmet kraschar
        try {
            connectToDatabase();  // Först ansluter vi till PostgreSQL-databasen
            createDatabaseTables();  // Sedan skapar vi tabellerna om de inte finns
        } catch (Exception exception) {
            System.out.println("Något gick snett, prova igen senare!");
            exception.printStackTrace();  // Skriver ut vad som gick fel, bra för felsökning
            return;  // Vi avslutar programmet om något gick fel med databasen
        }

        // Nu visar vi en meny för användaren
        System.out.println("Välkommen! Välj ett kommando:");
        System.out.println("1. Skapa todo");
        System.out.println("2. Radera todo");
        System.out.println("3. Avsluta");

        // Vi ger loopen ett namn "commandLoop" så vi kan hoppa ut ur den senare
        commandLoop:
        while (true) {  // En evighetsloop som fortsätter tills användaren väljer att avsluta
            // Vi läser in användarens val som ett heltal
            int choiceInput = scanner.nextInt();
            scanner.nextLine();  // Vi tar bort radbrytningen som blir kvar efter nextInt()

            // switch är som en massa if-satser, vi kollar vilket val användaren gjorde
            switch (choiceInput) {
                case 1: {
                    createTodo();  // Användaren vill skapa en ny todo
                    break;
                }
                case 2: {
                    deleteTodo();  // Användaren vill radera en todo
                    break;
                }
                case 3: {
                    break commandLoop;  // Hoppa ut ur loopen och avsluta programmet
                }
                default:
                    // Om användaren skrev något annat än 1, 2 eller 3
                    System.out.println("Det valet finns inte, prova igen!");
            }
        }

        // När loopen är klar stänger vi anslutningen till databasen
        // Det är viktigt att städa upp efter sig!
        try {
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Här ansluter vi till vår PostgreSQL-databas
    // "throws SQLException" betyder att om något går fel kastas felet vidare till den som anropade metoden
    public static void connectToDatabase() throws SQLException {
        // JDBC är ett sätt för Java att prata med databaser
        // localhost:5432 betyder att databasen körs på vår egen dator, port 5432
        // "lektion3" är namnet på vår databas
        String url = "jdbc:postgresql://localhost:5432/lektion3";
        String user = "postgres";  // Användarnamn för databasen
        String password = "password";  // Lösenord (i riktiga projekt ska detta inte vara hårdkodat!)

        // DriverManager skapar anslutningen åt oss och vi sparar den i vår "connection" variabel
        connection = DriverManager.getConnection(url, user, password);

        System.out.println("Databas ansluten!");
    }

    // Här skapar vi tabellen "todos" i databasen om den inte redan finns
    public static void createDatabaseTables() throws SQLException {
        // SQL-kommandot för att skapa vår tabell
        // SERIAL = ett id som räknas upp automatiskt (1, 2, 3...)
        // PRIMARY KEY = id är unik för varje rad
        // TEXT = en textsträng (titeln på vår todo)
        // BOOL = true/false (om todon är klar eller inte)
        // IF NOT EXISTS = skapa bara om tabellen inte redan finns
        String sql = "CREATE TABLE IF NOT EXISTS todos (id SERIAL PRIMARY KEY, title TEXT, completed BOOL);";

        // try-with-resources: statement stängs automatiskt när vi är klara
        // Det här är bra eftersom vi inte behöver komma ihåg att stänga den manuellt
        try (Statement statement = connection.createStatement()) {

            // execute() kör SQL-kommandot
            // Den returnerar true om resultatet är en ResultSet (data tillbaka)
            // För CREATE TABLE vill vi att den ska returnera false
            if (statement.execute(sql)) {
                System.out.println("FEL!");
                return;
            }

            System.out.println("Tabeller skapade!");
        }
    }

    // Här skapar vi en ny todo och sparar den i databasen
    public static void createTodo() {
        System.out.print("Skriv en titel: ");
        String titleInput = scanner.nextLine();  // Vi läser in vad användaren skriver

        // INSERT INTO lägger till en ny rad i tabellen
        // Vi använder ? som platshållare - detta skyddar mot SQL-injection attacker!
        // completed sätts till false eftersom en ny todo inte är klar än
        String sql = "INSERT INTO todos (title, completed) VALUES (?, false)";

        // PreparedStatement är säkrare än vanligt Statement
        // Vi kan stoppa in värden på ett säkert sätt med setString()
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Vi byter ut första ? (position 1) mot användarens titel
            // Java räknar från 1, inte från 0 här!
            statement.setString(1, titleInput);

            // executeUpdate() kör SQL-kommandot och returnerar antal påverkade rader
            int rows = statement.executeUpdate();
            if (rows == 1) {  // Om en rad lades till är allt ok!
                System.out.println("Todo skapad!");
            } else {
                System.out.println("Något gick fel, prova igen.");
            }
        } catch (SQLException exception) {
            // Om något går fel med databasen fångar vi felet här
            System.out.println("Kunde inte skapa todo.");
            exception.printStackTrace();
        }
    }

    // Här raderar vi en todo från databasen baserat på id
    public static void deleteTodo() {
        System.out.print("Vilket id vill du radera?: ");
        int idInput = scanner.nextInt();  // Vi läser in vilket id användaren vill radera
        scanner.nextLine();  // Tar bort radbrytningen som blir kvar

        // DELETE FROM tar bort rader från tabellen
        // WHERE id = ? betyder att vi bara vill radera raden med det specifika id:t
        String sql = "DELETE FROM todos WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Vi byter ut ? mot det id som användaren angav
            // setInt() används för heltal, medan setString() användes för text
            statement.setInt(1, idInput);

            // executeUpdate() returnerar antal rader som påverkades
            int rows = statement.executeUpdate();
            if (rows == 1) {  // Om en rad togs bort lyckades vi!
                System.out.println("Todo raderad!");
            } else {  // Om 0 rader påverkades finns inte det id:t
                System.out.println("Ingen todo med det id:t finns.");
            }
        } catch (SQLException exception) {
            // Om något går fel med databasen fångar vi felet här
            System.out.println("Kunde inte radera todo.");
            exception.printStackTrace();
        }
    }
}
