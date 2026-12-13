Feature: Connexion d'un joueur

  En tant que joueur inscrit,
  Je veux me connecter à mon compte,
  Afin d' accéder à mon profil et de participer aux parties.

  Critères d'acceptation
  Identifiant requis : la connexion se fait uniquement avec le courriel et le mot de passe (pas le pseudonyme).
  Insensibilité à la casse : le courriel est reconnu indépendamment des majuscules/minuscules.
  Sécurité des erreurs : un message de refus identique est renvoyé que le courriel soit inconnu
  ou le mot de passe erroné (sans révéler l'existence d'un compte).

  Background:
    Given Un joueur existe avec :
      | username | email            | password   |
      | Aria     | aria@example.com | secret123! |

  Scenario: Connexion réussie avec le courriel
    When Le joueur tente de se connecter avec :
      | email            | password   |
      | aria@example.com | secret123! |
    Then Le joueur "Aria" est connecté

  Scenario: Refus de connexion avec un mot de passe invalide
    When Le joueur tente de se connecter avec :
      | email            | password     |
      | aria@example.com | wrongPass99! |
    Then La connexion échoue avec l'erreur d'identifiants invalides

  Scenario: Refus de connexion avec un courriel inconnu
    When Le joueur tente de se connecter avec :
      | email               | password   |
      | inconnu@example.com | secret123! |
    Then La connexion échoue avec l'erreur d'identifiants invalides