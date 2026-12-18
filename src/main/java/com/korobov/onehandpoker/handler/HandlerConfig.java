package com.korobov.onehandpoker.handler;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.korobov.onehandpoker.engine.IGameEngine;
import com.korobov.onehandpoker.repository.IGameStateRepository;
import com.korobov.onehandpoker.service.IUserService;

@Configuration
public class HandlerConfig {

    @Bean
    public IGameHandler gameHandler(
        IGameEngine gameEngine,
        IGameStateRepository gameStateRepository,
        IUserService userService
    ) {

        return new GameHandler(gameEngine, gameStateRepository, userService);
    }
}
