DROP TABLE IF EXISTS Deposit, Users, accepts, WasteType, CollectionPoint CASCADE;

CREATE TABLE WasteType (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(50) NOT NULL,
    pointsPerKilo INTEGER NOT NULL
);

CREATE TABLE CollectionPoint (
    id SERIAL PRIMARY KEY,
    adresse VARCHAR(100) NOT NULL,
    capaciteMax INTEGER NOT NULL
);

CREATE TABLE accepts (
    pointid INT NOT NULL,
    wastetypeid INT NOT NULL,
    PRIMARY KEY(pointid, wastetypeid),
    FOREIGN KEY (pointid) REFERENCES CollectionPoint(id) ON DELETE CASCADE,
    FOREIGN KEY (wastetypeid) REFERENCES WasteType(id) ON DELETE CASCADE
);

CREATE TABLE Users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(10) CHECK (role IN ('USER','ADMIN')) NOT NULL
);

CREATE TABLE Deposit (
    id SERIAL PRIMARY KEY,
    userId INT NOT NULL,
    pointId INT NOT NULL,
    wasteTypeId INT NOT NULL,
    poids NUMERIC NOT NULL CHECK (poids > 0),
    dateDepot TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    collecte BOOLEAN DEFAULT FALSE,

    FOREIGN KEY (userId) REFERENCES Users(id),
    FOREIGN KEY (pointId) REFERENCES CollectionPoint(id),
    FOREIGN KEY (wasteTypeId) REFERENCES WasteType(id)
);

INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('électronique', 5);
INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('batteries', 10);
INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('textiles', 15);

INSERT INTO CollectionPoint(adresse, capaciteMax) VALUES ('Centre Ville', 60);
INSERT INTO CollectionPoint(adresse, capaciteMax) VALUES ('IUT Info', 200);
INSERT INTO CollectionPoint(adresse, capaciteMax) VALUES ('Zone commerciale', 120);

INSERT INTO accepts(pointid, wastetypeid) VALUES (1, 1), (1, 2);
INSERT INTO accepts(pointid, wastetypeid) VALUES (2, 1), (2, 2), (2, 3);
INSERT INTO accepts(pointid, wastetypeid) VALUES (3, 3);

INSERT INTO Users(login, password, role) VALUES ('paul', 'paul', 'USER');
INSERT INTO Users(login, password, role) VALUES ('pierre', 'pierre', 'ADMIN');
INSERT INTO Users(login, password, role) VALUES ('alice', 'alice', 'USER');

INSERT INTO Deposit(userId, pointId, wasteTypeId, poids, dateDepot, collecte) VALUES (1, 1, 1, 10, '2026-03-20 10:00:00', false);
INSERT INTO Deposit(userId, pointId, wasteTypeId, poids, dateDepot, collecte) VALUES (1, 2, 2, 5, '2026-03-21 11:30:00', false);

INSERT INTO Deposit(userId, pointId, wasteTypeId, poids, dateDepot, collecte) VALUES (3, 1, 2, 40, '2026-03-22 15:00:00', false);

INSERT INTO Deposit(userId, pointId, wasteTypeId, poids, dateDepot, collecte) VALUES (1, 3, 3, 8, '2026-03-15 09:00:00', true);
