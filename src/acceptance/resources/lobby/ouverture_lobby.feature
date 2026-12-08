Feature: Ouverture d'un lobby

  En tant que Joueur,
  Je veux ouvrir un lobby,
  Afin de rassembler des joueurs pour une aventure.

  Scenario: Ouverture d'un lobby
    When Le joueur demande l'ouverture d'un lobby
    Then Le lobby est ouvert
    And Le joueur est l'hôte et le seul joueur du lobby
    And Les autres services sont informés de "LobbyOpen"

  Scenario Outline: Joueur dans un lobby non fermé
    Given Un joueur est dans un lobby <status>
    When Le joueur demande l'ouverture d'un lobby
    Then La demande est refusée car "PlayerInLobbyOrMatch"
    Examples:
      | status |
      | OPEN   |
      | LOCKED |

  Scenario: Joueur dans une partie en cours
    Given Le joueur est dans une partie
    When Le joueur demande l'ouverture d'un lobby
    Then La demande est refusée car "PlayerInLobbyOrMatch"