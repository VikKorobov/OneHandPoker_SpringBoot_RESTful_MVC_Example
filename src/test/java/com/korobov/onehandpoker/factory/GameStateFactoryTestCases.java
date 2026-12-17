package com.korobov.onehandpoker.factory;

import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;

import com.korobov.onehandpoker.model.EModelError;
import com.korobov.onehandpoker.model.components.EHandRank;
import com.korobov.onehandpoker.utilities.IError;

import static com.korobov.onehandpoker.model.GameStateModelTestHelper.decimal;

class GameStateFactoryTestCases {

    static Stream<Arguments> failureCases() {

        return Stream.of(
            failure(new GameStateFactoryTestDataBuilder().withPlayerId(null).build(), EModelError.INVALID_PLAYER_ID),
            failure(new GameStateFactoryTestDataBuilder().withPlayerCards(null).build(), EModelError.INVALID_PLAYER_CARDS),
            failure(new GameStateFactoryTestDataBuilder().withHandRank(null).build(), EModelError.INVALID_HAND_RANK),
            failure(new GameStateFactoryTestDataBuilder().withHandRank(EHandRank.HIGH_CARD).build(), EModelError.HAND_RANK_DOES_NOT_MATCH),
            failure(new GameStateFactoryTestDataBuilder().withPlayerBet(decimal("0")).build(), EModelError.INVALID_PLAYER_BET),
            failure(new GameStateFactoryTestDataBuilder().withPayoutMultiplier(decimal("-1")).build(),EModelError.INVALID_PAYOUT_MULTIPLIER
            )
        );
    }

    private static Arguments failure(GameStateFactoryTestData testData, IError expectedError) {

        return Arguments.of(testData, expectedError);
    }
}
