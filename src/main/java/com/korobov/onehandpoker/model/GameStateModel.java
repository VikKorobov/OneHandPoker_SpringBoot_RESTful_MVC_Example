package com.korobov.onehandpoker.model;

import java.math.BigDecimal;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.EHandRank;
import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

public class GameStateModel implements IGameStateModel{

    private GameStateModel(
        Long playerId,
        Iterable<CardRecord> playerCards,
        BigDecimal playerBet,
        BigDecimal payoutMultiplier
    ){

    }

    //NOTE: A static factory method to create a valid instance of GameStateModel and ensure domain integrity.
    public static Result<GameStateModel, IError> create(
        Long playerId,
        Iterable<CardRecord> playerCards,
        BigDecimal playerBet,
        BigDecimal payoutMultiplier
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
