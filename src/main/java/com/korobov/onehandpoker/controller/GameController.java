package com.korobov.onehandpoker.controller;

import org.springframework.core.io.ResourceLoader;
import org.springframework.http.ResponseEntity;

import com.korobov.onehandpoker.controller.requests.PlayRequest;
import com.korobov.onehandpoker.handler.IGameHandler;

public class GameController implements IGameController {

    public GameController(IGameHandler gameHandler, ResourceLoader resourceLoader) {

    }

    @Override
    public ResponseEntity<?> play(PlayRequest request) {

        throw new UnsupportedOperationException("Unimplemented method 'play'");
    }

    @Override
    public ResponseEntity<?> getGame(Long id) {

        throw new UnsupportedOperationException("Unimplemented method 'getGame'");
    }

    @Override
    public ResponseEntity<?> getGames() {

        throw new UnsupportedOperationException("Unimplemented method 'getGames'");
    }

    @Override
    public ResponseEntity<?> getStats() {

        throw new UnsupportedOperationException("Unimplemented method 'getStats'");
    }

    @Override
    public ResponseEntity<?> getPlayerStats(Long id) {

        throw new UnsupportedOperationException("Unimplemented method 'getPlayerStats'");
    }

    @Override
    public ResponseEntity<?> getPlayerGames(Long id) {

        throw new UnsupportedOperationException("Unimplemented method 'getPlayerGames'");
    }

    @Override
    public ResponseEntity<String> getRules() {

        throw new UnsupportedOperationException("Unimplemented method 'getRules'");
    }

    @Override
    public ResponseEntity<String> getChances() {

        throw new UnsupportedOperationException("Unimplemented method 'getChances'");
    }
}
