Feature: Rejoindre un lobby

  En tant que Joueur,
  Je veux rejoindre un lobby,
  Afin de jouer une partie avec d'autres joueurs.

  Scenario: Rejoindre un lobby ouvert
    Given Un lobby ouvert existe
    When Le joueur demande à rejoindre ce lobby
    Then Le joueur fait partie des joueurs du lobby
    And Les autres services sont informés de "PlayerJoinedLobby"

  Scenario Outline: Le lobby non ouvert
    Given Un joueur est dans un lobby <status>
    When Le joueur demande à rejoindre ce lobby
    Then La demande est refusée car "LobbyNotOpen"
    Examples:
      | status |
      | CLOSED |
      | LOCKED |

  Scenario: Le lobby est plein
    Given Un lobby ouvert avec 4 joueurs existe
    When Le joueur demande à rejoindre ce lobby
    Then La demande est refusée car "LobbyFull"

  Scenario: Le joueur est déjà en Partie
    Given Un lobby ouvert existe
    And Le joueur est dans une partie
    When Le joueur demande à rejoindre ce lobby
    Then La demande est refusée car "PlayerInLobbyOrMatch"

  Scenario: Le lobby n'existe pas
    Given Un lobby inexistant
    When Le joueur demande à rejoindre ce lobby
    Then La demande est refusée car "LobbyNotFound"