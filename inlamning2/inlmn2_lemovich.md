# Inlämning 2 – Emil (lemovich)

All SQL finns i ordning i `inlmn2_lemovich.sql` och går att köra uppifrån och ner.
Java-koden ligger i paketet `org.example.vet`.

---

## Del A: Normalisera

### 1. Upprepning i kalkylbladet

Anna Berg och hennes telefonnummer står på tre rader, en för varje besök, och Rex
och Bella står två gånger var. Om Anna byter nummer måste man ändra på alla tre
ställena. Glömmer man en rad har hon plötsligt två olika nummer och man vet inte
vilket som stämmer. Det kallas **uppdateringsanomali**.

Det blir också konstigt åt andra hållet: tar man bort Saras enda besök försvinner
Sara och Pelle helt från systemet.

### 2. Skapa databasen

Jag delade upp kalkylbladet i tre tabeller: ägare, djur och besök. Varje djur
pekar på sin ägare och varje besök pekar på djuret. Besöket har ingen egen
koppling till ägaren, eftersom den redan går att hitta via djuret.

```sql
DROP DATABASE IF EXISTS vetclinic;
CREATE DATABASE vetclinic;
USE vetclinic;

CREATE TABLE owner
(
    owner_id INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100),
    phone    VARCHAR(20)
);

CREATE TABLE pet
(
    pet_id   INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100),
    species  VARCHAR(50),
    owner_id INT NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES owner (owner_id)
);

CREATE TABLE visit
(
    visit_id   INT AUTO_INCREMENT PRIMARY KEY,
    pet_id     INT NOT NULL,
    visit_date DATE,
    diagnosis  VARCHAR(100),
    fee        DECIMAL(8, 2),
    FOREIGN KEY (pet_id) REFERENCES pet (pet_id)
);
```

Telefonnumret är `VARCHAR` eftersom det börjar med 0 och har bindestreck, och
avgiften är `DECIMAL(8, 2)` eftersom det är pengar.

### 3. Lägga in datan

Ägarna läggs in först, sen djuren och sist besöken, eftersom de främmande
nycklarna måste peka på något som redan finns. Varje ägare och djur finns bara
en gång, och besöken pekar ut djuret med sitt id. Jag lade även till mig själv
och min hund Tom.

```sql
INSERT INTO owner (name, phone)
VALUES ('Anna Berg', '070-111 11 11'),
       ('Erik Holm', '070-222 22 22'),
       ('Sara Lind', '070-333 33 33'),
       ('Emil Lennström', '070-444 44 44');

INSERT INTO pet (name, species, owner_id)
VALUES ('Rex', 'Hund', 1),
       ('Misse', 'Katt', 1),
       ('Bella', 'Hund', 2),
       ('Pelle', 'Kanin', 3),
       ('Tom', 'Hund', 4);

INSERT INTO visit (pet_id, visit_date, diagnosis, fee)
VALUES (1, '2026-01-10', 'Vaccination', 450),
       (1, '2026-03-02', 'Klokklippning', 150),
       (2, '2026-02-14', 'Öroninflammation', 600),
       (3, '2026-01-20', 'Hälta', 800),
       (3, '2026-04-05', 'Kontroll', 300),
       (4, '2026-02-28', 'Tandkontroll', 350);
```

| Tabell  | `SELECT COUNT(*)` |
|---------|-------------------|
| `owner` | 4                 |
| `pet`   | 5                 |
| `visit` | 6                 |

---

## Del B: Skydda datan

### 4. Regler

Jag lade till reglerna i efterhand med `ALTER TABLE`:

```sql
ALTER TABLE pet
    MODIFY name VARCHAR(100) NOT NULL;

ALTER TABLE owner
    ADD CONSTRAINT uq_owner_phone UNIQUE (phone);

ALTER TABLE visit
    ADD CONSTRAINT chk_visit_fee CHECK (fee >= 0);
```

Så här ser tabellerna ut efteråt (`SHOW CREATE TABLE`):

