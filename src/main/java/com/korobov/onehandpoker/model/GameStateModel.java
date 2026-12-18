package com.korobov.onehandpoker.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.ECardRank;
import com.korobov.onehandpoker.model.components.ECardSuit;
import com.korobov.onehandpoker.model.components.EHandRank;
import com.korobov.onehandpoker.utilities.ErrorResult;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class GameStateModel implements IGameStateModel {

    private static final int HAND_SIZE = 5;
    private static final int BET_SCALE = 2;
    private static final int MULTIPLIER_SCALE = 1;
    private static final int PAYOUT_SCALE = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long gameId;

    private Long playerId;

    @ElementCollection
    private List<CardRecord> playerCards;

    private EHandRank handRank;

    private BigDecimal playerBet;

    private BigDecimal payoutMultiplier;

    protected GameStateModel() {
    }

    private GameStateModel(
        Long playerId,
        List<CardRecord> playerCards,
        EHandRank handRank,
        BigDecimal playerBet,
        BigDecimal payoutMultiplier
    ) {

        this.playerId = playerId;
        this.playerCards = playerCards;
        this.handRank = handRank;
        this.playerBet = playerBet;
        this.payoutMultiplier = payoutMultiplier;
    }

    public static Result<IGameStateModel, IError> create(
        Long playerId,
        Iterable<CardRecord> playerCards,
        BigDecimal playerBet,
        BigDecimal payoutMultiplier
    ) {

        var playerIdValidationResult = validatePlayerId(playerId);

        if (playerIdValidationResult.isFailure()) {

            return Result.failure(playerIdValidationResult);
        }

        var playerCardsValidationResult = validatePlayerCards(playerCards);

        if (playerCardsValidationResult.isFailure()) {

            return Result.failure(playerCardsValidationResult);
        }

        var playerBetValidationResult = validatePlayerBet(playerBet);

        if (playerBetValidationResult.isFailure()) {

            return Result.failure(playerBetValidationResult);
        }

        var payoutMultiplierValidationResult = validatePayoutMultiplier(payoutMultiplier);

        if (payoutMultiplierValidationResult.isFailure()) {

            return Result.failure(payoutMultiplierValidationResult);
        }

        var cards = new ArrayList<CardRecord>(HAND_SIZE);

        playerCards.forEach(cards::add);

        var copiedCards = new ArrayList<>(cards);

        return Result.success(new GameStateModel(
            playerId,
            copiedCards,
            rank(copiedCards),
            playerBet.setScale(BET_SCALE),
            payoutMultiplier.setScale(MULTIPLIER_SCALE)
        ));
    }

    @Override
    public Long getGameId() {

        return gameId;
    }

    @Override
    public Long getPlayerId() {

        return playerId;
    }

    @Override
    public Iterable<CardRecord> getPlayerCards() {

        return playerCards;
    }

    @Override
    public EHandRank getHandRank() {

        return handRank;
    }

    @Override
    public BigDecimal getPlayerBet() {

        return playerBet;
    }

    @Override
    public BigDecimal getPlayerPayout() {

        return playerBet
            .multiply(payoutMultiplier)
            .setScale(PAYOUT_SCALE, RoundingMode.DOWN);
    }

    @Override
    public BigDecimal getPlayerNetProfit() {

        return getPlayerPayout().subtract(playerBet);
    }

    @Override
    public BigDecimal getPayoutMultiplier() {

        return payoutMultiplier;
    }

    private static ErrorResult<IError> validatePlayerId(Long playerId) {

        if (playerId == null || playerId <= 0) {

            return ErrorResult.failure(EModelError.INVALID_PLAYER_ID);
        }

        return ErrorResult.success();
    }

    private static ErrorResult<IError> validatePlayerCards(Iterable<CardRecord> playerCards) {

        if (playerCards == null) {

            return ErrorResult.failure(EModelError.INVALID_PLAYER_CARDS);
        }

        var seen = new HashSet<CardRecord>();
        var count = 0;

        for (var card : playerCards) {

            if (card == null || !seen.add(card)) {

                return ErrorResult.failure(EModelError.INVALID_PLAYER_CARDS);
            }

            count++;
        }

        if (count != HAND_SIZE) {

            return ErrorResult.failure(EModelError.INVALID_PLAYER_CARDS);
        }

        return ErrorResult.success();
    }

    private static ErrorResult<IError> validatePlayerBet(BigDecimal playerBet) {

        if (playerBet == null || playerBet.signum() <= 0 || playerBet.stripTrailingZeros().scale() > BET_SCALE) {

            return ErrorResult.failure(EModelError.INVALID_PLAYER_BET);
        }

        return ErrorResult.success();
    }

    private static ErrorResult<IError> validatePayoutMultiplier(BigDecimal payoutMultiplier) {

        if (payoutMultiplier == null || payoutMultiplier.signum() < 0 || payoutMultiplier.stripTrailingZeros().scale() > MULTIPLIER_SCALE) {

            return ErrorResult.failure(EModelError.INVALID_PAYOUT_MULTIPLIER);
        }

        return ErrorResult.success();
    }

    private static EHandRank rank(Iterable<CardRecord> playerCards) {

        if (isRoyalFlush(playerCards)) return EHandRank.ROYAL_FLUSH;
        if (isStraightFlush(playerCards)) return EHandRank.STRAIGHT_FLUSH;
        if (isFourOfAKind(playerCards)) return EHandRank.FOUR_OF_A_KIND;
        if (isFullHouse(playerCards)) return EHandRank.FULL_HOUSE;
        if (isFlush(playerCards)) return EHandRank.FLUSH;
        if (isStraight(playerCards)) return EHandRank.STRAIGHT;
        if (isThreeOfAKind(playerCards)) return EHandRank.THREE_OF_A_KIND;
        if (isTwoPair(playerCards)) return EHandRank.TWO_PAIR;
        if (isJacksOrBetter(playerCards)) return EHandRank.JACKS_OR_BETTER;
        if (isLowPair(playerCards)) return EHandRank.LOW_PAIR;

        return EHandRank.HIGH_CARD;
    }

    private static boolean isRoyalFlush(Iterable<CardRecord> playerCards) {

        return isFlush(playerCards) && countRanks(playerCards).keySet().equals(EnumSet.of(
            ECardRank.TEN,
            ECardRank.JACK,
            ECardRank.QUEEN,
            ECardRank.KING,
            ECardRank.ACE
        ));
    }

    private static boolean isStraightFlush(Iterable<CardRecord> playerCards) {

        return isStraight(playerCards) && isFlush(playerCards);
    }

    private static boolean isFourOfAKind(Iterable<CardRecord> playerCards) {

        return countRanks(playerCards).containsValue(4);
    }

    private static boolean isFullHouse(Iterable<CardRecord> playerCards) {

        var ranks = countRanks(playerCards);

        return ranks.containsValue(3) && ranks.containsValue(2);
    }

    private static boolean isFlush(Iterable<CardRecord> playerCards) {

        ECardSuit suit = null;

        for (var card : playerCards) {

            if (suit == null) suit = card.suit();
            
            if (card.suit() != suit) return false;   
        }

        return true;
    }

    private static boolean isStraight(Iterable<CardRecord> playerCards) {

        var ranks = countRanks(playerCards).keySet();

        var lowStraight = EnumSet.of(ECardRank.ACE, ECardRank.TWO, ECardRank.THREE, ECardRank.FOUR, ECardRank.FIVE);

        if (ranks.equals(lowStraight)) return true;    
        
        if (ranks.size() != HAND_SIZE) return false;
        
        var lowest = Integer.MAX_VALUE;
        var highest = Integer.MIN_VALUE;

        for (var rank : ranks) {

            var value = rankValue(rank);

            lowest = Math.min(lowest, value);
            highest = Math.max(highest, value);
        }

        return highest - lowest == HAND_SIZE - 1;
    }

    private static boolean isThreeOfAKind(Iterable<CardRecord> playerCards) {

        var ranks = countRanks(playerCards);

        return ranks.containsValue(3) && !ranks.containsValue(2);
    }

    private static boolean isTwoPair(Iterable<CardRecord> playerCards) {

        return Collections.frequency(countRanks(playerCards).values(), 2) == 2;
    }

    private static boolean isJacksOrBetter(Iterable<CardRecord> playerCards) {

        var ranks = countRanks(playerCards);

        if (Collections.frequency(ranks.values(), 2) != 1) return false;
        
        for (var rankCount : ranks.entrySet()) {

            if (rankCount.getValue() == 2) {

                return rankValue(rankCount.getKey()) >= rankValue(ECardRank.JACK);
            }
        }

        return false;
    }

    private static boolean isLowPair(Iterable<CardRecord> playerCards) {

        var ranks = countRanks(playerCards);

        if (Collections.frequency(ranks.values(), 2) != 1) return false;
        
        for (var rankCount : ranks.entrySet()) {

            if (rankCount.getValue() == 2) return rankValue(rankCount.getKey()) < rankValue(ECardRank.JACK);
        }

        return false;
    }

    private static Map<ECardRank, Integer> countRanks(Iterable<CardRecord> playerCards) {

        Map<ECardRank, Integer> ranks = new EnumMap<>(ECardRank.class);

        for (var card : playerCards) ranks.merge(card.rank(), 1, Integer::sum);
        
        return ranks;
    }

    private static int rankValue(ECardRank rank) {

        return switch (rank) {

            case TWO -> 2;
            case THREE -> 3;
            case FOUR -> 4;
            case FIVE -> 5;
            case SIX -> 6;
            case SEVEN -> 7;
            case EIGHT -> 8;
            case NINE -> 9;
            case TEN -> 10;
            case JACK -> 11;
            case QUEEN -> 12;
            case KING -> 13;
            case ACE -> 14;
        };
    }
}
