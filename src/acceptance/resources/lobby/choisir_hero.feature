Feature: Choisir un héros dans un lobby

  En tant que membre d’un lobby,
  Je veux choisir un de mes profils de héros,
  Afin de l’incarner dans la partie à venir.

  Critères d’acceptation
  • Un joueur a un seul profil de héros choisi : un nouveau choix remplace le précédent.
  • Un joueur ne peut choisir que ses propres héros, et seulement pour lui-même (membre du lobby).
  • Lorsque le lobby n’est pas ouvert, aucun joueur ne peut choisir un héros.

  Scenario: Un membre choisit son héros
    Given Un lobby ouvert existe
    And Le joueur est dans le lobby
    And Le joueur possède le profil de héros "Thorin"
    When Le joueur choisit le profil de héros "Thorin" dans le lobby
    Then Le joueur a dans le lobby :
      | selectedHero | Thorin |
    And Les autres services sont informés de "HeroChosenInLobby"

  Scenario: Un nouveau choix remplace le héros choisi précédemment
    Given Un lobby ouvert existe
    And Le joueur est dans le lobby avec le héros "Thorin" choisi
    And Le joueur possède le profil de héros "Borin"
    When Le joueur choisit le profil de héros "Borin" dans le lobby
    Then Le joueur a dans le lobby :
      | selectedHero | Borin |

  Scenario: Refus du héros d'un autre joueur
    Given Un lobby ouvert existe
    And Le joueur est dans le lobby
    And Un autre joueur possède le profil de héros "Edgar"
    When Le joueur choisit le profil de héros "Edgar" dans le lobby
    Then La demande est refusée car "HeroNotFound"

  Scenario: Refus d'un joueur qui n'est pas membre du lobby
    Given Un lobby ouvert existe
    And Le joueur possède le profil de héros "Thorin"
    When Le joueur choisit le profil de héros "Thorin" dans le lobby
    Then La demande est refusée car "PlayerNotInLobby"

  Scenario Outline: Refus du choix dans un lobby <status>
    Given Un joueur est dans un lobby <status>
    And Le joueur possède le profil de héros "Thorin"
    When Le joueur choisit le profil de héros "Thorin" dans le lobby
    Then La demande est refusée car "LobbyNotOpen"
    Examples:
      | status |
      | LOCKED |
      | CLOSED |
