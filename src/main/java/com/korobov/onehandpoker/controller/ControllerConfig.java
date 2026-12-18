package com.korobov.onehandpoker.controller;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;

import com.korobov.onehandpoker.handler.IGameHandler;

@Configuration
public class ControllerConfig {

    @Bean
    public IGameController gameController(IGameHandler gameHandler, ResourceLoader resourceLoader) {

        return new GameController(gameHandler, resourceLoader);
    }
}
