-- Uppgift 2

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

-- Kontroll

SELECT COUNT(*) FROM owner;
SELECT COUNT(*) FROM pet;
SELECT COUNT(*) FROM visit;

-- Uppgift 3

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

SELECT COUNT(*)
FROM owner;
SELECT COUNT(*)
FROM pet;
SELECT COUNT(*)
FROM visit;

-- Uppgift 4

ALTER TABLE pet
    MODIFY name VARCHAR(100) NOT NULL;

ALTER TABLE owner
    ADD CONSTRAINT uq_owner_phone UNIQUE (phone);

ALTER TABLE visit
    ADD CONSTRAINT chk_visit_fee CHECK (fee >= 0);

SHOW CREATE TABLE owner;
SHOW CREATE TABLE pet;
SHOW CREATE TABLE visit;

-- Uppgift 5

-- Försök 1
-- INSERT INTO visit (pet_id, visit_date, diagnosis, fee)
-- VALUES (999, '2026-05-01', 'Test', 100);

-- Försök 2
-- INSERT INTO owner (name, phone)
-- VALUES ('Kopia Kopiasson', '070-111 11 11');

-- Försök 3
-- INSERT INTO visit (pet_id, visit_date, diagnosis, fee)
-- VALUES (1, '2026-05-01', 'Test', -100);

-- Kontroll

-- SELECT COUNT(*) FROM owner;
-- SELECT COUNT(*) FROM pet;
-- SELECT COUNT(*) FROM visit;

-- Uppgift 6

START TRANSACTION;

INSERT INTO owner (name, phone)
VALUES ('Lisa Ek', '070-555 55 55');

UPDATE pet
SET owner_id = LAST_INSERT_ID()
WHERE pet_id = 2;

COMMIT;

-- Kontroll

SELECT pet.name AS djur, owner.name AS agare
FROM pet
         JOIN owner ON pet.owner_id = owner.owner_id;
