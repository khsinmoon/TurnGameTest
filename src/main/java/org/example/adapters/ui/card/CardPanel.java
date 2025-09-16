package org.example.adapters.ui.card;

import javax.swing.*;
import java.awt.*;

public final class CardPanel extends JPanel implements CardView {
    private final JButton drawBtn = new JButton("Draw");
    private final JLabel label = new JLabel("(no card)", SwingConstants.CENTER);

    public CardPanel() {
        setLayout(new BorderLayout(8, 8));
        add(label, BorderLayout.CENTER);
        add(drawBtn, BorderLayout.SOUTH);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    @Override
    public void render(CardViewModel vm) {
        SwingUtilities.invokeLater(() -> {
            label.setText(vm.label());
            drawBtn.setEnabled(vm.canDraw());
        });
    }

    //todo 삭제
    @Override
    public void onDrawClicked(Runnable action) {
        drawBtn.addActionListener(e -> action.run());
    }
}