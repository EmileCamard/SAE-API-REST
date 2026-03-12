DROP TABLE IF EXISTS Deposit, users, accepts, WasteType, CollectionPoint CASCADE;

-- TABLE WASTE TYPES
CREATE TABLE WasteType (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(20),
    pointsPerKilo INTEGER
);

-- TABLE COLLECTION POINTS
CREATE TABLE CollectionPoint (
    id SERIAL PRIMARY KEY,
    adresse VARCHAR(50),
    capaciteMax INTEGER
);

-- TABLE ACCEPTS
CREATE TABLE accepts (
    pointid INT NOT NULL,
    wastetypeid INT NOT NULL,
    PRIMARY KEY(pointid, wastetypeid),
    FOREIGN KEY (pointid) REFERENCES CollectionPoint(id) ON DELETE CASCADE,
    FOREIGN KEY (wastetypeid) REFERENCES WasteType(id) ON DELETE CASCADE
);

-- TABLE USERS
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(10) CHECK (role IN ('USER','ADMIN')) NOT NULL
);

-- TABLE DEPOSIT
CREATE TABLE Deposit (
    id SERIAL PRIMARY KEY,
    userId INT NOT NULL,
    pointId INT NOT NULL,
    wasteTypeId INT NOT NULL,
    poids INTEGER NOT NULL,

    FOREIGN KEY (userId) REFERENCES users(id),
    FOREIGN KEY (pointId) REFERENCES CollectionPoint(id),
    FOREIGN KEY (wasteTypeId) REFERENCES WasteType(id)
);


-- Waste types
INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('électronique', 5);
INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('batteries', 10);
INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('textiles', 15);

-- Collection points
INSERT INTO CollectionPoint(adresse, capaciteMax) VALUES ('Centre Ville', 67);
INSERT INTO CollectionPoint(adresse, capaciteMax) VALUES ('IUT Info', 200);
INSERT INTO CollectionPoint(adresse, capaciteMax) VALUES ('Zone commerciale', 120);

-- Accepts
INSERT INTO accepts(pointid, wastetypeid) VALUES (1, 2);
INSERT INTO accepts(pointid, wastetypeid) VALUES (2, 1);
INSERT INTO accepts(pointid, wastetypeid) VALUES (3, 3);

-- Users
INSERT INTO users(login, password, role) VALUES ('alice', 'pass', 'USER');
INSERT INTO users(login, password, role) VALUES ('bob', 'pass', 'USER');
INSERT INTO users(login, password, role) VALUES ('admin', 'adminpass', 'ADMIN');

-- Deposits
INSERT INTO Deposit(userId, pointId, wasteTypeId, poids) VALUES (1, 1, 2, 5);
INSERT INTO Deposit(userId, pointId, wasteTypeId, poids) VALUES (2, 2, 1, 3);
INSERT INTO Deposit(userId, pointId, wasteTypeId, poids) VALUES (1, 3, 3, 8);