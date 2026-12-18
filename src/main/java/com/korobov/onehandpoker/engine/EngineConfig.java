package com.korobov.onehandpoker.engine;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.korobov.onehandpoker.factory.IGameStateFactory;

@Configuration
public class EngineConfig {

    @Bean
    public IGameEngine gameEngine(IGameStateFactory gameStateFactory) {

        return new GameEngine(gameStateFactory);
    }
}
