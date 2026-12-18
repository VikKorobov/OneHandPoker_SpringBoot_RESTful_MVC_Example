package com.korobov.onehandpoker.repository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackageClasses = IGameStateJPARepository.class)
public class RepositoryConfig {

    @Bean
    public IGameStateRepository gameStateRepository(IGameStateJPARepository jpaRepository) {

        return new GameStateRepository(jpaRepository);
    }
}
