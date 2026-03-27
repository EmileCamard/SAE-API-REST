
---

# EcoDrop API – Documentation

Cette documentation décrit l’architecture REST, le schéma de la base de données et les fonctionnalités de l’API **EcoDrop**.

---

# 1. Schéma de la Base de Données

Le schéma est conçu pour gérer les points de collecte, les types de déchets et les dépôts des utilisateurs.

### Tables

* **WasteType** : Catalogue des déchets *(ID, nom, points/kg)*
* **CollectionPoint** : Lieux de collecte *(ID, adresse, capacité max)*
* **accepts** : Table de liaison *(Many-to-Many)* entre points et types de déchets
* **users** : Utilisateurs avec rôles `USER` ou `ADMIN`
* **Deposit** : Dépôts *(ID, utilisateur, point, type, poids, date, collecte)*

---

## Requêtes SQL Complexes

### Leaderboard (Top 10 recycleurs)

Le score est calculé en sommant le produit du poids par les points par kilo.

```sql
SELECT u.id, u.login, u.role, SUM(d.poids * w.pointsPerKilo) as score
FROM Users u
JOIN Deposit d ON u.id = d.userId
JOIN WasteType w ON d.wasteTypeId = w.id
GROUP BY u.id, u.login, u.role
ORDER BY score DESC
LIMIT 10;
```

---

### Points en surcharge (> 80%)

On compare le poids total non collecté à la capacité maximale.

```sql
SELECT cp.id, cp.adresse, cp.capaciteMax
FROM CollectionPoint cp
LEFT JOIN Deposit d ON cp.id = d.pointId AND d.collecte = false
GROUP BY cp.id, cp.adresse, cp.capaciteMax
HAVING COALESCE(SUM(d.poids), 0) > cp.capaciteMax * 0.8;
```

---

# 2. API REST

## Authentification

| URI           | Méthode | Description                         | Accès  |
| ------------- | ------- | ----------------------------------- | ------ |
| `/auth/token` | GET     | Retourne un token (`id:login:role`) | Public |

### Réponse

```json
{
  "token": "xxxxxx"
}
```

### Codes

| Code | Description  |
| ---- | ------------ |
| 200  | Succès       |
| 401  | Unauthorized |

---

## Gestion des Déchets (WasteTypes)

| URI                 | Méthode | Description        | Accès  |
| ------------------- | ------- | ------------------ | ------ |
| `/waste-types`      | GET     | Liste des déchets  | Public |
| `/waste-types/{id}` | GET     | Détail d’un déchet | Public |
| `/waste-types`      | POST    | Ajouter            | Token  |
| `/waste-types/{id}` | PUT     | Modifier           | Token  |
| `/waste-types/{id}` | DELETE  | Supprimer          | Admin  |

### Codes

| Code | Description |
| ---- | ----------- |
| 200  | OK          |
| 201  | Created     |
| 204  | No Content  |
| 404  | Not Found   |
| 409  | Conflict    |

---

## Points de Collecte

| URI                   | Méthode | Description               | Accès  |
| --------------------- | ------- | ------------------------- | ------ |
| `/points`             | GET     | Liste des points          | Public |
| `/points/{id}`        | GET     | Détail + déchets acceptés | Public |
| `/points/{id}/status` | GET     | Taux de remplissage       | Public |
| `/points/overloaded`  | GET     | Points > 80%              | Admin  |
| `/points/{id}/clear`  | DELETE  | Vider un point            | Admin  |

---

## Dépôts (Deposits)

| URI              | Méthode   | Description      | Accès  |
| ---------------- | --------- | ---------------- | ------ |
| `/deposits`      | GET       | Liste des dépôts | Public |
| `/deposits`      | POST      | Ajouter un dépôt | USER   |
| `/deposits/{id}` | PUT/PATCH | Modifier         | Token  |

### Exemple de requête

```json
{
  "userId": 1,
  "pointId": 2,
  "wasteTypeId": 3,
  "poids": 10
}
```

### Codes

| Code | Description |
| ---- | ----------- |
| 201  | Created     |
| 400  | Bad Request |
| 403  | Forbidden   |

---

# 3.  Sécurité et Rôles

L’API utilise un système de sécurité basé sur **token (Bearer)**.

###  Règles

| Type de requête    | Accès            |
| ------------------ | ---------------- |
| GET                | Public           |
| POST / PUT / PATCH | Token requis     |
| DELETE             | Admin uniquement |

---

### Rôles

| Rôle  | Droits                                   |
| ----- | ---------------------------------------- |
| USER  | Consultation + dépôts                    |
| ADMIN | Accès total + suppression + statistiques |

---

###  Header attendu

```
Authorization: Bearer <token>
```

---

# 4.  Codes de Retour HTTP

| Code | Description  |
| ---- | ------------ |
| 200  | OK           |
| 201  | Created      |
| 204  | No Content   |
| 400  | Bad Request  |
| 401  | Unauthorized |
| 403  | Forbidden    |
| 404  | Not Found    |
| 409  | Conflict     |
