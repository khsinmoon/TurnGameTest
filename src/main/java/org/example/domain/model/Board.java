package org.example.domain.model;

import java.util.HashMap;
import java.util.Map;

public record Board(int width, int height, Map<String, Piece> pieces) {
    public Board {
        pieces = Map.copyOf(pieces); // 불변화
    }

    public static Board withSinglePiece(int w, int h, String id, int x, int y) {
        var map = new HashMap<String, Piece>();
        map.put(id, new Piece(id, new Position(x, y)));
        return new Board(w, h, map);
    }

    public Piece piece(String id) {
        return pieces.get(id);
    }

    public Board move(String id, Position to) {
        var p = pieces.get(id);
        if (p == null) return this;
        var newMap = new HashMap<>(pieces);
        newMap.put(id, new Piece(id, to));
        return new Board(width, height, newMap);
    }
}
