package com.example.fantasygame.api.module.lobby.context;

import com.example.fantasygame.api.module.lobby.application.LobbyService;
import com.example.fantasygame.api.module.lobby.infrastructure.FakeHeroGateway;
import com.example.fantasygame.api.module.lobby.infrastructure.FakeMatchGateway;
import com.example.fantasygame.api.module.lobby.infrastructure.TestInMemoryEventBus;
import com.example.fantasygame.api.module.lobby.infrastructure.TestInMemoryLobbyRepository;
import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public class LobbyCucumberContext {

    private PlayerId currentPlayerId = PlayerId.generate();
    @Setter
    private LobbyId targetLobbyId;
    private Object lastResult;
    private Exception caughtException;
    @Setter
    private HeroId targetHeroId;
    private final Map<String, PlayerId> playersByAlias = new HashMap<>();
    private final Map<String, HeroId> heroesByName = new HashMap<>();

    private final TestInMemoryLobbyRepository repository;
    private final TestInMemoryEventBus bus;
    private final LobbyService lobbyService;
    private final FakeMatchGateway matchGateway;
    private final FakeHeroGateway heroGateway;

    public Optional<Exception> getCaughtException() {
        if(caughtException != null) return Optional.of(caughtException);
        return Optional.empty();
    }

    public LobbyCucumberContext(TestInMemoryLobbyRepository repository, TestInMemoryEventBus bus, LobbyService lobbyService, FakeMatchGateway matchGateway, FakeHeroGateway heroGateway) {
        this.repository = repository;
        this.bus = bus;
        this.lobbyService = lobbyService;
        this.matchGateway = matchGateway;
        this.heroGateway = heroGateway;
    }

    public void reset() {
        this.currentPlayerId = PlayerId.generate();
        this.targetLobbyId = null;
        this.lastResult = null;
        this.caughtException = null;
        this.targetHeroId = null;
        this.playersByAlias.clear();
        this.heroesByName.clear();
    }

    /** Scenario alias (e.g. "aria") of a player, mapped to a stable generated id. */
    public PlayerId playerIdFor(String alias) {
        return playersByAlias.computeIfAbsent(alias, a -> PlayerId.generate());
    }

    /** The scenario's current player becomes the player with this alias (e.g. "borin"). */
    public void actAs(String alias) {
        this.currentPlayerId = playerIdFor(alias);
    }

    /** Hero profile name used in a scenario (e.g. "Thorin"), mapped to a stable generated id. */
    public HeroId heroIdFor(String name) {
        return heroesByName.computeIfAbsent(name, n -> HeroId.generate());
    }

    public void prepare(ThrowingRunnable setupAction) throws Exception {
        setupAction.run();
    }

    public <T> void execute(ThrowingSupplier<T> action) {
        try {
            T result = action.get();
            setLastResult(result);
        } catch (Exception e) {
            setCaughtException(e);
        }
    }

    public void execute(ThrowingRunnable action) {
        try {
            action.run();
            setLastResult(null);
        } catch (Exception e) {
            setCaughtException(e);
        }
    }

    public void setLastResult(Object lastResult) {
        this.lastResult = lastResult;
        this.caughtException = null;
    }

    public void setCaughtException(Exception caughtException) {
        this.caughtException = caughtException;
        this.lastResult = null;
    }



    @FunctionalInterface
    public interface ThrowingSupplier<T> {
        T get() throws Exception;
    }

    @FunctionalInterface
    public interface ThrowingRunnable {
        void run() throws Exception;
    }
}