---
author: Lektion 3 - SQL i Java
date: MMMM dd, YYYY
paging: "%d / %d"
---

# Lektion 3

## Dagens agenda

1. Frågor och repetition
2. Genomgång av
   1. Gradle
   2. JDBC grundläggande
   3. Statement vs PreparedStatement
   4. ResultSet
   5. Best practices
3. Kahoot quiz
4. Övning med handledning

---

# Vad är Gradle?

Build automation tool för Java-projekt.

**Gradle hanterar:**
- Kompilering av kod
- Dependencies (externa bibliotek)
- Testning
- Packaging (skapa JAR-filer)
- Deployment

**Alternativ:** Maven, Ant

---

# Varför Gradle?

**Utan Gradle:**
- Ladda ner JAR-filer manuellt
- Hantera versions-konflikter själv
- Bygga projekt manuellt
- Svårt att dela projekt

**Med Gradle:**
- Automatisk nedladdning av dependencies
- Enkel version-hantering
- Ett kommando för att bygga: `gradle build`
- Alla i teamet får samma dependencies

---

# Gradle vs Maven

**Gradle:**
- Använder Groovy eller Kotlin DSL
- `build.gradle` eller `build.gradle.kts`
- Snabbare builds
- Mer flexibel

**Maven:**
- Använder XML
- `pom.xml`
- Mer "convention over configuration"
- Äldre och mer etablerad

Båda är bra val.

---

# Skapa Gradle projekt

**I IntelliJ:**
1. New Project → Gradle
2. Välj Java
3. Välj Gradle DSL (Groovy eller Kotlin)

**Från terminal:**
```bash
gradle init
```

---

# Projekt struktur

```
my-project/
├── build.gradle          # Build configuration
├── settings.gradle       # Project settings
├── gradlew              # Gradle wrapper (Unix)
├── gradlew.bat          # Gradle wrapper (Windows)
└── src/
    ├── main/
    │   └── java/        # Din kod här
    └── test/
        └── java/        # Tester här
```

---

# build.gradle.kts (Kotlin)

```kotlin
plugins {
    java
    application
}

group = "com.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.postgresql:postgresql:42.7.3")
}

application {
    mainClass.set("com.example.Main")
}
```

---

# Lägga till dependencies

Hitta på Maven Central: <https://central.sonatype.com/>

```groovy
dependencies {
    // PostgreSQL JDBC driver
    implementation 'org.postgresql:postgresql:42.7.3'
    
    // Annat exempel: Gson
    implementation 'com.google.code.gson:gson:2.10.1'
    
    // JUnit för tester
    testImplementation 'org.junit.jupiter:junit-jupiter:5.10.0'
}
```

---

# Gradle Wrapper

Inkluderat i projekt - alla använder samma Gradle-version.

**Kör kommandon:**
```bash
# Unix/Mac
./gradlew build

# Windows
gradlew.bat build
```

**Behöver inte installera Gradle globalt!**

---

# Vanliga Gradle kommandon

```bash
./gradlew build          # Kompilera och bygga projekt
./gradlew clean          # Ta bort byggfiler
./gradlew run            # Kör application
./gradlew test           # Kör tester
./gradlew tasks          # Visa alla tillgängliga tasks
./gradlew dependencies   # Visa alla dependencies
```

---

# Gradle i IntelliJ

**Gradle-verktyg i högra sidofältet:**
- Se alla tasks
- Kör tasks med dubbelklick
- Reload projekt efter ändringar i build.gradle

**Tips:** Klicka på "Reload All Gradle Projects" efter att du ändrat dependencies!

---

# Felsökning Gradle

**Problem:** Dependencies laddas inte ner
- Kontrollera internetanslutning
- Klicka "Reload All Gradle Projects" i IntelliJ
- Kör `./gradlew clean build`

**Problem:** Fel version av Java
```groovy
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
```

---

# Gradle tips

1. **Använd wrapper** - committa `gradlew` och `gradle/` till Git
2. **Lägg inte till `/build` i Git** - detta är genererade filer
3. **Specific versioner** - använd exakta versioner, inte `+`
4. **Reload efter ändringar** - i build.gradle
5. **Kör `clean` vid problem** - `./gradlew clean build`

---

# JDBC - Java Database Connectivity

API för att kommunicera med databaser från Java.

**Huvudkomponenter:**
- `DriverManager` - Hanterar databasdrivrutiner
- `Connection` - Representerar koppling till databas
- `Statement` / `PreparedStatement` - Kör SQL-queries
- `ResultSet` - Håller resultat från SELECT-queries

---

# Lägg till PostgreSQL dependency

**I build.gradle:**
```groovy
dependencies {
    implementation("org.postgresql:postgresql:42.7.3")
}
```

**Glöm inte reload!**

---

# Koppla upp till PostgreSQL

```java
// 1. Ladda driver (sker automatiskt i moderna JDBC)
// 2. Skapa connection
String url = "jdbc:postgresql://localhost:5432/mydb";
String user = "postgres";
String password = "password";

Connection conn = DriverManager.getConnection(url, user, password);
```

**Viktigt:** Stäng alltid connection när du är klar!

```java
conn.close();
```

---

# Try-with-resources

Automatisk resurshantering - stänger automatiskt!

