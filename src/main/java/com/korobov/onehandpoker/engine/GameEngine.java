package com.korobov.onehandpoker.engine;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

import com.korobov.onehandpoker.factory.IGameStateFactory;
import com.korobov.onehandpoker.model.IGameStateModel;
import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.ECardRank;
import com.korobov.onehandpoker.model.components.ECardSuit;
import com.korobov.onehandpoker.model.components.EHandRank;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

public class GameEngine implements IGameEngine {

    private static final int HAND_SIZE = 5;

    private final IGameStateFactory gameStateFactory;

    public GameEngine(IGameStateFactory gameStateFactory) {

        this.gameStateFactory = gameStateFactory;
    }

    @Override
    public Result<IGameStateModel, IError> play(Long playerId, BigDecimal playerBet) {

        var playerCards = deal();
        var handRank = rank(playerCards);

        return gameStateFactory.create(
            playerId,
            playerBet,
            playerCards,
            multiplier(handRank)
        );
    }

    private Iterable<CardRecord> deal() {

        var deck = new ArrayList<CardRecord>();
    
        for (var suit : ECardSuit.values()) {
    
            for (var rank : ECardRank.values()) {
    
                deck.add(new CardRecord(suit, rank));
            }
        }
    
        Collections.shuffle(deck);
    
        return Collections.unmodifiableList(deck.subList(0, HAND_SIZE));
    }

    private EHandRank rank(Iterable<CardRecord> playerCards) {

        if (isHandRoyalFlush(playerCards)) return EHandRank.ROYAL_FLUSH;
        if (isHandStraightFlush(playerCards)) return EHandRank.STRAIGHT_FLUSH;
        if (isHandFourOfAKind(playerCards)) return EHandRank.FOUR_OF_A_KIND;
        if (isHandFullHouse(playerCards)) return EHandRank.FULL_HOUSE;
        if (isHandFlush(playerCards)) return EHandRank.FLUSH;
        if (isHandStraight(playerCards)) return EHandRank.STRAIGHT;
        if (isHandThreeOfAKind(playerCards)) return EHandRank.THREE_OF_A_KIND;
        if (isHandTwoPair(playerCards)) return EHandRank.TWO_PAIR;
        if (isHandJacksOrBetter(playerCards)) return EHandRank.JACKS_OR_BETTER;
        if (isHandLowPair(playerCards)) return EHandRank.LOW_PAIR;

        return EHandRank.HIGH_CARD;
    }

    private boolean isHandRoyalFlush(Iterable<CardRecord> playerCards) {

        var ranks = countRanks(playerCards);

        return isHandStraightFlush(playerCards)
            && ranks.containsKey(ECardRank.ACE)
            && ranks.containsKey(ECardRank.KING);
    }

    private boolean isHandStraightFlush(Iterable<CardRecord> playerCards) {

        return isHandStraight(playerCards) && isHandFlush(playerCards);
    }

    private boolean isHandFourOfAKind(Iterable<CardRecord> playerCards) {

        return countRanks(playerCards).containsValue(4);
    }

    private boolean isHandFullHouse(Iterable<CardRecord> playerCards) {

        var rankCounts = countRanks(playerCards);

        return rankCounts.containsValue(3) && rankCounts.containsValue(2);
    }

    private boolean isHandFlush(Iterable<CardRecord> playerCards) {

        ECardSuit suit = null;

        for (var card : playerCards) {

            if (suit == null) suit = card.suit();

            if (card.suit() != suit) return false;
        }

        return true;
    }

    private boolean isHandStraight(Iterable<CardRecord> playerCards) {

        var rankCounts = countRanks(playerCards).keySet();

        if (rankCounts.equals(EnumSet.of(ECardRank.ACE, ECardRank.TWO, ECardRank.THREE, ECardRank.FOUR, ECardRank.FIVE))) return true;
        
        if (rankCounts.size() != HAND_SIZE) return false;
        
        var lowest = Integer.MAX_VALUE;
        var highest = Integer.MIN_VALUE;

        for (var rank : rankCounts) {

            var rankValue = value(rank);

            lowest = Math.min(lowest, rankValue);
            highest = Math.max(highest, rankValue);
        }

        return highest - lowest == HAND_SIZE - 1;
    }

    private boolean isHandThreeOfAKind(Iterable<CardRecord> playerCards) {

        var rankCounts = countRanks(playerCards);

        return rankCounts.containsValue(3) && !rankCounts.containsValue(2);
    }

    private boolean isHandTwoPair(Iterable<CardRecord> playerCards) {

        var rankCounts = countRanks(playerCards);

        return Collections.frequency(rankCounts.values(), 2) == 2;
    }

    private boolean isHandJacksOrBetter(Iterable<CardRecord> playerCards) {

        var rankCounts = countRanks(playerCards);

        for (var rankCount : rankCounts.entrySet()) {

            if (rankCount.getValue() != 2) continue;
            
            var pairedRank = rankCount.getKey();

            if (value(pairedRank) >= value(ECardRank.JACK)) return true;
        }

        return false;
    }

    private boolean isHandLowPair(Iterable<CardRecord> playerCards) {

        var rankCounts = countRanks(playerCards);

        for (var rankCount : rankCounts.entrySet()) {

            if (rankCount.getValue() != 2) continue;

            if (value(rankCount.getKey()) < value(ECardRank.JACK)) return true;
        }

        return false;
    }

    private Map<ECardRank, Integer> countRanks(Iterable<CardRecord> playerCards) {

        Map<ECardRank, Integer> ranks = new EnumMap<>(ECardRank.class);

        for (var card : playerCards) ranks.merge(card.rank(), 1, Integer::sum);
        
        return ranks;
    }

    private static BigDecimal multiplier(EHandRank handRank) {

        var multiplier = switch (handRank) {

            case ROYAL_FLUSH -> "4000";
            case STRAIGHT_FLUSH -> "500";
            case FOUR_OF_A_KIND -> "150";
            case FULL_HOUSE -> "40";
            case FLUSH -> "20";
            case STRAIGHT -> "12";
            case THREE_OF_A_KIND -> "7";
            case TWO_PAIR -> "3.5";
            case JACKS_OR_BETTER -> "1.5";
            case LOW_PAIR -> "1";
            case HIGH_CARD -> "0";
        };

        return new BigDecimal(multiplier);
    }

    private static int value(ECardRank rank) {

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
