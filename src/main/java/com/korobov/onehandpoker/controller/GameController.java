package com.korobov.onehandpoker.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.korobov.onehandpoker.controller.requests.PlayRequest;
import com.korobov.onehandpoker.controller.views.FullGameView;
import com.korobov.onehandpoker.controller.views.PlayerView;
import com.korobov.onehandpoker.controller.views.QuickGameView;
import com.korobov.onehandpoker.controller.views.StatsView;
import com.korobov.onehandpoker.handler.IGameHandler;
import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.utilities.EErrorCategory;
import com.korobov.onehandpoker.utilities.IError;

public class GameController implements IGameController {

    private static final String RULES_PATH = "classpath:static/rules.md";
    private static final String CHANCES_PATH = "classpath:static/chances.md";

    private final IGameHandler gameHandler;
    private final ResourceLoader resourceLoader;

    public GameController(IGameHandler gameHandler, ResourceLoader resourceLoader) {

        this.gameHandler = gameHandler;
        this.resourceLoader = resourceLoader;
    }

    @Override
    public ResponseEntity<?> play(PlayRequest request) {

        var result = gameHandler.play(request.playerId(), request.playerBet());

        if (result.isFailure()) return error(result.getFailureData());
        
        return ResponseEntity.ok(FullGameView.of(result.getSuccessData()));
    }

    @Override
    public ResponseEntity<?> getGame(Long id) {

        var result = gameHandler.getGame(id);

        if (result.isFailure()) return error(result.getFailureData());
        
        return ResponseEntity.ok(FullGameView.of(result.getSuccessData()));
    }

    @Override
    public ResponseEntity<?> getGames() {

        var result = gameHandler.getGames();

        if (result.isFailure()) return error(result.getFailureData());
        
        return ResponseEntity.ok(quickViews(result.getSuccessData()));
    }

    @Override
    public ResponseEntity<?> getStats() {

        var result = gameHandler.getStats();

        if (result.isFailure()) return error(result.getFailureData());

        var stats = result.getSuccessData();
        
        return ResponseEntity.ok(StatsView.of(
            stats.gameCount(),
            stats.playerCount(),
            stats.winCount(),
            stats.lossCount(),
            stats.breakEvenCount(),
            stats.grossProfit(),
            stats.grossLoss(),
            stats.totalProfit()
        ));
    }

    @Override
    public ResponseEntity<?> getPlayerStats(Long id) {

        var result = gameHandler.getPlayerGames(id);

        if (result.isFailure()) return error(result.getFailureData());
        
        return ResponseEntity.ok(PlayerView.of(id, result.getSuccessData()));
    }

    @Override
    public ResponseEntity<?> getPlayerGames(Long id) {

        var result = gameHandler.getPlayerGames(id);

        if (result.isFailure()) return error(result.getFailureData());
        
        return ResponseEntity.ok(quickViews(result.getSuccessData()));
    }

    @Override
    public ResponseEntity<String> getRules() {

        return markdown(RULES_PATH, EControllerError.RULES_UNAVAILABLE);
    }

    @Override
    public ResponseEntity<String> getChances() {

        return markdown(CHANCES_PATH, EControllerError.CHANCES_UNAVAILABLE);
    }

    private static List<QuickGameView> quickViews(Iterable<IGameStateModel> games) {

        List<QuickGameView> views = new ArrayList<>();

        for (IGameStateModel game : games) views.add(QuickGameView.of(game));
        
        return views;
    }

    private ResponseEntity<String> markdown(String path, EControllerError unavailable) {

        var document = resourceLoader.getResource(path);

        if (!document.exists()) {

            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(unavailable.getMessage());
        }

        try {

            return ResponseEntity.ok()
                .contentType(MediaType.TEXT_MARKDOWN)
                .body(document.getContentAsString(StandardCharsets.UTF_8));
        }
        catch (IOException exception) {

            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(unavailable.getMessage());
        }
    }

    private static ResponseEntity<IError> error(IError error) {

        return ResponseEntity.status(status(error.getCategory())).body(error);
    }

    private static HttpStatus status(EErrorCategory category) {

        return switch (category) {

            case INVALID_INPUT -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INTERNAL_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
