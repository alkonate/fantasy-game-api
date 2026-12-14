# API RPG fantasy au tour par tour (projet de session 420-310-MV)

Le sujet complet est dans `doc/Projet_de_session_API_RPG_A26.pdf`. Il fait foi. Pour le consulter, chercher
dans sa version texte `doc/sujet.txt` (générée par `pdftotext -layout`) plutôt que de lire le PDF ; la
régénérer si le PDF change. Les clarifications du
client font partie du besoin. Ne jamais inventer une règle du domaine : si le document est ambigu,
noter la question dans la section « Questions ouvertes » et demander.

Principe directeur : le serveur est la source de vérité. L'API exprime des actions du jeu
(« Thorin attaque l'Orc »), jamais une modification directe de l'état (« les PV de l'Orc valent 4 »).
Stockage en mémoire seulement (aucune base de données dans cette version).

## Commandes
Java 21, Maven (pas de wrapper dans le dépôt). API REST avec Spring Boot 3.
- `mvn spring-boot:run` : lance l'API (port 8080).
- `mvn test` : tests unitaires seulement (`src/test`).
- `mvn verify` : tests unitaires + tests d'acceptation Cucumber (classes `*AcceptanceTest`, via failsafe).
- Un seul contexte : `mvn verify -Dit.test=HeroProfileAcceptanceTest` (unitaires : `mvn test -Dtest=NameTest`).
- Tests unitaires et web d'un seul module : `mvn test -Dtest=HeroUnitTestSuite` (aussi `LobbyUnitTestSuite`,
  `PlayerUnitTestSuite`, `SharedUnitTestSuite`). Suites JUnit `@SelectPackages`, moteur Jupiter seulement ; le nom
  ne finit pas par `Test`, donc surefire ne les lance pas en plus dans `mvn test` (pas de double exécution).
- `src/acceptance/java` et `src/acceptance/resources` sont ajoutés aux sources de test par
  `build-helper-maven-plugin`. Ils sont donc compilés aussi par `mvn test` : un code d'acceptance qui ne
  compile pas bloque les tests unitaires.

## Structure
```
src/main/java/com/example/fantasygame/api/
  module/<contexte>/            hero, lobby, ...
    model/                      agrégat, interface du repository
      exception/                exceptions métier
      valueobject/              value objects et enums du domaine
    application/                <Action>UseCase (interface), <Action>Command (record), <Contexte>Service, gateways
    infrastructure/             adapters en mémoire (InMemory<Agrégat>Repository), <Contexte>Configuration (câblage Spring)
      web/                      contrôleurs REST, DTO de requête / réponse, <Contexte>ExceptionHandler
  shared/                       InMemoryEventBus, SharedConfiguration
    web/                        authentification (jeton Bearer), format d'erreur commun, GlobalExceptionHandler
    contracts/                  IntegrationEvent, IntegrationEventBus
      <contexte>/               événements d'intégration publiés par ce contexte
src/test/java/...               tests unitaires, même arborescence que main
src/acceptance/
  resources/<contexte>/...      fichiers .feature (Gherkin en français)
  java/.../module/<contexte>/
    <Contexte>AcceptanceTest    runner @Suite (sélectionne les features et le glue du contexte)
    context/                    état partagé d'un scénario (prepare / execute), câblage du service avec les faux
    helper/                     fixtures (valeurs par défaut, commandes), parser de DataTable, assertions
    step/                       steps Cucumber Given / When / Then + hook de nettoyage
    infrastructure/             faux : TestInMemoryEventBus, TestInMemory<Agrégat>Repository
```

## Décisions d'architecture (DDD)
- Un contexte borné par domaine : joueur, héros (profil du héros), lobby, partie, combat. Un contexte
  séparé ne se justifie que s'il a ses propres règles, son propre cycle de vie ou son propre processus.
  Une copie locale qui ne contient qu'un identifiant est un signe de découpage trop fin.
- Les agrégats se référencent entre eux par identifiant. Un agrégat ne vérifie que ses propres invariants.
  Les vérifications externes (ex. le héros appartient au joueur) sont faites dans le use case, via une
  **gateway** définie par le contexte qui en a besoin. Pas de copie locale alimentée par événements
  pour savoir si une entité existe.
- Décision d'équipe : le `playerId` reçu est fait confiance (identité authentifiée) ; aucun use case ne
  vérifie que le joueur existe (pas de `PlayerGateway`, pas d'erreur « joueur inconnu »).
- Un use case ne contient aucune règle du jeu : il charge, vérifie le externe, appelle le domaine,
  sauvegarde, publie les événements.
- La commande est un DTO de types simples (String, Integer, UUID, Map). Le use case convertit en
  value objects (`Species.from`, `HeroClass.from`, `Abilities.chosenFromNames`, `new Name(...)`).
- `playerId` vient de l'identité authentifiée (jeton), jamais du corps de la requête.
- Les événements d'intégration ne portent que l'identité de l'agrégat (notification, pas de copie du contenu).
  Ils gardent des `UUID` et des `String`, jamais les types du domaine.

## Modèle du héros (valeurs importantes)
- `HeroProfile` : identité `HeroProfileId`, `PlayerId`, `Name`, `HeroSpecies`, `HeroClass`, `Abilities`,
  `Experience`, `HitPoints`. Constructeur privé, création par `HeroProfile.create(...)`.
- `Abilities` est un `Set<Ability>` ; `Ability(AbilityType type, int score)`. Valeurs choisies : 3 à 18 ;
  le bonus d'espèce s'applique ensuite ; plafond de 20. Modificateur = `Math.floorDiv(score - 10, 2)`
  (jamais la division entière de Java).
- PV max au niveau 1 = PV de base de la classe + modificateur de la Constitution **finale**, minimum 1.
- Le niveau se déduit de l'XP (`Experience.level()`), il n'est pas stocké séparément.
- Le nom est unique dans tout le système, insensible à la casse (`Name.equals`, comme `Username`), la casse
  saisie est conservée : vérifié dans le use case, pas dans `Name`.
- Le trim du nom se fait à l'entrée : le use case appelle `Name.fromInput(...)` (`strip()` puis règles strictes) ; le constructeur `Name` reste strict.
- `HeroProfile` est le profil du héros, pas un héros vivant : pas de PV actuels (ils appartiendront à la
  partie / au combat).
- Équipement initial de la classe équipé (`equippedWeapon`, `equippedArmor`) et rangé dans l'`Inventory`
  (value object du héros, capacité 10, chaque exemplaire compte). Pas d'armure = `Optional.empty()`
  (`HeroClass.startingArmor()`, `HeroProfile.equippedArmor()`), pas de `ArmorType.NONE` : « sans armure » n'est
  pas un objet. Le Mage ne porte que son bâton. La règle « sans armure = 10 + mod. Dex » ira dans le calcul de CA. `WeaponType` et `ArmorType` implémentent `Item`.
- Classes : Guerrier, Rôdeur, Mage, Clerc (le sujet fait foi, même si les critères n'en citent que deux).
- `HeroSpecies` et `HeroClass` sont des enums qui portent leurs règles (bonus, PV de base, magie, équipement).

## Conventions de tests unitaires
- Noms en anglais : `shouldX_whenY`.
- Pas de tests unitaires des services (`XxxServiceTest`) : les scénarios Cucumber testent déjà les use cases.
- Un comportement par test. Un `@ParameterizedTest` ne regroupe que des cas d'une même règle.
- Chaque règle se teste sur le value object qui la porte (`NameTest`, `AbilityTest`, `ExperienceTest`...).
  `HeroProfileTest` ne teste que l'assemblage.
- Tester les valeurs limites (2 / 30 / 31 caractères, 299 / 300 XP, 18 + bonus contre le plafond de 20).
- Dès qu'il y aura des dés (combat), ils seront injectés pour pouvoir fixer un d20 à 1 ou 20, des
  dégâts précis, un soin précis. Pas de dés dans le code actuel.

## Conventions des tests d'acceptation (Cucumber)
- Un runner et un glue séparés par contexte. Les mêmes phrases peuvent exister dans deux contextes.
- Pas de classe DSL (décision d'équipe) : les steps lisent la DataTable (parser de `helper/`), construisent
  la commande ou l'agrégat avec les fixtures de `helper/` et passent par le contexte Cucumber.
- Le `Given` prépare l'état via le repository, jamais via le use case (pas d'événement, pas de dépendance au comportement testé).
- Seul le `When` appelle le use case, via `ctx.execute(...)` qui intercepte l'exception et la range dans le contexte.
- Un seul `Then` avec un tableau clé/valeur pour décrire un résultat. Les clés reprennent les noms du code
  (`name`, `maxHp`...), les valeurs reprennent les codes du domaine (`HUMAN`, `WARRIOR`).
- On ne montre dans un scénario que ce qui est pertinent ; le reste est caché dans des valeurs par défaut des fixtures.
- Les règles de détail (validation de format, tableaux espèce / classe, plafond) restent en test unitaire.
  En acceptance, un seul scénario de donnée invalide pour prouver le câblage.
- Un seul contexte Cucumber par scénario (PicoContainer) ; le service et les steps partagent les mêmes instances de faux.
- Titres de scénarios : un résultat ou un refus avec sa cause (« Refus d'un nom de héros déjà utilisé »).
- Un scénario écrit mais pas encore implémenté est tagué `@todo` ; le runner l'exclut (`not @todo`).

## Règles du joueur (clarifications du client)
- Pseudonyme (`Username`) : 3 à 30 caractères, lettres ASCII, chiffres et `_` ; insensible à la casse
  (« aria » = « aRia »), la casse saisie est conservée pour l'affichage. Unique dans le système (use case).
- Courriel (`Email`) : format simple `local@domaine.ext` (un seul `@`, aucun espace, un point dans le domaine) ;
  insensible à la casse. Unique dans le système (use case).
- Mot de passe en clair (`PlainPassword`) : au moins 8 caractères. Ni `PlainPassword` ni `HashedPassword`
  n'affichent leur valeur dans `toString`.
- Erreurs de format : `InvalidUsernameException`, `InvalidEmailException`, `InvalidPasswordException`
  (sous-classes de `PlayerValidationException`), testées en unitaire seulement (pas de scénario Cucumber).
- `PasswordHasher` est un port du domaine (`player/model`), implémenté hors du domaine.
- `Player.restore(...)` reconstruit un joueur stocké sans règle de création.
- Connexion : par courriel seulement (pas le pseudonyme), insensible à la casse. Tout échec (courriel
  inconnu ou mal formé, mauvais mot de passe ou mot de passe mal formé) lève la même
  `InvalidCredentialsException` (message générique). La vérification du mot de passe est faite par
  `Player.authenticate(PlainPassword, PasswordHasher)`. `login` retourne le `PlayerId`.

## Règles du lobby (sujet + clarifications du client)
- Un lobby accueille au maximum 4 joueurs (sujet).
- Le joueur qui ouvre le lobby le rejoint automatiquement et en est l'hôte (`host`).
- Un joueur n'est que dans un seul lobby à la fois.
- La partie est lançable avec au minimum 1 joueur (l'hôte), et seulement si tous les joueurs ont choisi leur héros.
- Le lobby est fermé après le lancement de la partie : on ne peut plus le rejoindre.
- Quand l'hôte quitte le lobby, le lobby est fermé.
- On ne peut rejoindre qu'un lobby ouvert (refus distincts pour verrouillé et fermé).

## Verrouiller le lobby, puis lancer une partie
- Verrouiller est une action de l'hôte (`verrouiller_lobby.feature`) : seul l'hôte (`NotLobbyHostException`),
  lobby `OPEN` (`LobbyNotOpenException`), chaque membre a choisi un héros (`HeroNotChosenException`). Le lobby
  passe à **verrouillé** (`LOCKED`) : plus personne ne peut rejoindre ni changer de héros. Événement `LobbyLockedEvent(lobbyId)`.
- Lancer la partie (à venir) traverse deux contextes (lobby, partie) : le contexte partie crée la partie avec les
  joueurs et leurs héros ; succès : le lobby passe à **fermé** ; échec : compensation, le lobby revient à **ouvert**.
  Il n'y a donc pas de scénario « le lobby se ferme quand la partie est lancée » : la fermeture est une étape
  du lancement. `LobbyStatus` : `OPEN`, `LOCKED`, `CLOSED`.

## Couche web (Spring Boot)
- Spring reste dans `infrastructure` : aucune annotation Spring dans `model` ni `application`. Chaque contexte a une
  `@Configuration` qui crée ses services avec `new`. Les contrôleurs reçoivent les interfaces `<Action>UseCase`.
- Routes (seulement les use cases existants) : `POST /players` (J1), `POST /sessions` (J2), `GET /players/{playerId}` (J3),
  `POST /lobbies` (L1), `GET /lobbies` et `GET /lobbies/{lobbyId}` (L2), `POST /lobbies/{lobbyId}/players` (L3),
  `PUT /lobbies/{lobbyId}/players/{playerId}/hero` (L5, 403 `FORBIDDEN_ACTION` si `playerId` n'est pas le joueur authentifié),
  `POST /lobbies/{lobbyId}/lock` (verrouiller, 204 ; action, pas de modification du statut par le client),
  `POST /heroes` (201 + fiche du héros), `GET /heroes` (héros du joueur authentifié, du plus ancien au plus récent).
- Fiche du héros : `CreateHeroProfileUseCase` renvoie `HeroProfileSheet` (codes du domaine) ; `HeroSheetResponse` la
  traduit : clés de caractéristiques en minuscules avec `score` et `modifier`, `hitPoints.current` = `max` (un profil est
  hors partie), objets `{id, name}` (`CHAIN_MAIL` → `chain-mail`, nom français du sujet, `ItemResponse`), `armor` null sans armure.
  Corps de `POST /heroes` : `{name, species, heroClass, abilities: {strength, ...}}`.
- Codes du héros : 400 `INVALID_REQUEST` (champ absent, espèce / classe / caractéristique inconnue ou manquante),
  409 `HERO_NAME_TAKEN`, 422 `INVALID_HERO_NAME`, 422 `INVALID_ABILITY_SCORE` (`InvalidAbilityScoreException`,
  sous-classe de `InvalidAbilityException` levée seulement pour un score hors de 3 à 18). Les espaces autour du nom
  sont retirés (décision : pas de refus). Verrouillage : 403 `NOT_LOBBY_HOST`, 404 `LOBBY_NOT_FOUND`, 409 `LOBBY_NOT_OPEN` ;
  `HeroNotChosenException` n'est pas mappée (500).
- Authentification : toutes les routes sauf `POST /players` et `POST /sessions` exigent `Authorization: Bearer <jeton>`,
  sinon 401 `NOT_AUTHENTICATED`. `POST /sessions` renvoie un jeton opaque (`SessionRegistry` en mémoire) ;
  `AuthenticationInterceptor` le résout et injecte `AuthenticatedPlayer` dans les contrôleurs. La session appartient à
  la couche web, pas au domaine (`login` retourne seulement le `PlayerId`).
- Erreurs : toujours `{"error": "CODE", "description": "..."}` (`ApiError`). 400 requête mal formée ou format invalide,
  401 non authentifié ou identifiants refusés, 403 interdit, 404 introuvable, 409 conflit d'état, 422 refus d'une règle.
  Chaque contexte mappe ses exceptions dans son `<Contexte>ExceptionHandler` (`@Order(1)`) ; `GlobalExceptionHandler`
  (dernier) gère l'authentification, les erreurs du framework et l'inattendu (500). Un champ absent dans le corps est
  refusé par le constructeur du DTO de requête (400 `INVALID_REQUEST`).
- Tests web : `@SpringBootTest` + MockMvc sur le vrai câblage (`<Contrôleur>Test`), état préparé par l'API
  (`ApiTestClient`) ; le contexte Spring est partagé, chaque test crée des joueurs uniques.
- Failsafe teste `target/classes` (le jar est repackagé par Spring Boot).

## Questions ouvertes (à confirmer avec le client)
- Double espace dans un nom (« Jean  Pierre ») : permis ?
- XP au-delà du niveau 5 : plafonnée ou seulement le niveau ?
- Que survit à la fin d'une partie (niveau, XP, inventaire) ?
- Session : durée de vie du jeton ? déconnexion ? (aujourd'hui : jeton sans expiration, perdu au redémarrage.)
- Lancer une partie : qu'est-ce qui peut faire échouer la création de la partie (et donc déclencher la
  compensation de la saga) ? Un héros supprimé entre-temps ?
- Liste des lobbys ouverts : dans quel ordre (plus ancien d'abord ?) ? Pour l'instant non spécifié.
- Restrictions d'équipement : les « armes de mêlée » du Guerrier incluent-elles le bâton et la dague ?

## État d'avancement
- Fait : contexte héros (création du profil : nominal avec équipement et inventaire, plusieurs profils
  pour le même joueur, nom déjà utilisé par le même joueur ou par un autre). La casse du nom et les erreurs
  de format sont testées en unitaire.
- Fait : contexte lobby (ouverture du lobby : nominal avec événement `LobbyOpenEvent`,
  joueur déjà dans un lobby).
- Fait (branche `feat/join_lobby`) : rejoindre un lobby (nominal avec événement `PlayerJoinedLobbyEvent`,
  lobby plein, lobby verrouillé, lobby fermé, lobby inexistant, joueur déjà dans un lobby).
  `Lobby` porte un `LobbyStatus` ; `Lobby.restore(...)` reconstruit un lobby stocké
  sans vérifier de règle (utilisé par les Given). Le lancement de la partie n'existe pas encore.
- Fait : contexte joueur (`module/player`, création du compte : `creation_compte_joueur.feature`,
  scénarios nominal avec événement `PlayerCreatedEvent` et mot de passe haché via `PasswordHasher`,
  pseudonyme déjà utilisé (insensible à la casse), courriel déjà utilisé).
  `Guest` crée le `Player` ; `PlayerService` implémente `CreatePlayerAccountUseCase`.
- Fait (branche `player/feat/login`) : connexion du joueur (`connexion_joueur.feature` : courriel,
  mauvais mot de passe, courriel inconnu) ; `PlayerService` implémente `LoginPlayerUseCase`.
- Fait (branche `player/feat/view-profile`) : consultation du profil (`consultation_profil_joueur.feature` :
  son propre profil, refus du profil d'un autre joueur). `ViewPlayerProfileCommand(requesterId, playerId)` ;
  `ProfileAccessDeniedException` levée avant le chargement (ne révèle pas si l'autre joueur existe) ;
  `PlayerProfileView` n'a aucun champ mot de passe.
- Fait (branche `hero/feat/list_hero`) : liste des profils de héros (`consulter_liste_heros_profile.feature` :
  ses héros du plus ancien au plus récent, liste vide, refus des héros d'un autre joueur avec
  `HeroListAccessDeniedException`). `HeroProfile` porte `createdAt` (`Clock` injectée dans le service) ;
  `HeroProfile.restore(...)` pour les Given.
- Fait (branche `lobby/feat/list_lobbies`) : liste des lobbys ouverts (`consulter_les_lobbys_ouverts.feature` :
  seuls les lobbys `OPEN` non pleins, liste vide). `Lobby.isJoinable()` ; `LobbyService` implémente
  `ListOpenLobbiesUseCase.listOpen()` (sans commande) ; vue `LobbySummary(lobbyId, hostId, playerCount, maxPlayers)`.
- Fait (branche `lobby/feat/choose_hero`) : choisir un héros dans le lobby (`choisir_hero.feature` : nominal avec
  événement `HeroChosenInLobbyEvent(lobbyId, playerId)`, nouveau choix qui remplace l'ancien, héros d'un autre joueur
  (`HeroNotFoundException` : inconnu ou pas à lui, même refus), joueur non membre (`PlayerNotInLobbyException`),
  lobby `LOCKED` / `CLOSED` (`LobbyNotOpenException`)). `Lobby.chooseHero(PlayerId, HeroId)` ; la propriété du héros
  est vérifiée par le use case via `HeroGateway` (adapter `HeroProfileGateway` sur le `HeroRepository` du contexte héros).
- Fait (branche `lobby/feat/get_lobby`) : détail d'un lobby (`consulter_details_lobby.feature` : un membre consulte,
  refus d'un non-membre `PlayerNotInLobbyException`, lobby inexistant). `LobbyService` implémente
  `ViewLobbyDetailsUseCase.viewDetails(ViewLobbyDetailsCommand(lobbyId, requesterId))` ; vue
  `LobbyDetails(lobbyId, hostId, status, members)` avec `Member(playerId, heroId)` (`heroId` null si aucun choix),
  identifiants seulement. Ordre des membres non spécifié.
- Fait (branche `lobby/feat/lock_lobby`) : verrouiller le lobby (`Lobby.lock(PlayerId)`, `LockLobbyUseCase`,
  `LockLobbyCommand(lobbyId, playerId)`).
- À faire : lancer la partie, puis partie, rencontres, combat.