```java
String url = "jdbc:postgresql://localhost:5432/mydb";

try (Connection conn = DriverManager.getConnection(url, user, pass)) {
    // Använd connection här
} catch (SQLException e) {
    e.printStackTrace();
}
// Connection stängs automatiskt här
```

---

# Statement

Används för enkla, statiska SQL-queries.

```java
try (Connection conn = DriverManager.getConnection(url, user, pass);
     Statement stmt = conn.createStatement()) {
    
    String sql = "SELECT * FROM users";
    ResultSet rs = stmt.executeQuery(sql);
    
    while (rs.next()) {
        System.out.println(rs.getString("username"));
    }
}
```

---

# Problem med Statement

**SQL Injection risk!**

```java
String username = "admin' OR '1'='1"; // Farlig input!
String sql = "SELECT * FROM users WHERE username = '" + username + "'";

// Resulterar i: SELECT * FROM users WHERE username = 'admin' OR '1'='1'
// Returnerar ALLA användare!
```

**Använd ALDRIG String concatenation med användarinput!**

---

# PreparedStatement

Säker mot SQL injection och mer effektiv.

```java
String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, username);  // Första ?
    pstmt.setString(2, password);  // Andra ?
    
    ResultSet rs = pstmt.executeQuery();
}
```

---

# Statement vs PreparedStatement

**Använd Statement:**
- Enkla queries utan parametrar
- Engångsqueries
- Ingen användarinput

**Använd PreparedStatement:**
- Queries med parametrar
- Användarinput
- Upprepade queries
- INSERT, UPDATE, DELETE

**Tumregel:** Använd nästan alltid PreparedStatement!

---

# executeQuery vs executeUpdate

**executeQuery()** - För SELECT
```java
ResultSet rs = pstmt.executeQuery();
// Returnerar ResultSet med data
```

**executeUpdate()** - För INSERT, UPDATE, DELETE
```java
int rowsAffected = pstmt.executeUpdate();
// Returnerar antal påverkade rader
```

---

# INSERT exempel

```java
String sql = "INSERT INTO users (username, email, age) VALUES (?, ?, ?)";

try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, "alice");
    pstmt.setString(2, "alice@example.com");
    pstmt.setInt(3, 25);
    
    int rows = pstmt.executeUpdate();
    System.out.println(rows + " rad(er) tillagd");
}
```

---

# UPDATE exempel

```java
String sql = "UPDATE users SET email = ? WHERE username = ?";

try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, "newemail@example.com");
    pstmt.setString(2, "alice");
    
    int rows = pstmt.executeUpdate();
    System.out.println(rows + " rad(er) uppdaterad");
}
```

---

# DELETE exempel

```java
String sql = "DELETE FROM users WHERE age < ?";

try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setInt(1, 18);
    
    int rows = pstmt.executeUpdate();
    System.out.println(rows + " rad(er) borttagen");
}
```

---

# ResultSet

Innehåller resultat från SELECT-query.

```java
ResultSet rs = pstmt.executeQuery();

while (rs.next()) {  // Flytta till nästa rad
    int id = rs.getInt("id");
    String name = rs.getString("username");
    String email = rs.getString("email");
    
    System.out.println(id + ": " + name + " - " + email);
}
```

**Viktigt:** Anropa `next()` innan du läser data!

---

# ResultSet metoder

```java
// Läsa olika datatyper
rs.getInt("column_name")
rs.getString("column_name")
rs.getDouble("column_name")
rs.getBoolean("column_name")
rs.getDate("column_name")
rs.getTimestamp("column_name")

// Eller med kolumnindex (börjar på 1!)
rs.getString(1)
rs.getInt(2)
```

---

# NULL-hantering

```java
ResultSet rs = pstmt.executeQuery();

while (rs.next()) {
    String email = rs.getString("email");
    
    if (rs.wasNull()) {
        System.out.println("Email är NULL");
    } else {
        System.out.println("Email: " + email);
    }
}
```

---

# Best Practices

1. **Använd try-with-resources** för automatisk stängning
2. **Använd PreparedStatement** för säkerhet
3. **Stäng resurser** i rätt ordning (ResultSet → Statement → Connection)
4. **Hantera SQLException** ordentligt
5. **Använd connection pooling** i produktion
6. **Lagra aldrig lösenord** i klartext i kod
7. **Använd environment variables** för credentials

---

# Vanliga fel och lösningar

**SQLException: No suitable driver**
- Glöm inte PostgreSQL dependency i build.gradle

**SQLException: Connection refused**
- Kontrollera att databasen körs och URL är korrekt

**SQLException: Column not found**
- Kolumnnamn är case-sensitive i ResultSet

**NullPointerException**
- Anropa `rs.next()` innan du läser data

---

# Komplett exempel

```java
public class DatabaseExample {
    private static final String URL = "jdbc:postgresql://localhost:5432/mydb";
    private static final String USER = "postgres";
    private static final String PASS = "password";
    
    public static void main(String[] args) {
        String sql = "SELECT * FROM users WHERE age > ?";
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, 18);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                System.out.println(rs.getString("username"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
```

---

# Sammanfattning

**Gradle:**
- Build tool för Java-projekt
- Hanterar dependencies automatiskt
- `build.gradle` för konfiguration

**JDBC:**
- Java's API för databaskommunikation
- PreparedStatement = Säkert mot SQL injection
- ResultSet = Innehåller query-resultat
- Try-with-resources = Automatisk resurshantering
