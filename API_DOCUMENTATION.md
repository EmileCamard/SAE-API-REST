# EcoDrop API - Documentation

Cette documentation décrit l'architecture REST, le schéma de la base de données et les fonctionnalités de l'API EcoDrop.

## 1. Schéma de la Base de Données

Le schéma est conçu pour gérer les points de collecte, les types de déchets et les dépôts des utilisateurs.

- **WasteType** : Catalogue des déchets (ID, nom, points/kg).
- **CollectionPoint** : Lieux de collecte (ID, adresse, capacité max).
- **accepts** : Table de liaison (Many-to-Many) entre points et types de déchets.
- **users** : Utilisateurs avec rôles `USER` ou `ADMIN`.
- **Deposit** : Dépôts effectués (ID, utilisateur, point, type, poids, date, statut `collecte`).

### Requêtes SQL Complexes

#### Leaderboard (Top 10 recycleurs)
Le score est calculé en sommant le produit du poids par les points par kilo de chaque déchet déposé.
```sql
SELECT u.id, u.login, u.role, SUM(d.poids * w.pointsPerKilo) as score
FROM Users u
JOIN Deposit d ON u.id = d.userId
JOIN WasteType w ON d.wasteTypeId = w.id
GROUP BY u.id, u.login, u.role
ORDER BY score DESC
LIMIT 10;
```

#### Points en Surcharge (> 80%)
On calcule le poids total non collecté pour chaque point et on le compare à sa capacité maximale.
```sql
SELECT cp.id, cp.adresse, cp.capaciteMax
FROM CollectionPoint cp
LEFT JOIN Deposit d ON cp.id = d.pointId AND d.collecte = false
GROUP BY cp.id, cp.adresse, cp.capaciteMax
HAVING COALESCE(SUM(d.poids), 0) > cp.capaciteMax * 0.8;
```

## 2. API REST

### Authentification
- **GET /auth/token?login=...&password=...**
    - Retourne un token Base64 (`id:login:role`).
    - Public.
    - `200 OK` ou `401 Unauthorized`.

### Gestion des Déchets (WasteTypes)
- **GET /waste-types** : Liste tous les types. (Public)
- **GET /waste-types/{id}** : Détails d'un type. (Public, `404` si absent)
- **POST /waste-types** : Ajout d'un type. (Token requis, `201 Created`)
- **PUT /waste-types/{id}** : Mise à jour complète. (Token requis, `200 OK`)
- **DELETE /waste-types/{id}** : Suppression. (Admin requis, `204 No Content`, `409 Conflict` si utilisé)

### Points de Collecte
- **GET /points** : Liste tous les points. (Public)
- **GET /points/{id}** : Détails avec déchets acceptés imbriqués. (Public)
- **GET /points/{id}/status** : Taux de remplissage dynamique. (Public)
- **GET /points/overloaded** : Liste des points à > 80%. (**Admin requis**)
- **DELETE /points/{id}/clear** : Vide le point (`collecte = true`). (**Admin requis**)

### Dépôts (Deposits)
- **GET /deposits** : Liste détaillée avec noms des déchets et adresses. (Public)
- **POST /deposits** : Enregistre un dépôt. (Token requis)
    - `400 Bad Request` si poids négatif ou point saturé.
- **PUT / PATCH /deposits/{id}** : Modifications mineures. (Token requis)

## 3. Sécurité et Rôles

L'API utilise un `SecurityFilter` Java EE pour protéger les ressources :
- **GET** : Accès public (sauf `/points/overloaded`).
- **POST/PUT/PATCH/DELETE** : Nécessite un Header `Authorization: Bearer <token>`.
- **ADMIN** : Seul rôle autorisé pour `DELETE` et les statistiques de surcharge.
- **USER** : Peut consulter et effectuer des dépôts (`POST /deposits`).

## 4. Codes de Retour HTTP
- `200 OK` : Succès.
- `201 Created` : Ressource créée (ex: POST).
- `204 No Content` : Succès sans contenu (ex: DELETE).
- `400 Bad Request` : Erreur client (format, logique métier).
- `401 Unauthorized` : Token manquant ou invalide.
- `403 Forbidden` : Droits insuffisants (ex: USER tente un DELETE).
- `404 Not Found` : Ressource inexistante.
- `409 Conflict` : Violation d'intégrité (ex: suppression déchet utilisé).
