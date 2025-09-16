package org.example.domain.model;

public record Card(Suit suit, Rank rank) {
    public enum Suit {HEARTS, DIAMONDS, CLUBS, SPADES}

    public enum Rank {A, TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE, TEN, J, Q, K}

    @Override
    public String toString() {
        return suit() + "-" + rank();
    }
}