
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

# 2.  Sécurité et Rôles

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

# 3. API REST
---

## Authentification

| URI           | Méthode | Description                                | Accès  |
| ------------- | ------- | ------------------------------------------ | ------ |
| `/auth/token` | GET     | Retourne un token encodé (`id:login:role`) | Public |

---

## 1. GET /auth/token

### Requête

```http
GET /sae-ecodrop/auth/token?login=pierre&password=pierre
```

### Codes de retour

| Code | Description                              |
| ---- | ---------------------------------------- |
| 200  | Authentification réussie, token renvoyé  |
| 400  | Paramètre `login` ou `password` manquant |
| 401  | Identifiants invalides (Unauthorized)    |

### Réponse attendue

```json
{
  "token": "MToycGllcnJlOkFETUlO", 
  "role": "ADMIN"
}
```

---

### Exemple avec un utilisateur USER

```http
GET /sae-ecodrop/auth/token?login=paul&password=paul
```

**Réponse**

```json
{
  "token": "MTpwYXVsdDpVU0VS",
  "role": "USER"
}
```

---

## Gestion des Déchets (WasteTypes)

| URI                 | Méthode | Description                        | Accès            |
| ------------------- | ------- | ---------------------------------- | ---------------- |
| `/waste-types`      | GET     | Liste de tous les types de déchets | Public           |
| `/waste-types/{id}` | GET     | Détail d’un type de déchet         | Public           |
| `/waste-types`      | POST    | Créer un nouveau type de déchet    | Token (Admin)    |
| `/waste-types/{id}` | PUT     | Modifier un type existant          | Token (Admin)    |
| `/waste-types/{id}` | DELETE  | Supprimer un type de déchet        | Admin uniquement |

---

## 1. GET /waste-types

### Requête

```http
GET /sae-ecodrop/waste-types
Accept: application/json
```

### Codes de retour

| Code | Description                          |
| ---- | ------------------------------------ |
| 200  | Liste des types de déchets récupérée |

### Réponse attendue

```json
[
  {"id":1,"nom":"électronique","pointsPerKilo":5},
  {"id":2,"nom":"batteries","pointsPerKilo":10},
  {"id":3,"nom":"textiles","pointsPerKilo":15}
]
```

---

## 2. GET /waste-types/{id}

### Requête

```http
GET /sae-ecodrop/waste-types/1
```

### Codes de retour

| Code | Description               |
| ---- | ------------------------- |
| 200  | Type de déchet trouvé     |
| 404  | Type de déchet non trouvé |
| 400  | ID invalide               |

### Réponse attendue

```json
{
  "id": 1,
  "nom": "électronique",
  "pointsPerKilo": 5
}
```

---

## 3. POST /waste-types

### Requête

```http
POST /sae-ecodrop/waste-types
Authorization: Bearer {{authTokenAdmin}}
```

```json
{
  "nom": "électronique_v2",
  "pointsPerKilo": 6
}
```

### Codes de retour

| Code | Description              |
| ---- | ------------------------ |
| 201  | Type de déchet créé      |
| 400  | Données invalides        |
| 401  | Token manquant           |
| 403  | Accès refusé (non ADMIN) |

### Réponse

```json
{
  "id": 4,
  "nom": "électronique_v2",
  "pointsPerKilo": 6
}
```

---

## 4. PUT /waste-types/{id}

### Requête

```http
PUT /sae-ecodrop/waste-types/1
Authorization: Bearer {{authTokenAdmin}}
```

```json
{
  "nom": "électronique_modifié",
  "pointsPerKilo": 7
}
```

### Codes de retour

| Code | Description               |
| ---- | ------------------------- |
| 200  | Type de déchet mis à jour |
| 400  | Requête invalide          |
| 404  | Type de déchet non trouvé |
| 401  | Token manquant            |
| 403  | Accès refusé              |

### Réponse

```json
{
  "id": 1,
  "nom": "électronique_modifié",
  "pointsPerKilo": 7
}
```

---

## 5. DELETE /waste-types/{id}

### Requête

```http
DELETE /sae-ecodrop/waste-types/1
Authorization: Bearer {{authTokenAdmin}}
```

### Codes de retour

| Code | Description                                           |
| ---- | ----------------------------------------------------- |
| 204  | Type de déchet supprimé                               |
| 400  | ID invalide                                           |
| 401  | Token manquant                                        |
| 403  | Accès refusé (non ADMIN)                              |
| 409  | Déchet utilisé dans un dépôt (suppression impossible) |
| 500  | Erreur serveur                                        |

### Réponse

```http
204 No Content
```
---


---

## Points de Collecte

### Description

Les points de collecte représentent les lieux où les utilisateurs déposent leurs déchets.
Chaque point possède :

