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
    FOREIGN KEY (wastetypeid) REFERENCES WasteType(id),
    PRIMARY KEY(pointid, wastetypeid)
);

INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('électronique', 5);
INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('batteries', 10);
INSERT INTO WasteType(nom, pointsPerKilo) VALUES ('textiles', 15);

INSERT INTO CollectionPoint ()