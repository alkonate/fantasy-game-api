Feature: Création d'un compte joueur

  En tant que visiteur,
  je veux créer un compte joueur,
  afin de créer mes héros et rejoindre des lobbys.

  Scenario: Création d'un compte joueur
    When Un visiteur demande à créer un compte joueur avec :
      | username | email            | password   |
      | Aria     | aria@example.com | secret123! |
    Then Le compte joueur est créé avec :
      | username | email            |
      | Aria     | aria@example.com |
    And Le mot de passe est protégé
    And Les autres services sont informés de "PlayerCreated"

  Scenario: Unicité du pseudonyme
    Given Un compte joueur avec le pseudonyme "Aria" existe
    When Un visiteur demande à créer un compte joueur avec le pseudonyme "aria"
    Then La demande est refusée car "UsernameAlreadyExists"

  Scenario: Unicité du courriel
    Given Un compte joueur avec le courriel "aria@example.com" existe
    When Un visiteur demande à créer un compte joueur avec le courriel "aria@example.com"
    Then La demande est refusée car "EmailAlreadyExists"

  Scenario: Refus d'un pseudonyme déjà utilisé, signalé avant le courriel déjà utilisé
    Given Un compte joueur avec le pseudonyme "Aria" existe
    And Un compte joueur avec le courriel "bob@example.com" existe
    When Un visiteur demande à créer un compte joueur avec :
      | username | email           | password   |
      | Aria     | bob@example.com | secret123! |
    Then La demande est refusée car "UsernameAlreadyExists"