* une adresse (`adresse`)
* une capacité maximale (`capaciteMax`)
* une liste de types de déchets acceptés
* un état de remplissage basé sur les dépôts non collectés

---

## Endpoints

| URI                   | Méthode | Description                        | Accès  |
| --------------------- | ------- | ---------------------------------- | ------ |
| `/points`             | GET     | Liste des points                   | Public |
| `/points/{id}`        | GET     | Détail + déchets acceptés          | Public |
| `/points/{id}/status` | GET     | Taux de remplissage                | Public |
| `/points/overloaded`  | GET     | Points > 80% de capacité           | Admin  |
| `/points/{id}`        | PUT     | Modifier un point                  | Token  |
| `/points/{id}`        | PATCH   | Modifier un point                  | Token  |
| `/points/{id}/clear`  | DELETE  | Marquer les dépôts comme collectés | Admin  |

---


---

## 1. GET /points

### Requête

```http
GET /sae-ecodrop/points
```

### Codes de retour

| Code | Description                            |
| ---- | -------------------------------------- |
| 200  | Liste des points récupérée avec succès |

### Réponse attendue

```json
[
  {
    "id": 1,
    "adresse": "Centre Ville",
    "capaciteMax": 60
  }
]
```

---

## 2. GET /points/{id}

### Requête

```http
GET /sae-ecodrop/points/1
```

### Codes de retour

| Code | Description      |
| ---- | ---------------- |
| 200  | Point trouvé     |
| 404  | Point non trouvé |
| 400  | ID invalide      |

### Réponse attendue

```json
{
  "id": 1,
  "adresse": "Centre Ville",
  "capaciteMax": 60,
  "acceptedWasteTypes": [
    {
      "id": 1,
      "nom": "électronique",
      "pointsPerKilo": 5
    },
    {
      "id": 2,
      "nom": "batteries",
      "pointsPerKilo": 10
    }
  ]
}
```

---

## 3. GET /points/{id}/status

### Requête

```http
GET /sae-ecodrop/points/1/status
```

### Codes de retour

| Code | Description                |
| ---- | -------------------------- |
| 200  | Statut calculé avec succès |
| 404  | Point non trouvé           |
| 400  | Chemin ou ID invalide      |

### Réponse attendue

```json
{
  "id": 1,
  "adresse": "Centre Ville",
  "fillRatio": 83.3,
  "isFull": false
}
```

---

## 4. GET /points/overloaded

### Requête

```http
GET /sae-ecodrop/points/overloaded
Authorization: Bearer {{authTokenAdmin}}
```

### Codes de retour

| Code | Description                     |
| ---- | ------------------------------- |
| 200  | Liste des points surchargés     |
| 403  | Accès refusé (ADMIN uniquement) |

### Réponse attendue

```json
[
  {
    "id": 2,
    "adresse": "IUT Info",
    "capaciteMax": 200
  }
]
```

---

## 5. PATCH /points/{id}

### Requête

```http
PATCH /sae-ecodrop/points/1
Authorization: Bearer {{authTokenAdmin}}
```

```json
{
  "id": 1,
  "adresse": "Nouveau Nom Patch"
}
```

### Codes de retour

| Code | Description                                    |
| ---- | ---------------------------------------------- |
| 200  | Point modifié avec succès                      |
| 400  | Requête invalide (JSON ou ID)                  |
| 404  | Point non trouvé                               |
| 403  | Accès refusé (token requis / rôle insuffisant) |

### Réponse

```json
{
  "id": 1,
  "adresse": "Nouveau Nom Patch",
  "capaciteMax": ?
}
```

---

## 6. PUT /points/{id}

### Requête

```http
PUT /sae-ecodrop/points/1
Authorization: Bearer {{authTokenAdmin}}
```

```json
{
  "id": 1,
  "adresse": "Centre Ville Modifié",
  "capaciteMax": 65
}
```

### Codes de retour

| Code | Description      |
| ---- | ---------------- |
| 200  | Point mis à jour |
| 400  | Requête invalide |
| 404  | Point non trouvé |
| 403  | Accès refusé     |

### Réponse

```json
{
  "id": 1,
  "adresse": "Centre Ville Modifié",
  "capaciteMax": 65
}
```

---

## 7. DELETE /points/{id}/clear

### Requête

```http
DELETE /sae-ecodrop/points/1/clear
Authorization: Bearer {{authTokenAdmin}}
```

### Codes de retour

| Code | Description                     |
| ---- | ------------------------------- |
| 204  | Dépôts marqués comme collectés  |
| 400  | ID invalide                     |
| 403  | Accès refusé (ADMIN uniquement) |

### Réponse

