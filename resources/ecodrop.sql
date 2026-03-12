DROP TABLE IF EXISTS WasteType, CollectionPoint, accepts CASCADE;

CREATE TABLE WasteType (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(20),
    pointsPerKilo INTEGER
);

CREATE TABLE CollectionPoint (
    id SERIAL PRIMARY KEY,
    adresse VARCHAR(20),
    capaciteMax INTEGER
);

CREATE TABLE accepts (
    pointid INT NOT NULL,
    wastetypeid INT NOT NULL,
    FOREIGN KEY (pointid) REFERENCES CollectionPoint(id),
    FOREIGN KEY (wastetypeid) REFERENCES WasteType(id) ON DELETE CASCADE,
    PRIMARY KEY(pointid, wastetypeid)
);

INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('électronique', 5);
INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('batteries', 10);
INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('textiles', 15);

INSERT INTO CollectionPoint(adresse, capaciteMax) VALUES ('là', 67);
INSERT INTO CollectionPoint(adresse, capaciteMax) VALUES ('IUT Info', 200);
INSERT INTO CollectionPoint(adresse, capaciteMax) VALUES ('à côté de là', 120);

INSERT INTO accepts(pointid, wastetypeid) VALUES (1, 2);
INSERT INTO accepts(pointid, wastetypeid) VALUES (2, 1);
INSERT INTO accepts(pointid, wastetypeid) VALUES (3, 3);

