Feature: Création du profil d'un héros

  En tant que Joueur,
  Je veux créer le profil d'un héros
  Afin de le sélectionner dans un lobby et partir à l’aventure.

  Critères d’acceptation
  •Le nom, l’espèce, la classe et les six caractéristiques (Force, Dextérité, Constitution, Intelligence, Sagesse, Charisme) sont obligatoires.
  •Le nom contient de 2 à 30 caractères, uniquement des lettres et des espaces, et ne commence ni ne se termine par un espace : « Jean Pierre » est accepté, « Mage123 » et « Thorin! » sont refusés.
  •Les lettres accentuées sont acceptées : « Éowyn » est un nom valide.
  •Le nom est unique dans tout le jeu, même entre deux joueurs différents. Les majuscules ne comptent pas : « thorin » est refusé si « Thorin » existe.
  •L’espèce est Humain, Elfe, Nain ou Orc. La classe est Guerrier ou Rôdeur.
  •Le joueur attribue à chaque caractéristique une valeur de 3 à 18. Le total des six valeurs n’est pas limité.
  •Les bonus et pénalités de l’espèce s’ajoutent ensuite aux valeurs choisies : un Nain qui choisit 14 en Constitution obtient 16.
  •Une caractéristique ne dépasse jamais 20. La pénalité de l’Orc peut la faire descendre à 2 en Intelligence.
  •Chaque caractéristique a un modificateur : (valeur − 10) / 2, arrondi vers le bas. Une valeur de 16 donne +3, 9 donne −1 et 3 donne −4.
  •Le héros commence au niveau 1, avec 0 point d’expérience.
  •Ses points de vie maximum sont les points de vie de base de sa classe plus son modificateur de Constitution, sans jamais descendre sous 1. Le modificateur est calculé après le bonus d’espèce. Un Guerrier (12 de base) avec 16 en Constitution a 15 points de vie.
  •Il reçoit l’équipement initial de sa classe, déjà équipé et rangé dans son inventaire : épée longue et armure de mailles pour le Guerrier, arc et armure de cuir pour le Rôdeur.
  •Le héros appartient au joueur qui l’a créé. Un joueur peut créer autant de héros qu’il le veut.
  •Une création refusée dit clairement pourquoi, et aucun héros n’est créé.

  Scenario: Création réussie du profil d'un héros
    When Le joueur crée le profil d'un héros avec :
      | name       | Thorin                                                                             |
      | species    | DWARF                                                                              |
      | heroClass  | WARRIOR                                                                            |
      | abilities  | STRENGTH 15, DEXTERITY 12, CONSTITUTION 14, INTELLIGENCE 8, WISDOM 10, CHARISMA 10 |
    Then Le profil du héros est créé pour le joueur
    And Le profil du héros est enregistré avec:
      | name       | Thorin                                                                             |
      | species    | DWARF                                                                              |
      | heroClass  | WARRIOR                                                                            |
      | level      | 1                                                                                  |
      | experience | 0                                                                                  |
      | abilities  | STRENGTH 16, DEXTERITY 12, CONSTITUTION 16, INTELLIGENCE 8, WISDOM 10, CHARISMA 10 |
      | modifiers  | STRENGTH +3, DEXTERITY +1, CONSTITUTION +3, INTELLIGENCE -1, WISDOM 0, CHARISMA 0  |
      | maxHp      | 15                                                                                 |
      | weapon     | LONGSWORD                                                                          |
      | armor      | CHAIN_MAIL                                                                         |
      | inventory  | LONGSWORD, CHAIN_MAIL                                                              |
    And Les autres services sont informés de "HeroProfileCreated"

  Scenario: Création de plusieurs profils de héros par le même joueur
    Given Le joueur possède déjà un profil de héros nommé "Thorin"
    When Le joueur crée un profil de héros nommé "Jean Pierre"
    Then Les autres services sont informés de "HeroProfileCreated"

  Scenario: Refus d'un nom de héros déjà utilisé par le même joueur
    Given Le joueur possède déjà un profil de héros nommé "Thorin"
    When Le joueur crée un profil de héros nommé "Thorin"
    Then La demande est refusée car "HeroNameExists"

  Scenario: Refus d'un nom de héros déjà utilisé par un autre joueur
    Given Un autre joueur possède déjà un profil de héros nommé "Thorin"
    When Le joueur crée un profil de héros nommé "Thorin"
    Then La demande est refusée car "HeroNameExists"