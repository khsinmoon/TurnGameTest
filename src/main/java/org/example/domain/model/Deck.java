package org.example.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.*;

public final class Deck {
    private final Deque<Card> cards;

    public Deck(Deque<Card> cards) {
        this.cards = new ArrayDeque<>(cards);
    }

    @JsonCreator // JSON 배열 -> Deck
    public static Deck from(List<Card> cards) {
        return new Deck(new ArrayDeque<>(cards));
    }

    @JsonValue // Deck -> JSON 배열
    public List<Card> toJson() {
        return new ArrayList<>(cards);
    }

    public static Deck shuffled(Random rng) {
        var list = new ArrayList<Card>();
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                list.add(new Card(suit, rank));
            }
        }
        Collections.shuffle(list, rng);
        return new Deck(new ArrayDeque<>(list));
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }

    public DrawResult draw() {
        // cards가 비어있을 때: 빈 결과 반환
        if (cards.isEmpty()) {
            return new DrawResult(null, this);
        }

        // cards를 한장 뽑음
        Card top = cards.removeFirst();
        return new DrawResult(top, new Deck(cards));
    }

    public record DrawResult(Card card, Deck remaining) {
    }
}