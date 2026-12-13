Feature: Consulter ses profils de héros

  En tant que Joueur,
  Je veux voir la liste de mes profils de héros,
  Afin de choisir lequel sélectionner dans un lobby.

  Critères d’acceptation
  •Chaque héros est présenté par son nom, son espèce, sa classe et son niveau.
  •Les héros sont listés du plus ancien au plus récent.
  •Un joueur ne peut consulter que ses propres héros.
  •Un joueur sans héros obtient une liste vide.

  Scenario: Consultation de ses profils de héros, du plus ancien au plus récent
    Given Le joueur possède les profils de héros :
      | name   | species | heroClass | experience | createdAt            |
      | Lyra   | HUMAN   | RANGER    | 0          | 2026-01-05T10:00:00Z |
      | Thorin | DWARF   | WARRIOR   | 0          | 2025-12-15T10:00:00Z |
      | Edgar  | ELF     | RANGER    | 300        | 2025-12-20T10:00:00Z |
    And Un autre joueur possède déjà un profil de héros nommé "Aragorn"
    When Le joueur liste ses profils de héros
    Then La liste des profils de héros retournée est :
      | name   | species | heroClass | level |
      | Thorin | DWARF   | WARRIOR   | 1     |
      | Edgar  | ELF     | RANGER    | 2     |
      | Lyra   | HUMAN   | RANGER    | 1     |

  Scenario: Liste vide pour un joueur sans profil de héros
    When Le joueur liste ses profils de héros
    Then La liste des profils de héros retournée est vide

  Scenario: Refus de consulter les profils de héros d'un autre joueur
    When Le joueur liste les profils de héros d'un autre joueur
    Then La demande est refusée car "HeroListAccessDenied"
