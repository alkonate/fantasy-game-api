Feature: Ouverture d'un lobby

  En tant que Joueur,
  Je veux ouvrir un lobby,
  Afin de rassembler des joueurs pour une aventure.

  Scenario: Ouverture d'un lobby
    When J'ouvre un lobby
    Then Le lobby est ouvert
    And Je suis l'hôte et le seul joueur du lobby
    And Un événement "LobbyOpened" est publié

  # Client : un joueur ne peut être que dans un seul lobby à la fois
  Scenario: Refus d'ouverture pour un joueur déjà dans un lobby ouvert
    Given Je suis déjà dans un lobby ouvert
    When J'ouvre un lobby
    Then Le lobby n'est pas ouvert
    And Une erreur de joueur déjà dans un lobby est levée
    And Aucun événement n'est publié