```sql
CREATE TABLE `owner` (
  `owner_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`owner_id`),
  UNIQUE KEY `uq_owner_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

CREATE TABLE `pet` (
  `pet_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `species` varchar(50) DEFAULT NULL,
  `owner_id` int NOT NULL,
  PRIMARY KEY (`pet_id`),
  KEY `owner_id` (`owner_id`),
  CONSTRAINT `pet_ibfk_1` FOREIGN KEY (`owner_id`) REFERENCES `owner` (`owner_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

CREATE TABLE `visit` (
  `visit_id` int NOT NULL AUTO_INCREMENT,
  `pet_id` int NOT NULL,
  `visit_date` date DEFAULT NULL,
  `diagnosis` varchar(100) DEFAULT NULL,
  `fee` decimal(8,2) DEFAULT NULL,
  PRIMARY KEY (`visit_id`),
  KEY `pet_id` (`pet_id`),
  CONSTRAINT `visit_ibfk_1` FOREIGN KEY (`pet_id`) REFERENCES `pet` (`pet_id`),
  CONSTRAINT `chk_visit_fee` CHECK ((`fee` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
```

### 5. Försök att bryta mot reglerna

**Försök 1 – främmande nyckel:** ett besök för ett djur som inte finns.

```sql
INSERT INTO visit (pet_id, visit_date, diagnosis, fee)
VALUES (999, '2026-05-01', 'Test', 100);
```
```
[23000][1452] Cannot add or update a child row: a foreign key constraint fails
(`vetclinic`.`visit`, CONSTRAINT `visit_ibfk_1` FOREIGN KEY (`pet_id`) REFERENCES `pet` (`pet_id`))
```

**Försök 2 – UNIQUE:** en ny ägare med Annas telefonnummer.

```sql
INSERT INTO owner (name, phone)
VALUES ('Kopia Kopiasson', '070-111 11 11');
```
```
[23000][1062] Duplicate entry '070-111 11 11' for key 'owner.uq_owner_phone'
```

**Försök 3 – CHECK:** ett besök med negativ avgift.

```sql
INSERT INTO visit (pet_id, visit_date, diagnosis, fee)
VALUES (1, '2026-05-01', 'Test', -100);
```
```
[HY000][3819] Check constraint 'chk_visit_fee' is violated.
```

Efteråt är `COUNT(*)` fortfarande 4, 5 och 6, så ingen av de felaktiga raderna
kom in i databasen.

### 6. Transaktion

Jag flyttar Misse från Anna till en ny ägare, Lisa Ek. `INSERT` och `UPDATE`
ligger i samma transaktion så att antingen båda eller ingen av dem går igenom.

```sql
START TRANSACTION;

INSERT INTO owner (name, phone)
VALUES ('Lisa Ek', '070-555 55 55');

UPDATE pet
SET owner_id = LAST_INSERT_ID()
WHERE pet_id = 2;

COMMIT;
```

Resultat:

| djur  | ägare          |
|-------|----------------|
| Rex   | Anna Berg      |
| Misse | Lisa Ek        |
| Bella | Erik Holm      |
| Pelle | Sara Lind      |
| Tom   | Emil Lennström |

**Iakttagelse 1:** Lisa fick `owner_id` 6 och inte 5. Det misslyckade
UNIQUE-försöket i uppgift 5 hann reservera id 5, och `AUTO_INCREMENT`
återanvänder aldrig ett id. Den lovar alltså unika id:n, inte att de kommer i
följd. Därför använde jag `LAST_INSERT_ID()` istället för att gissa på 5.

**Iakttagelse 2:** Misses gamla besök (öroninflammationen den 14 februari) hör nu
till Lisa, eftersom besöken pekar på djuret och inte på ägaren. Det kan vara
rätt, eftersom journalen följer djuret, men det kan också vara fel om man vill
veta vem som betalade.

---

## Del C: Java mot databasen

Båda klasserna läser anslutningen från miljövariablerna `DB_URL`, `DB_USER` och
`DB_PASSWORD`, så inga lösenord står i koden.

### 7. Lista alla djur med JDBC och JPA

**JDBC** (`JdbcPetLister.java`) – här skriver jag SQL:en själv:

```sql
SELECT pet_id, name, species, owner_id FROM pet
```

**JPA/Hibernate** (`JpaPetLister.java` + entiteten `Pet.java`) – här skriver jag
JPQL (`SELECT p FROM Pet p`) och Hibernate genererar SQL:en. Loggad med
`hibernate.show_sql`:

```sql
select
    p1_0.pet_id,
    p1_0.name,
    p1_0.owner_id,
    p1_0.species
from
    pet p1_0
```

Båda ger samma resultat:

```
1: Rex (Hund), ägare 1
2: Misse (Katt), ägare 6
3: Bella (Hund), ägare 2
4: Pelle (Kanin), ägare 3
5: Tom (Hund), ägare 4
```

**Skillnader:**

- I JDBC skriver jag SQL:en själv. I JPA skriver jag en fråga om Java-klassen
  `Pet`, och Hibernate översätter den till SQL.
- Hibernate ger tabellen ett eget alias (`p1_0`) och sätter det framför varje
  kolumn.
- Hibernate räknar upp kolumnerna själv utifrån entiteten och lägger dem i sin
  egen ordning (`owner_id` före `species`).
- Med JDBC läser jag varje kolumn för hand med `rs.getString(...)`. Med JPA får
  jag tillbaka färdiga `Pet`-objekt.
- Hibernate kör med `Autocommit mode: false`, alltså alltid i en transaktion,
  medan JDBC-koden sparar varje sats direkt.
- I grunden kör båda samma `SELECT` mot databasen.

### 8. findPetsByName

Metoden ligger i `PetFinder.java`. Namnet skickas in med en `?`-platshållare och
`setString`, inte genom att klistra ihop strängar:

```java
String sql = "SELECT pet_id, name, species, owner_id FROM pet WHERE name = ?";
...
ps.setString(1, name);
```

Om man klistrar in namnet direkt i SQL-strängen kan någon skriva in
`x' OR '1'='1` och få ut alla djur, eftersom texten blir en del av SQL-koden
(SQL-injektion). Med `PreparedStatement` skickas namnet som ren data, så
databasen letar bara efter ett djur som bokstavligen heter så.

Anrop och resultat:

```
Sök på 'Rex':
[PetRow[id=1, name=Rex, species=Hund, ownerId=1]]
Sök på injektionsförsöket x' OR '1'='1:
[]
```

Injektionsförsöket ger en tom lista, så anropet är säkert.

