Feature: Consulter les détails d'un lobby

  En tant que membre d'un lobby,
  Je veux consulter le détail du lobby,
  Afin de connaître la composition de l'équipe.

  Critères d’acceptation
  • Le détail d’un lobby montre son identifiant, l’hôte, l’état, et pour chaque membre son identifiant de joueur et l’identifiant du héros sélectionné, s’il y en a un.
  • Aucune information liée au profil du joueur ou aux caractéristiques du héros n'est exposée par le lobby.
  • Le joueur doit être membre du lobby pour en consulter le détail.

  Scenario: Consultation du détail d'un lobby par un de ses membres
    Given Le lobby suivant existe :
      | host | status |
      | aria | OPEN   |
    And Les joueurs suivants sont dans ce lobby :
      | player | selectedHero |
      | aria   | Thorin       |
      | borin  |              |
    When Le joueur "borin" consulte le détail du lobby
    Then Le détail du lobby retourné est :
      | host | status |
      | aria | OPEN   |
    And Les membres du lobby retournés sont :
      | player | selectedHero |
      | aria   | Thorin       |
      | borin  |              |

  Scenario: Refus du détail d'un lobby dont le joueur n'est pas membre
    Given Le lobby suivant existe :
      | host | status |
      | aria | OPEN   |
    When Le joueur "cael" consulte le détail du lobby
    Then La demande est refusée car "PlayerNotInLobby"

  Scenario: Refus du détail d'un lobby inexistant
    Given Un lobby inexistant
    When Le joueur "aria" consulte le détail du lobby
    Then La demande est refusée car "LobbyNotFound"
