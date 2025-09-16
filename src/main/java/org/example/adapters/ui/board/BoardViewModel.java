package org.example.adapters.ui.board;


import java.util.Map;

public record BoardViewModel(int width, int height, Map<String, int[]> pieces) { }