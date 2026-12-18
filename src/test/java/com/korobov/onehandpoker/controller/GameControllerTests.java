package com.korobov.onehandpoker.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import com.korobov.onehandpoker.controller.requests.PlayRequest;
import com.korobov.onehandpoker.controller.views.FullGameView;
import com.korobov.onehandpoker.controller.views.PlayerView;
import com.korobov.onehandpoker.controller.views.QuickGameView;
import com.korobov.onehandpoker.controller.views.StatsView;
import com.korobov.onehandpoker.handler.IGameHandler;
import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.repository.CasinoStats;
import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.ECardRank;
import com.korobov.onehandpoker.model.components.ECardSuit;
import com.korobov.onehandpoker.model.components.EHandRank;
import com.korobov.onehandpoker.repository.ERepositoryError;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameControllerTests {

    private static final String CASES = "com.korobov.onehandpoker.controller.GameControllerTestCases#";
    private static final String RULES_PATH = "classpath:static/rules.md";
    private static final String CHANCES_PATH = "classpath:static/chances.md";
    private static final String RULES_TEXT = "# Rules";
    private static final String CHANCES_TEXT = "# Chances";
    private static final Long PLAYER_ID = 1L;
    private static final Long GAME_ID = 5L;
    private static final BigDecimal PLAYER_BET = new BigDecimal("10.00");
    private static final BigDecimal PAYOUT_MULTIPLIER = new BigDecimal("1.5");
    private static final BigDecimal PLAYER_PAYOUT = new BigDecimal("15.00");
    private static final BigDecimal PLAYER_NET_PROFIT = new BigDecimal("5.00");
    private static final List<CardRecord> PLAYER_CARDS = List.of(new CardRecord(ECardSuit.HEARTS, ECardRank.ACE));
    private static final EHandRank HAND_RANK = EHandRank.JACKS_OR_BETTER;

    @Mock private IGameHandler gameHandler;
    @Mock private ResourceLoader resourceLoader;
    @Mock private Resource document;
    @Mock private IGameStateModel game;

    @InjectMocks
    private GameController gameController;

    @Test
    void play_whenHandlerReturnsGame_thenReturnsOkWithFullGameView() {

        when(game.getGameId()).thenReturn(GAME_ID);
        when(game.getPlayerCards()).thenReturn(PLAYER_CARDS);
        when(game.getHandRank()).thenReturn(HAND_RANK);
        when(game.getPlayerBet()).thenReturn(PLAYER_BET);
        when(game.getPayoutMultiplier()).thenReturn(PAYOUT_MULTIPLIER);
        when(game.getPlayerPayout()).thenReturn(PLAYER_PAYOUT);
        when(game.getPlayerNetProfit()).thenReturn(PLAYER_NET_PROFIT);
        when(gameHandler.play(PLAYER_ID, PLAYER_BET)).thenReturn(Result.success(game));

        var result = gameController.play(new PlayRequest(PLAYER_ID, PLAYER_BET));

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(FullGameView.of(game), result.getBody());
        verify(gameHandler, times(1)).play(PLAYER_ID, PLAYER_BET);
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @ParameterizedTest
    @MethodSource(CASES + "playFailures")
    void play_whenHandlerReturnsFailure_thenReturnsThatError(IError expectedError, HttpStatus expectedStatus) {

        when(gameHandler.play(PLAYER_ID, PLAYER_BET)).thenReturn(Result.failure(expectedError));

        var result = gameController.play(new PlayRequest(PLAYER_ID, PLAYER_BET));

        assertEquals(expectedStatus, result.getStatusCode());
        assertEquals(expectedError, result.getBody());
        assertEquals(expectedError.getMessage(), ((IError) result.getBody()).getMessage());
        verify(gameHandler, times(1)).play(PLAYER_ID, PLAYER_BET);
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getGame_whenHandlerReturnsGame_thenReturnsOkWithFullGameView() {

        when(game.getGameId()).thenReturn(GAME_ID);
        when(game.getPlayerCards()).thenReturn(PLAYER_CARDS);
        when(game.getHandRank()).thenReturn(HAND_RANK);
        when(game.getPlayerBet()).thenReturn(PLAYER_BET);
        when(game.getPayoutMultiplier()).thenReturn(PAYOUT_MULTIPLIER);
        when(game.getPlayerPayout()).thenReturn(PLAYER_PAYOUT);
        when(game.getPlayerNetProfit()).thenReturn(PLAYER_NET_PROFIT);
        when(gameHandler.getGame(GAME_ID)).thenReturn(Result.success(game));

        var result = gameController.getGame(GAME_ID);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(FullGameView.of(game), result.getBody());
        verify(gameHandler, times(1)).getGame(GAME_ID);
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @ParameterizedTest
    @MethodSource(CASES + "gameLookupFailures")
    void getGame_whenHandlerReturnsFailure_thenReturnsThatError(IError expectedError, HttpStatus expectedStatus) {

        when(gameHandler.getGame(GAME_ID)).thenReturn(Result.failure(expectedError));

        var result = gameController.getGame(GAME_ID);

        assertEquals(expectedStatus, result.getStatusCode());
        assertEquals(expectedError, result.getBody());
        assertEquals(expectedError.getMessage(), ((IError) result.getBody()).getMessage());
        verify(gameHandler, times(1)).getGame(GAME_ID);
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getGames_whenHandlerReturnsGames_thenReturnsOkWithQuickGameViews() {

        when(game.getGameId()).thenReturn(GAME_ID);
        when(game.getPlayerCards()).thenReturn(PLAYER_CARDS);
        when(game.getPlayerBet()).thenReturn(PLAYER_BET);
        when(game.getPlayerPayout()).thenReturn(PLAYER_PAYOUT);
        when(gameHandler.getGames()).thenReturn(Result.success(List.of(game)));

        var result = gameController.getGames();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertIterableEquals(List.of(QuickGameView.of(game)), (Iterable<?>) result.getBody());
        verify(gameHandler, times(1)).getGames();
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getGames_whenHandlerReturnsNoGames_thenReturnsOkWithEmptyCollection() {

        when(gameHandler.getGames()).thenReturn(Result.success(List.of()));

        var result = gameController.getGames();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertIterableEquals(List.of(), (Iterable<?>) result.getBody());
        verify(gameHandler, times(1)).getGames();
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getGames_whenRetrievalFails_thenReturnsThatError() {

        when(gameHandler.getGames()).thenReturn(Result.failure(ERepositoryError.RETRIEVAL_FAILED));

        var result = gameController.getGames();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals(ERepositoryError.RETRIEVAL_FAILED, result.getBody());
        assertEquals(ERepositoryError.RETRIEVAL_FAILED.getMessage(), ((IError) result.getBody()).getMessage());
        verify(gameHandler, times(1)).getGames();
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getStats_whenHandlerReturnsStats_thenReturnsOkWithCasinoStats() {

        var stats = new CasinoStats(
            1,
            1,
            0,
            1,
            0,
            BigDecimal.ZERO,
            PLAYER_NET_PROFIT,
            PLAYER_NET_PROFIT.negate()
        );
        when(gameHandler.getStats()).thenReturn(Result.success(stats));

        var result = gameController.getStats();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(
            StatsView.of(1, 1, 0, 1, 0, BigDecimal.ZERO, PLAYER_NET_PROFIT, PLAYER_NET_PROFIT.negate()),
            result.getBody()
        );
        verify(gameHandler, times(1)).getStats();
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getStats_whenHandlerReturnsNoGames_thenReturnsOkWithZeroStats() {

        var stats = new CasinoStats(
            0,
            0,
            0,
            0,
            0,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO
        );
        when(gameHandler.getStats()).thenReturn(Result.success(stats));

        var result = gameController.getStats();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(StatsView.of(List.of()), result.getBody());
        verify(gameHandler, times(1)).getStats();
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getStats_whenRetrievalFails_thenReturnsThatError() {

        when(gameHandler.getStats()).thenReturn(Result.failure(ERepositoryError.RETRIEVAL_FAILED));

        var result = gameController.getStats();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals(ERepositoryError.RETRIEVAL_FAILED, result.getBody());
        assertEquals(ERepositoryError.RETRIEVAL_FAILED.getMessage(), ((IError) result.getBody()).getMessage());
        verify(gameHandler, times(1)).getStats();
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getPlayerGames_whenHandlerReturnsGames_thenReturnsOkWithQuickGameViews() {

        when(game.getGameId()).thenReturn(GAME_ID);
        when(game.getPlayerCards()).thenReturn(PLAYER_CARDS);
        when(game.getPlayerBet()).thenReturn(PLAYER_BET);
        when(game.getPlayerPayout()).thenReturn(PLAYER_PAYOUT);
        when(gameHandler.getPlayerGames(PLAYER_ID)).thenReturn(Result.success(List.of(game)));

        var result = gameController.getPlayerGames(PLAYER_ID);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertIterableEquals(List.of(QuickGameView.of(game)), (Iterable<?>) result.getBody());
        verify(gameHandler, times(1)).getPlayerGames(PLAYER_ID);
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getPlayerGames_whenHandlerReturnsNoGames_thenReturnsOkWithEmptyCollection() {

        when(gameHandler.getPlayerGames(PLAYER_ID)).thenReturn(Result.success(List.of()));

        var result = gameController.getPlayerGames(PLAYER_ID);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertIterableEquals(List.of(), (Iterable<?>) result.getBody());
        verify(gameHandler, times(1)).getPlayerGames(PLAYER_ID);
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @ParameterizedTest
    @MethodSource(CASES + "playerGameFailures")
    void getPlayerGames_whenHandlerReturnsFailure_thenReturnsThatError(
        IError expectedError,
        HttpStatus expectedStatus
    ) {

        when(gameHandler.getPlayerGames(PLAYER_ID)).thenReturn(Result.failure(expectedError));

        var result = gameController.getPlayerGames(PLAYER_ID);

        assertEquals(expectedStatus, result.getStatusCode());
        assertEquals(expectedError, result.getBody());
        assertEquals(expectedError.getMessage(), ((IError) result.getBody()).getMessage());
        verify(gameHandler, times(1)).getPlayerGames(PLAYER_ID);
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getPlayerStats_whenHandlerReturnsGames_thenReturnsOkWithAggregatedStats() {

        when(game.getPlayerNetProfit()).thenReturn(PLAYER_NET_PROFIT);
        when(gameHandler.getPlayerGames(PLAYER_ID)).thenReturn(Result.success(List.of(game)));

        var result = gameController.getPlayerStats(PLAYER_ID);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(PlayerView.of(PLAYER_ID, List.of(game)), result.getBody());
        verify(gameHandler, times(1)).getPlayerGames(PLAYER_ID);
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getPlayerStats_whenHandlerReturnsNoGames_thenReturnsOkWithZeroStats() {

        when(gameHandler.getPlayerGames(PLAYER_ID)).thenReturn(Result.success(List.of()));

        var result = gameController.getPlayerStats(PLAYER_ID);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(PlayerView.of(PLAYER_ID, List.of()), result.getBody());
        verify(gameHandler, times(1)).getPlayerGames(PLAYER_ID);
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @ParameterizedTest
    @MethodSource(CASES + "playerGameFailures")
    void getPlayerStats_whenHandlerReturnsFailure_thenReturnsThatError(
        IError expectedError,
        HttpStatus expectedStatus
    ) {

        when(gameHandler.getPlayerGames(PLAYER_ID)).thenReturn(Result.failure(expectedError));

        var result = gameController.getPlayerStats(PLAYER_ID);

        assertEquals(expectedStatus, result.getStatusCode());
        assertEquals(expectedError, result.getBody());
        assertEquals(expectedError.getMessage(), ((IError) result.getBody()).getMessage());
        verify(gameHandler, times(1)).getPlayerGames(PLAYER_ID);
        verifyNoMoreInteractions(gameHandler, resourceLoader);
    }

    @Test
    void getRules_whenDocumentIsPresent_thenReturnsOkWithMarkdown() throws IOException {

        when(resourceLoader.getResource(RULES_PATH)).thenReturn(document);
        when(document.exists()).thenReturn(true);
        when(document.getContentAsString(StandardCharsets.UTF_8)).thenReturn(RULES_TEXT);

        var result = gameController.getRules();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(MediaType.TEXT_MARKDOWN, result.getHeaders().getContentType());
        assertEquals(RULES_TEXT, result.getBody());
        verify(resourceLoader, times(1)).getResource(RULES_PATH);
        verify(document, times(1)).exists();
        verify(document, times(1)).getContentAsString(StandardCharsets.UTF_8);
        verifyNoMoreInteractions(gameHandler, resourceLoader, document);
    }

    @Test
    void getRules_whenDocumentIsMissing_thenReturnsRulesUnavailable() {

        when(resourceLoader.getResource(RULES_PATH)).thenReturn(document);
        when(document.exists()).thenReturn(false);

        var result = gameController.getRules();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals(EControllerError.RULES_UNAVAILABLE.getMessage(), result.getBody());
        verify(resourceLoader, times(1)).getResource(RULES_PATH);
        verify(document, times(1)).exists();
        verifyNoMoreInteractions(gameHandler, resourceLoader, document);
    }

    @Test
    void getRules_whenDocumentCannotBeRead_thenReturnsRulesUnavailable() throws IOException {

        when(resourceLoader.getResource(RULES_PATH)).thenReturn(document);
        when(document.exists()).thenReturn(true);
        when(document.getContentAsString(StandardCharsets.UTF_8)).thenThrow(new IOException("unreadable"));

        var result = gameController.getRules();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals(EControllerError.RULES_UNAVAILABLE.getMessage(), result.getBody());
        verify(resourceLoader, times(1)).getResource(RULES_PATH);
        verify(document, times(1)).exists();
        verify(document, times(1)).getContentAsString(StandardCharsets.UTF_8);
        verifyNoMoreInteractions(gameHandler, resourceLoader, document);
    }

    @Test
    void getChances_whenDocumentIsPresent_thenReturnsOkWithMarkdown() throws IOException {

        when(resourceLoader.getResource(CHANCES_PATH)).thenReturn(document);
        when(document.exists()).thenReturn(true);
        when(document.getContentAsString(StandardCharsets.UTF_8)).thenReturn(CHANCES_TEXT);

        var result = gameController.getChances();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(MediaType.TEXT_MARKDOWN, result.getHeaders().getContentType());
        assertEquals(CHANCES_TEXT, result.getBody());
        verify(resourceLoader, times(1)).getResource(CHANCES_PATH);
        verify(document, times(1)).exists();
        verify(document, times(1)).getContentAsString(StandardCharsets.UTF_8);
        verifyNoMoreInteractions(gameHandler, resourceLoader, document);
    }

    @Test
    void getChances_whenDocumentIsMissing_thenReturnsChancesUnavailable() {

        when(resourceLoader.getResource(CHANCES_PATH)).thenReturn(document);
        when(document.exists()).thenReturn(false);

        var result = gameController.getChances();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals(EControllerError.CHANCES_UNAVAILABLE.getMessage(), result.getBody());
        verify(resourceLoader, times(1)).getResource(CHANCES_PATH);
        verify(document, times(1)).exists();
        verifyNoMoreInteractions(gameHandler, resourceLoader, document);
    }

    @Test
    void getChances_whenDocumentCannotBeRead_thenReturnsChancesUnavailable() throws IOException {

        when(resourceLoader.getResource(CHANCES_PATH)).thenReturn(document);
        when(document.exists()).thenReturn(true);
        when(document.getContentAsString(StandardCharsets.UTF_8)).thenThrow(new IOException("unreadable"));

        var result = gameController.getChances();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals(EControllerError.CHANCES_UNAVAILABLE.getMessage(), result.getBody());
        verify(resourceLoader, times(1)).getResource(CHANCES_PATH);
        verify(document, times(1)).exists();
        verify(document, times(1)).getContentAsString(StandardCharsets.UTF_8);
        verifyNoMoreInteractions(gameHandler, resourceLoader, document);
    }

}
