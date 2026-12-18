package com.korobov.onehandpoker.model.components;

import java.util.Objects;

import com.korobov.onehandpoker.model.IGameStateModel;

import jakarta.persistence.Embeddable;

/**
 * Represents a playing card.
 *
 * @param suit the card suit.
 * @param rank the card rank.
 * 
 * @see IGameStateModel
 */
@Embeddable
public record CardRecord(ECardSuit suit, ECardRank rank) {

    /**
     * Creates a playing card.
     *
     * @throws NullPointerException if either component is null.
     */
    public CardRecord {

        Objects.requireNonNull(suit);
        Objects.requireNonNull(rank);
    }
}