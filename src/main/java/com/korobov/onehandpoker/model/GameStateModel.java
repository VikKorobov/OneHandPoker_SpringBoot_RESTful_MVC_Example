package com.korobov.onehandpoker.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.StreamSupport;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity //NOTE: This annotation marks the class as a JPA entity.
public class GameStateModel implements IGameStateModel{

    @Id //NOTE: This annotation marks the field as the primary key of the entity.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long gameId;

    private Long playerId;
    private Iterable<CardRecord> playerCards;
    private EHandRank handRank;
    private BigDecimal playerBet;
    private BigDecimal playerWinMultiplier;
    private BigDecimal playerPayout;
    private BigDecimal playerNetProfit;

    //NOTE: A protected empty constructor is required by JPA.
    protected GameStateModel(){

    }

    private GameStateModel(
        Long playerId,
        Iterable<CardRecord> playerCards,
        EHandRank handRank,
        BigDecimal playerBet,
        BigDecimal playerWinMultiplier
    ){

        this.playerId = playerId;
        this.handRank = handRank;

        this.playerCards = StreamSupport
            .stream(playerCards.spliterator(), false)
            .toList();

        this.playerBet = playerBet.setScale(2, RoundingMode.UNNECESSARY);
        this.playerWinMultiplier = playerWinMultiplier.setScale(1, RoundingMode.UNNECESSARY);

        this.playerPayout = this.playerBet
            .multiply(this.playerWinMultiplier)
            .setScale(2, RoundingMode.DOWN);

        this.playerNetProfit = this.playerPayout
            .subtract(this.playerBet);
    }

    //NOTE: A static factory method to create a valid instance of GameStateModel and ensure domain integrity.
    public static Result<GameStateModel, IError> create(
        Long playerId,
        Iterable<CardRecord> playerCards,
        EHandRank handRank,
        BigDecimal playerBet,
        BigDecimal playerWinMultiplier
    ){

        //TODO: Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getGameId'");
    }

    @Override
    public Long getGameId() {
        //TODO: Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getGameId'");
    }

    @Override
    public Long getPlayerId() {
        //TODO: Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPlayerId'");
    }

    @Override
    public Iterable<CardRecord> getPlayerCards() {
        //TODO: Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPlayerCards'");
    }

    @Override
    public EHandRank getHandRank() {
        //TODO: Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getHandRank'");
    }

    @Override
    public BigDecimal getPlayerBet() {
        //TODO: Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPlayerBet'");
    }

    @Override
    public BigDecimal getPlayerPayout() {
        //TODO: Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPlayerPayout'");
    }

    @Override
    public BigDecimal getPlayerNetProfit() {
        //TODO: Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPlayerNetProfit'");
    }

    @Override
    public BigDecimal getPayoutMultiplier() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPayoutMultiplier'");
    }
}
