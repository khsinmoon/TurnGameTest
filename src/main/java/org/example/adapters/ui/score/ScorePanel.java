package org.example.adapters.ui.score;

import org.example.adapters.ui.Join.JoinViewModel;

import javax.swing.*;
import java.awt.*;

public final class ScorePanel extends JPanel implements ScoreView {
    private final JLabel label = new JLabel("P1: -  |  P2: -", SwingConstants.CENTER);

    public ScorePanel() {
        setLayout(new BorderLayout());
        add(label, BorderLayout.CENTER);
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    @Override
    public void render(ScoreViewModel vm) {
        // 표시 전용이므로 컨트롤러는 필요 없음
        SwingUtilities.invokeLater(() -> label.setText(vm.label()));
    }

    @Override
    public void render(JoinViewModel vm) {
        SwingUtilities.invokeLater(() -> label.setText(vm.label()));
    }
}