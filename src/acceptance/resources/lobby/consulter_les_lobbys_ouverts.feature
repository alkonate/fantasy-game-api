Feature: Consulter les lobbys ouverts

  En tant que Joueur,
  Je veux voir la liste des lobbys ouverts,
  Afin de choisir un lobby à rejoindre.

  Critères d’acceptation
  • La liste montre les lobbys ouverts qui ont encore de la place, avec l’identifiant du joueur hôte et le nombre de joueurs sur 4.
  • Un lobby plein, verrouillé (lancement de la partie en cours) ou fermé n’apparaît pas dans la liste.

  Scenario: Seuls les lobbys ouverts ayant encore de la place sont listés
    Given Les lobbys suivants existent :
      | host  | status | playerCount |
      | aria  | OPEN   | 2           |
      | borin | OPEN   | 4           |
      | cael  | LOCKED | 2           |
      | dara  | CLOSED | 1           |
    When Le joueur liste les lobbys ouverts
    Then La liste des lobbys retournée est :
      | host | playerCount | maxPlayers |
      | aria | 2           | 4          |

  Scenario: Aucun lobby ouvert à consulter
    Given Les lobbys suivants existent :
      | host | status | playerCount |
      | cael | LOCKED | 2           |
    When Le joueur liste les lobbys ouverts
    Then La liste des lobbys retournée est vide
