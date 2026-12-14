Feature: Verrouiller un lobby

  En tant qu’hôte d’un lobby,
  Je veux verrouiller mon lobby,
  Afin de figer la composition de l’équipe avant le démarrage d’une partie.

  Critères d’acceptation
  • Seul l’hôte du lobby peut le verrouiller.
  • Le lobby doit être ouvert (`OPEN`) pour pouvoir être verrouillé.
  • Tous les membres présents dans le lobby doivent avoir sélectionné un héros.

  Scenario: L'hôte verrouille son lobby
    Given Le lobby suivant existe :
      | host | status |
      | aria | OPEN   |
    And Les joueurs suivants sont dans ce lobby :
      | player | selectedHero |
      | aria   | Thorin       |
      | borin  | Borin        |
    When Le joueur "aria" verrouille le lobby
    Then Le lobby est verrouillé
    And Les autres services sont informés de "LobbyLocked"

  Scenario: Refus du verrouillage par un joueur qui n'est pas l'hôte
    Given Le lobby suivant existe :
      | host | status |
      | aria | OPEN   |
    And Les joueurs suivants sont dans ce lobby :
      | player | selectedHero |
      | aria   | Thorin       |
      | borin  | Borin        |
    When Le joueur "borin" verrouille le lobby
    Then La demande est refusée car "NotLobbyHost"

  Scenario: Refus du verrouillage quand un membre n'a pas choisi de héros
    Given Le lobby suivant existe :
      | host | status |
      | aria | OPEN   |
    And Les joueurs suivants sont dans ce lobby :
      | player | selectedHero |
      | aria   | Thorin       |
      | borin  |              |
    When Le joueur "aria" verrouille le lobby
    Then La demande est refusée car "HeroNotChosen"

  Scenario Outline: Refus du verrouillage d'un lobby <status>
    Given Le lobby suivant existe :
      | host | status   |
      | aria | <status> |
    And Les joueurs suivants sont dans ce lobby :
      | player | selectedHero |
      | aria   | Thorin       |
    When Le joueur "aria" verrouille le lobby
    Then La demande est refusée car "LobbyNotOpen"
    Examples:
      | status |
      | LOCKED |
      | CLOSED |

  Scenario: Refus du verrouillage d'un lobby inexistant
    Given Un lobby inexistant
    When Le joueur "aria" verrouille le lobby
    Then La demande est refusée car "LobbyNotFound"
