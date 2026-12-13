package com.example.fantasygame.api.module.lobby.step;


import com.example.fantasygame.api.module.lobby.context.LobbyCucumberContext;
import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.entity.Player;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyStatus;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.example.fantasygame.api.module.lobby.helper.LobbyDataTableParser.requireField;
import static com.example.fantasygame.api.module.lobby.helper.LobbyTestFixtures.*;

public class LobbyGivenSteps {
    private final LobbyCucumberContext ctx;
    public LobbyGivenSteps(LobbyCucumberContext ctx) {
        this.ctx = ctx;
    }


    @Given("Un joueur est dans un lobby {}")
    public void jeSuisDansUnLobby(String status) throws Exception {
        LobbyStatus lobbyStatus = parseLobbyStatus(status);
        ctx.prepare(() -> {
            LobbyId lobbyId = LobbyId.generate();
            PlayerId hostId = PlayerId.generate();
            Lobby existingLobby = aLobbyWithMember(
                    lobbyId,
                    hostId,
                    ctx.getCurrentPlayerId(),
                    lobbyStatus
            );

            ctx.getRepository().save(existingLobby);
            ctx.setTargetLobbyId(lobbyId);
        });
    }

    @Given("Un lobby ouvert existe")
    public void unLobbyOuvertExiste() throws Exception {
        ctx.prepare(() -> {
            LobbyId lobbyId = LobbyId.generate();
            PlayerId hostId = PlayerId.generate();

            Lobby openLobby = anOpenLobby(lobbyId, hostId);

            ctx.getRepository().save(openLobby);
            ctx.setTargetLobbyId(lobbyId);
        });
    }

    @Given("Le joueur est dans une partie")
    public void leJoueurEstActuellementEnPartie() throws Exception {
        ctx.prepare(() -> ctx.getMatchGateway().markPlayerInMatch(ctx.getCurrentPlayerId()));
    }

    @Given("Un lobby ouvert avec {int} joueurs existe")
    public void unLobbyOuvertAvecJoueursExiste(int playerCount) throws Exception {
        ctx.prepare(() -> {
            LobbyId lobbyId = LobbyId.generate();
            PlayerId hostId = PlayerId.generate();

            Lobby lobby = anOpenLobbyWithPlayerCount(lobbyId, hostId, playerCount);

            ctx.getRepository().save(lobby);
            ctx.setTargetLobbyId(lobbyId);
        });
    }

    @Given("Un lobby inexistant")
    public void unLobbyInexistant() throws Exception {
        ctx.prepare(() -> {
            LobbyId unknownLobbyId = LobbyId.generate();
            ctx.setTargetLobbyId(unknownLobbyId);
        });
    }

    @Given("Les lobbys suivants existent :")
    public void lesLobbysSuivantsExistent(DataTable dataTable) throws Exception {
        ctx.prepare(() -> {
            for (Map<String, String> row : dataTable.asMaps(String.class, String.class)) {
                Lobby lobby = aLobbyWithPlayerCount(
                        LobbyId.generate(),
                        ctx.playerIdFor(requireField(row, "host")),
                        Integer.parseInt(requireField(row, "playerCount")),
                        parseLobbyStatus(requireField(row, "status"))
                );
                ctx.getRepository().save(lobby);
            }
        });
    }

    @Given("Le joueur est dans le lobby")
    public void leJoueurEstDansLeLobby() throws Exception {
        ctx.prepare(() -> addCurrentPlayerToTargetLobby(Player.of(ctx.getCurrentPlayerId())));
    }

    @Given("Le joueur est dans le lobby avec le héros {string} choisi")
    public void leJoueurEstDansLeLobbyAvecLeHerosChoisi(String heroName) throws Exception {
        ctx.prepare(() -> addCurrentPlayerToTargetLobby(
                Player.withHero(ctx.getCurrentPlayerId(), ctx.heroIdFor(heroName))));
    }

    @Given("Le joueur possède le profil de héros {string}")
    public void leJoueurPossedeLeProfilDeHeros(String heroName) throws Exception {
        ctx.prepare(() -> ctx.getHeroGateway().addHero(ctx.heroIdFor(heroName), ctx.getCurrentPlayerId()));
    }

    @Given("Un autre joueur possède le profil de héros {string}")
    public void unAutreJoueurPossedeLeProfilDeHeros(String heroName) throws Exception {
        ctx.prepare(() -> ctx.getHeroGateway().addHero(ctx.heroIdFor(heroName), PlayerId.generate()));
    }

    @Given("Le lobby suivant existe :")
    public void leLobbySuivantExiste(DataTable dataTable) throws Exception {
        Map<String, String> row = singleRow(dataTable);
        ctx.prepare(() -> {
            LobbyId lobbyId = LobbyId.generate();
            ctx.getRepository().save(aLobbyWithPlayers(
                    lobbyId,
                    ctx.playerIdFor(requireField(row, "host")),
                    List.of(),
                    parseLobbyStatus(requireField(row, "status"))));
            ctx.setTargetLobbyId(lobbyId);
        });
    }

    @Given("Les joueurs suivants sont dans ce lobby :")
    public void lesJoueursSuivantsSontDansCeLobby(DataTable dataTable) throws Exception {
        ctx.prepare(() -> {
            List<Player> members = dataTable.asMaps(String.class, String.class).stream()
                    .map(row -> {
                        PlayerId playerId = ctx.playerIdFor(requireField(row, "player"));
                        String heroName = row.get("selectedHero");
                        return heroName == null || heroName.isBlank()
                                ? Player.of(playerId)
                                : Player.withHero(playerId, ctx.heroIdFor(heroName.trim()));
                    })
                    .toList();
            Lobby lobby = ctx.getRepository().findById(ctx.getTargetLobbyId())
                    .orElseThrow(() -> new IllegalStateException("A lobby must exist before adding players"));
            ctx.getRepository().save(Lobby.restore()
                    .withId(lobby.getId())
                    .hostedBy(lobby.getHostId())
                    .withPlayers(members)
                    .status(lobby.getStatus())
                    .build());
        });
    }

    private static Map<String, String> singleRow(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        if (rows.size() != 1) {
            throw new IllegalArgumentException("Expected exactly one row but got " + rows.size());
        }
        return rows.get(0);
    }

    private void addCurrentPlayerToTargetLobby(Player member) {
        Lobby lobby = ctx.getRepository().findById(ctx.getTargetLobbyId())
                .orElseThrow(() -> new IllegalStateException("A lobby must exist before adding the player"));
        List<Player> players = new ArrayList<>(lobby.getPlayers());
        players.add(member);
        ctx.getRepository().save(Lobby.restore()
                .withId(lobby.getId())
                .hostedBy(lobby.getHostId())
                .withPlayers(players)
                .status(lobby.getStatus())
                .build());
    }
}
