package org.example.adapters.ui.board;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public final class BoardPanel extends JPanel implements BoardView {
    private final JLabel boardArea = new JLabel("", SwingConstants.CENTER);

    private final JButton up = new JButton("↑");
    private final JButton down = new JButton("↓");
    private final JButton left = new JButton("←");
    private final JButton right = new JButton("→");

    public BoardPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel pad = new JPanel(new GridLayout(2, 3, 6, 6));

        pad.add(new JLabel());
        pad.add(up);
        pad.add(new JLabel());

        pad.add(left);
        pad.add(down);
        pad.add(right);

        add(boardArea, BorderLayout.CENTER);
        add(pad, BorderLayout.SOUTH);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }


    @Override
    public void render(BoardViewModel vm) {
        SwingUtilities.invokeLater(() -> {
            StringBuilder sb = new StringBuilder();

            // grid 생성
            char[][] grid = new char[vm.height()][vm.width()];

            // grid에 . 채우기
            for (int y = 0; y < vm.height(); y++) {
                for (int x = 0; x < vm.width(); x++) {
                    grid[y][x] = '.';
                }
            }

            // grid에 P 바꾸기
            for (Map.Entry<String, int[]> e : vm.pieces().entrySet()) {
                int x = e.getValue()[0];
                int y = e.getValue()[1];
                if (x >= 0 && y >= 0 && x < vm.width() && y < vm.height()) {
                    grid[y][x] = 'P';
                }
            }

            for (int y = 0; y < vm.height(); y++) {
                for (int x = 0; x < vm.width(); x++) {
                    sb.append(grid[y][x]).append(' ');
                }
                sb.append('\n'); // ✅ 줄바꿈 추가
            }
            boardArea.setText("<html><pre>" + sb + "</pre></html>");
        });
    }

    @Override
    public void onMoveUp(Runnable r) {
        up.addActionListener(e -> r.run());
    }

    @Override
    public void onMoveDown(Runnable r) {
        down.addActionListener(e -> r.run());
    }

    @Override
    public void onMoveLeft(Runnable r) {
        left.addActionListener(e -> r.run());
    }

    @Override
    public void onMoveRight(Runnable r) {
        right.addActionListener(e -> r.run());
    }
}