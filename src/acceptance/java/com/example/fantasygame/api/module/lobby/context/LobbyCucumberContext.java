package com.example.fantasygame.api.module.lobby.context;

import com.example.fantasygame.api.module.lobby.application.LobbyService;
import com.example.fantasygame.api.module.lobby.infrastructure.TestInMemoryEventBus;
import com.example.fantasygame.api.module.lobby.infrastructure.TestInMemoryLobbyRepository;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import lombok.Getter;
import lombok.Setter;

import java.util.Optional;

@Getter
public class LobbyCucumberContext {

    private PlayerId currentPlayerId = PlayerId.generate();
    @Setter
    private LobbyId currentLobbyId;
    private Snapshot snapshot = Snapshot.empty();
    private Object lastResult;
    private Exception caughtException;

    private final TestInMemoryLobbyRepository repository;
    private final TestInMemoryEventBus bus;
    private final LobbyService lobbyService;

    public LobbyCucumberContext(TestInMemoryLobbyRepository repository, TestInMemoryEventBus bus, LobbyService lobbyService) {
        this.repository = repository;
        this.bus = bus;
        this.lobbyService = lobbyService;
    }

    public void reset() {
        this.currentPlayerId = PlayerId.generate();
        this.currentLobbyId = null;
        this.snapshot = Snapshot.empty();
        this.lastResult = null;
        this.caughtException = null;
    }

    public void takeSnapshot() {
        this.snapshot = new Snapshot(
                repository.count(),
                bus.count()
        );
    }

    public void prepare(ThrowingRunnable setupAction) throws Exception {
        setupAction.run();
        takeSnapshot();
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

    public <T> Optional<T> getLastResultAs(Class<T> type) {
        if (type.isInstance(lastResult)) {
            return Optional.of(type.cast(lastResult));
        }
        return Optional.empty();
    }

    public <E extends Exception> Optional<E> getCaughtExceptionAs(Class<E> type) {
        if (type.isInstance(caughtException)) {
            return Optional.of(type.cast(caughtException));
        }
        return Optional.empty();
    }

    public record Snapshot(int lobbyCount, int eventCount) {
        public static Snapshot empty() {
            return new Snapshot(0, 0);
        }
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