```http
204 No Content
```

---

---

## Règles métier importantes

### 🔹 Calcul du remplissage

* Utilise uniquement les dépôts avec `collecte = false`
* Permet de suivre le **niveau réel de saturation**

---

### 🔹 Gestion des déchets acceptés

* Relation Many-to-Many via `accepts`
* Chargée dynamiquement dans `findById`

---

### 🔹 Surcharge (overloaded)

Un point est considéré comme surchargé si :

```text
poids_total_non_collecté > 80% de capaciteMax
```

---

## Codes de retour

| Code | Description |
| ---- | ----------- |
| 200  | OK          |
| 204  | No Content  |
| 400  | Bad Request |
| 403  | Forbidden   |
| 404  | Not Found   |


---


---


## Deposits – Gestion des Dépôts

| URI              | Méthode | Description                                      | Accès |
| ---------------- | ------- | ------------------------------------------------ | ----- |
| `/deposits`      | GET     | Retourne tous les dépôts avec infos type & point | Token |
| `/deposits/{id}` | GET     | Retourne un dépôt spécifique                     | Token |
| `/deposits`      | POST    | Crée un nouveau dépôt                            | Token |
| `/deposits/{id}` | PUT     | Modifie un dépôt existant (poids, collecte)      | Token |
| `/deposits/{id}` | PATCH   | Modifie partiellement un dépôt (alias PUT)       | Token |

---

## 1. GET /deposits

### Exemple de requête

```http
GET /sae-ecodrop/deposits
Accept: application/json
Authorization: Bearer {{authTokenUser}}
```

### Exemple de réponse

```json
[
  {
    "id": 1,
    "userId": 1,
    "pointId": 1,
    "wasteTypeId": 1,
    "poids": 10,
    "dateDepot": "2026-03-20T10:00:00",
    "collecte": false,
    "wasteTypeName": "électronique",
    "pointAddress": "Centre Ville"
  }
]
```

---

## 2. GET /deposits/{id}

### Exemple de requête

```http
GET /sae-ecodrop/deposits/1
Accept: application/json
Authorization: Bearer {{authTokenUser}}
```

### Codes d’erreur possibles

| Code | Description       |
| ---- | ----------------- |
| 404  | Deposit not found |
| 400  | Invalid ID format |

---

## 3. POST /deposits

### Exemple de requête

```http
POST /sae-ecodrop/deposits
Authorization: Bearer {{authTokenUser}}
Content-Type: application/json

{
  "pointId": 1,
  "wasteTypeId": 1,
  "poids": 5.5
}
```

### Exemple de réponse

```json
{
  "id": 10,
  "userId": 1,
  "pointId": 1,
  "wasteTypeId": 1,
  "poids": 5.5,
  "dateDepot": "2026-03-28T12:00:00",
  "collecte": false
}
```

### Codes d’erreur possibles

| Code | Description                   |
| ---- | ----------------------------- |
| 400  | Weight must be positive       |
| 400  | Collection point not found    |
| 400  | Collection point saturated    |
| 400  | Invalid JSON / request        |
| 403  | Unauthorized (token manquant) |

---

## 4. PUT /deposits/{id}

### Exemple de requête

```http
PUT /sae-ecodrop/deposits/1
Authorization: Bearer {{authTokenUser}}
Content-Type: application/json

{
  "poids": 8.5,
  "collecte": true
}
```

### Exemple de réponse

```json
{
  "id": 1,
  "poids": 8.5,
  "collecte": true
}
```

---

## Codes de retour généraux

| Code | Description |
| ---- | ----------- |
| 200  | OK          |
| 201  | Created     |
| 400  | Bad Request |
| 403  | Forbidden   |
| 404  | Not Found   |

---

---


---

## Users – Gestion des Utilisateurs

| URI                  | Méthode | Description                                 | Accès        |
| -------------------- | ------- | ------------------------------------------- | ------------ |
| `/users`             | GET     | Liste des utilisateurs                      | Token requis |
| `/users/leaderboard` | GET     | Top 10 recycleurs (score total)             | Public       |

---

## 1. GET /users/leaderboard

### Requête

```http
GET /sae-ecodrop/users/leaderboard
```

### Codes de retour

| Code | Description                                                                     |
| ---- | ------------------------------------------------------------------------------- |
| 200  | Succès, top 10 recycleurs renvoyé                                               |
| 400  | Bad Request, chemin invalide ou paramètre incorrect                             |
| 403  | Forbidden, accès non autorisé (si authentification requise pour autre endpoint) |

### Réponse attendue

```json
[
  {"id":3,"login":"alice","role":"USER","score":400.0},
  {"id":1,"login":"paul","role":"USER","score":220.0}
]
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
