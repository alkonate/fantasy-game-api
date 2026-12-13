Feature: Consultation du profil d'un joueur

  En tant que joueur,
  je veux consulter mon profil,
  afin de vérifier mon pseudonyme et mon courriel.

  Critères d'acceptation
  Un joueur connecté voit son pseudonyme et son courriel.
  Le mot de passe n'est jamais renvoyé.
  Un joueur ne peut consulter que son propre profil.

  Background:
    Given Les joueurs existent avec:
      | username | email            |
      | Aria     | aria@example.com |
      | Bob      | bob@example.com  |

  Scenario: Consultation de son propre profil
    When Le joueur "Aria" consulte son profil
    Then Le profil affiché est :
      | username | email            |
      | Aria     | aria@example.com |
    And Le mot de passe n'est pas renvoyé

  Scenario: Refus de consulter le profil d'un autre joueur
    When Le joueur "Bob" consulte le profil du joueur "Aria"
    Then La demande est refusée car "ProfileAccessDenied"
