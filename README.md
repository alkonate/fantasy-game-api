# Fantasy Game API

API REST d'un RPG fantasy au tour par tour (projet de session 420-310-MV). Le sujet complet est dans
`doc/Projet_de_session_API_RPG_A26.pdf`.

Le serveur est la source de vérité : l'API exprime des **actions du jeu** (« ouvrir un lobby », « verrouiller
le lobby »), jamais une modification directe de l'état. Le stockage est **en mémoire seulement** : tout est
perdu au redémarrage.

## Sommaire

- [Prérequis](#prérequis)
- [Lancer l'API](#lancer-lapi)
- [Lancer les tests](#lancer-les-tests)
- [Architecture](#architecture)
- [Authentification](#authentification)
- [Routes](#routes)
- [Parcours complet avec curl](#parcours-complet-avec-curl)
- [Erreurs](#erreurs)
- [Règles du domaine](#règles-du-domaine)
- [Limites connues](#limites-connues)

## Prérequis

- **Java 21**
- **Maven 3.9+** (le dépôt n'a pas de wrapper `mvnw`)
- Spring Boot 3.4 est téléchargé par Maven.

```bash
java -version   # 21
mvn -version
```

## Lancer l'API

```bash
mvn spring-boot:run
```

L'API écoute sur `http://localhost:8080`. Pour vérifier qu'elle répond (401 attendu, faute de jeton) :

```bash
curl -i http://localhost:8080/lobbies
```

Pour produire un jar exécutable :

```bash
mvn clean package -DskipTests
java -jar target/fantasy-game-api-1.0-SNAPSHOT.jar
```

## Lancer les tests

| Commande | Ce qui est exécuté |
|---|---|
| `mvn test` | Tests unitaires et tests web (`src/test`) |
| `mvn verify` | Tests unitaires + tests d'acceptation Cucumber (`*AcceptanceTest`, via failsafe) |
| `mvn clean verify` | Même chose, après un nettoyage complet |
| `mvn test -Dtest=NameTest` | Une seule classe de tests unitaires |
| `mvn test -Dtest=HeroUnitTestSuite` | Tests unitaires et web d'un seul module |
| `mvn verify -Dit.test=HeroProfileAcceptanceTest` | Scénarios Cucumber d'un seul contexte |

Suites par module :

| Module | Tests unitaires et web | Tests d'acceptation |
|---|---|---|
| Joueur | `PlayerUnitTestSuite` | `PlayerAcceptanceTest` |
| Héros | `HeroUnitTestSuite` | `HeroProfileAcceptanceTest` |
| Lobby | `LobbyUnitTestSuite` | `LobbyAcceptanceTest` |
| Commun (web, authentification) | `SharedUnitTestSuite` | — |

Les types de tests :

- **Unitaires** : chaque règle est testée sur le value object qui la porte (`NameTest`, `AbilityTest`...).
- **Web** : `@SpringBootTest` + MockMvc sur le vrai câblage (`<Contrôleur>Test`) ; l'état est préparé par
  l'API (`ApiTestClient`).
- **Acceptation** : scénarios Gherkin en français dans `src/acceptance/resources/<contexte>/*.feature`.
  Ils appellent les use cases directement, sans HTTP. Un scénario tagué `@todo` est écrit mais pas encore
  implémenté : il est exclu de l'exécution.

> `src/acceptance` est ajouté aux sources de test : un code d'acceptation qui ne compile pas bloque aussi
> `mvn test`.

## Architecture

Architecture hexagonale, un contexte borné (DDD) par domaine. Spring reste dans `infrastructure` : le
domaine et les use cases ne portent aucune annotation.

```
src/main/java/com/example/fantasygame/api/
  module/<contexte>/            player, hero, lobby
    model/                      agrégat, value objects, exceptions métier, interface du repository
    application/                use cases (interfaces), commandes, service, vues, gateways
    infrastructure/             repositories en mémoire, configuration Spring
      web/                      contrôleurs REST, DTO, gestion des erreurs
  shared/                       bus d'événements en mémoire
    web/                        authentification (jeton Bearer), format d'erreur commun
    contracts/                  événements d'intégration publiés par les contextes
src/test/java/...               tests unitaires et web
src/acceptance/                 tests d'acceptation Cucumber (features + steps)
doc/                            sujet (PDF et version texte), règles du domaine, conventions de tests
```

## Authentification

1. Créer un compte : `POST /players`.
2. Se connecter : `POST /sessions` renvoie un `token`.
3. Envoyer ce jeton sur toutes les autres routes : `Authorization: Bearer <token>`.

Sans jeton valide, l'API répond `401 NOT_AUTHENTICATED`. Seules `POST /players` et `POST /sessions` sont
publiques. Le jeton est opaque, n'expire pas et est perdu au redémarrage.

L'identité du joueur vient toujours du jeton, jamais du corps de la requête.

## Routes

| Méthode | Route | Rôle | Succès |
|---|---|---|---|
| `POST` | `/players` | Créer un compte | `201` + `Location`, `{playerId}` |
| `POST` | `/sessions` | Se connecter | `201`, `{token, playerId}` |
| `GET` | `/players/{playerId}` | Consulter son propre profil | `200`, `{playerId, username, email}` |
| `POST` | `/heroes` | Créer un profil de héros | `201` + `Location`, fiche du héros |
| `GET` | `/heroes` | Lister ses héros (du plus ancien au plus récent) | `200`, liste |
| `POST` | `/lobbies` | Ouvrir un lobby (on en devient l'hôte) | `201` + `Location`, `{lobbyId}` |
| `GET` | `/lobbies` | Lister les lobbys ouverts et non pleins | `200`, liste |
| `GET` | `/lobbies/{lobbyId}` | Détail d'un lobby (membres seulement) | `200` |
| `POST` | `/lobbies/{lobbyId}/players` | Rejoindre un lobby | `201` + `Location` |
| `PUT` | `/lobbies/{lobbyId}/players/{playerId}/hero` | Choisir son héros dans le lobby | `204` |
| `POST` | `/lobbies/{lobbyId}/lock` | Verrouiller le lobby (hôte) | `204` |

### Corps des requêtes

`POST /players`

```json
{ "username": "aria", "email": "aria@example.com", "password": "motdepasse" }
```

`POST /sessions`

```json
{ "email": "aria@example.com", "password": "motdepasse" }
```

`POST /heroes`

```json
{
  "name": "Thorin",
  "species": "DWARF",
  "heroClass": "WARRIOR",
  "abilities": {
    "strength": 15, "dexterity": 12, "constitution": 14,
    "intelligence": 8, "wisdom": 10, "charisma": 10
  }
}
```

`PUT /lobbies/{lobbyId}/players/{playerId}/hero` (`playerId` doit être le joueur authentifié, sinon `403`)

```json
{ "heroId": "28d92aab-0d13-43d4-a664-c5899ba9cbc5" }
```

### Réponses

Fiche du héros (`POST /heroes`) :

```json
{
  "id": "28d92aab-0d13-43d4-a664-c5899ba9cbc5",
  "playerId": "b9088d65-96ab-462b-bb00-77c9535753de",
  "name": "Thorin",
  "species": "DWARF",
  "heroClass": "WARRIOR",
  "level": 1,
  "experience": 0,
  "abilities": {
    "strength":     { "score": 16, "modifier": 3 },
    "dexterity":    { "score": 12, "modifier": 1 },
    "constitution": { "score": 16, "modifier": 3 },
    "intelligence": { "score": 8,  "modifier": -1 },
    "wisdom":       { "score": 10, "modifier": 0 },
    "charisma":     { "score": 10, "modifier": 0 }
  },
  "hitPoints": { "current": 15, "max": 15 },
  "weapon": { "id": "longsword", "name": "Épée longue" },
  "armor": { "id": "chain-mail", "name": "Armure de mailles" },
  "inventory": [
    { "id": "longsword", "name": "Épée longue" },
    { "id": "chain-mail", "name": "Armure de mailles" }
  ]
}
```

- Les scores incluent le bonus d'espèce (Nain : +2 Constitution, +1 Force).
- Un profil de héros est hors partie : `hitPoints.current` vaut `max`.
- `armor` vaut `null` pour une classe sans armure (Mage).

Liste des héros (`GET /heroes`) :

```json
[{ "id": "28d92aab-...", "name": "Thorin", "species": "DWARF", "heroClass": "WARRIOR", "level": 1 }]
```

Liste des lobbys ouverts (`GET /lobbies`) :

```json
[{ "lobbyId": "249f2f57-...", "hostId": "b9088d65-...", "playerCount": 1, "maxPlayers": 4 }]
```

Détail d'un lobby (`GET /lobbies/{lobbyId}`) ; `heroId` vaut `null` tant que le membre n'a pas choisi :

```json
{
  "lobbyId": "249f2f57-...",
  "hostId": "b9088d65-...",
  "status": "OPEN",
  "members": [{ "playerId": "b9088d65-...", "heroId": "28d92aab-..." }]
}
```

## Parcours complet avec curl

Avec l'API lancée (`mvn spring-boot:run`), dans un autre terminal. Les identifiants sont repris à la main
depuis les réponses.

```bash
API=http://localhost:8080

# 1. Créer un compte
curl -i -X POST $API/players -H 'Content-Type: application/json' \
  -d '{"username":"aria","email":"aria@example.com","password":"motdepasse"}'

# 2. Se connecter : noter le token et le playerId
curl -X POST $API/sessions -H 'Content-Type: application/json' \
  -d '{"email":"aria@example.com","password":"motdepasse"}'
TOKEN=<token>
PLAYER=<playerId>

# 3. Consulter son profil
curl $API/players/$PLAYER -H "Authorization: Bearer $TOKEN"

# 4. Créer un héros : noter son id
curl -X POST $API/heroes -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"name":"Thorin","species":"DWARF","heroClass":"WARRIOR",
       "abilities":{"strength":15,"dexterity":12,"constitution":14,"intelligence":8,"wisdom":10,"charisma":10}}'
HERO=<id>

# 5. Lister ses héros
curl $API/heroes -H "Authorization: Bearer $TOKEN"

# 6. Ouvrir un lobby : noter le lobbyId
curl -X POST $API/lobbies -H "Authorization: Bearer $TOKEN"
LOBBY=<lobbyId>

# 7. Lister les lobbys ouverts
curl $API/lobbies -H "Authorization: Bearer $TOKEN"

# 8. Choisir son héros dans le lobby
curl -i -X PUT $API/lobbies/$LOBBY/players/$PLAYER/hero -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d "{\"heroId\":\"$HERO\"}"

# 9. Verrouiller le lobby (hôte, tous les membres ont choisi un héros)
curl -i -X POST $API/lobbies/$LOBBY/lock -H "Authorization: Bearer $TOKEN"

# 10. Détail du lobby : "status": "LOCKED"
curl $API/lobbies/$LOBBY -H "Authorization: Bearer $TOKEN"
```

Un deuxième joueur (autre compte, autre jeton) rejoint un lobby avec :

```bash
curl -i -X POST $API/lobbies/$LOBBY/players -H "Authorization: Bearer $TOKEN2"
```

## Erreurs

Toutes les erreurs ont la même forme :

```json
{ "error": "LOBBY_NOT_OPEN", "description": "Le lobby n'est plus ouvert." }
```

| Statut | Sens |
|---|---|
| 400 | Requête mal formée ou format invalide |
| 401 | Non authentifié, ou identifiants refusés |
| 403 | Action interdite à ce joueur |
| 404 | Ressource introuvable |
| 409 | Conflit avec l'état actuel |
| 422 | Refus d'une règle du jeu |
| 500 | Erreur inattendue |

| Code | Statut | Cause |
|---|---|---|
| `INVALID_REQUEST` | 400 | Champ absent, JSON invalide, espèce / classe / caractéristique inconnue ou manquante |
| `INVALID_USERNAME` | 400 | Pseudonyme hors format |
| `INVALID_EMAIL` | 400 | Courriel hors format |
| `INVALID_PASSWORD` | 400 | Mot de passe de moins de 8 caractères |
| `NOT_AUTHENTICATED` | 401 | Jeton absent ou invalide |
| `INVALID_CREDENTIALS` | 401 | Connexion refusée (même message quelle que soit la cause) |
| `FORBIDDEN_ACTION` | 403 | Choisir le héros d'un autre joueur |
| `PROFILE_ACCESS_DENIED` | 403 | Consulter le profil d'un autre joueur |
| `PLAYER_NOT_IN_LOBBY` | 403 | Le joueur n'est pas membre du lobby |
| `NOT_LOBBY_HOST` | 403 | Seul l'hôte peut verrouiller |
| `NOT_FOUND` | 404 | Route inconnue |
| `LOBBY_NOT_FOUND` | 404 | Lobby inexistant |
| `HERO_NOT_FOUND` | 404 | Héros inconnu ou appartenant à un autre joueur |
| `METHOD_NOT_ALLOWED` | 405 | Méthode HTTP non permise sur la route |
| `UNSUPPORTED_MEDIA_TYPE` | 415 | Corps qui n'est pas en JSON |
| `USERNAME_ALREADY_USED` | 409 | Pseudonyme déjà pris |
| `EMAIL_ALREADY_USED` | 409 | Courriel déjà pris |
| `HERO_NAME_TAKEN` | 409 | Nom de héros déjà pris |
| `LOBBY_FULL` | 409 | Lobby plein (4 joueurs) |
| `LOBBY_NOT_OPEN` | 409 | Lobby verrouillé ou fermé |
| `PLAYER_ALREADY_IN_LOBBY_OR_GAME` | 409 | Le joueur est déjà dans un lobby |
| `INVALID_HERO_NAME` | 422 | Nom de héros hors format |
| `INVALID_ABILITY_SCORE` | 422 | Caractéristique hors de 3 à 18 |
| `INTERNAL_ERROR` | 500 | Erreur inattendue |

## Règles du domaine

### Joueur

- **Pseudonyme** : 3 à 30 caractères (lettres ASCII, chiffres, `_`), unique, insensible à la casse ; la
  casse saisie est conservée.
- **Courriel** : format `local@domaine.ext`, unique, insensible à la casse. La connexion se fait par
  courriel seulement.
- **Mot de passe** : au moins 8 caractères, stocké haché (BCrypt), jamais renvoyé.
- Un joueur ne consulte que son propre profil.

### Héros

- **Nom** : 2 à 30 caractères, des lettres séparées par une seule espace, unique dans tout le système
  (insensible à la casse). Les espaces au début et à la fin sont retirés.
- **Espèces** (codes en majuscules), avec leur bonus :

  | Code | Bonus |
  |---|---|
  | `HUMAN` | +1 à toutes les caractéristiques |
  | `ELF` | +2 Dextérité, +1 Intelligence |
  | `DWARF` | +2 Constitution, +1 Force |
  | `ORC` | +2 Force, +1 Constitution, −1 Intelligence |

- **Classes** (codes en majuscules) :

  | Code | PV de base | Magie max. | Arme de départ | Armure de départ |
  |---|---|---|---|---|
  | `WARRIOR` | 12 | 0 | Épée longue | Armure de mailles |
  | `RANGER` | 10 | 0 | Arc | Armure de cuir |
  | `MAGE` | 6 | 10 | Bâton | aucune |
  | `CLERIC` | 10 | 8 | Masse | Armure de mailles |

- **Caractéristiques** : `strength`, `dexterity`, `constitution`, `intelligence`, `wisdom`, `charisma`,
  toutes obligatoires. Valeur choisie de 3 à 18 ; le bonus d'espèce s'applique ensuite, avec un plafond de 20.
  Modificateur = ⌊(score − 10) / 2⌋.
- **PV max au niveau 1** = PV de base de la classe + modificateur de Constitution finale (minimum 1).
- Le niveau se déduit de l'expérience ; un héros commence au niveau 1 avec 0 XP.
- L'équipement de départ est équipé et rangé dans l'inventaire (capacité 10).

### Lobby

- 4 joueurs au maximum. Celui qui ouvre le lobby le rejoint et en est l'hôte.
- Un joueur n'est que dans un seul lobby à la fois.
- On ne rejoint qu'un lobby ouvert (`OPEN`) et non plein.
- Chaque membre choisit un de ses héros ; un nouveau choix remplace l'ancien.
- L'hôte verrouille le lobby (`LOCKED`) quand tous les membres ont choisi un héros : plus personne ne peut
  rejoindre ni changer de héros.
- Statuts : `OPEN`, `LOCKED`, `CLOSED`.

## Limites connues

- Stockage en mémoire (`HashMap`, non sûr en concurrence) : tout est perdu au redémarrage.
- Jetons de session sans expiration et sans déconnexion.
- Pas encore de route pour quitter un lobby ni lancer une partie ; la partie, les rencontres et le combat
  sont à venir.
- Verrouiller un lobby dont un membre n'a pas choisi de héros renvoie aujourd'hui `500` (exception pas
  encore associée à un code d'erreur).
