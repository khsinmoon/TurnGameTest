package org.example.adapters.ui.dice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

public final class DicePanel extends JPanel implements DiceView {
    private static final Logger log = LoggerFactory.getLogger(DicePanel.class);

    private JButton endTurnBtn = new JButton("End Turn");
    private final JButton rollBtn = new JButton("Roll");
    private final JLabel valueLbl = new JLabel("-", SwingConstants.CENTER);

    public DicePanel() {
        setLayout(new BorderLayout(8, 8));
        add(valueLbl, BorderLayout.NORTH);
        add(rollBtn, BorderLayout.CENTER);
        add(endTurnBtn, BorderLayout.SOUTH);
        valueLbl.setFont(valueLbl.getFont().deriveFont(Font.BOLD, 24f));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    @Override
    public void render(DiceViewModel vm) {
        SwingUtilities.invokeLater(() -> {
            log.info("render 진행: canRoll: {} ", vm.canRoll());
            log.info("render 진행: label {} ", vm.label());
            rollBtn.setEnabled(vm.canRoll());
            valueLbl.setText(vm.label());
        });
    }

    // Roll 버튼 이벤트 등록
    @Override
    public void onRollClicked(Runnable r) {
        rollBtn.addActionListener(e -> r.run());
    }

    @Override
    public void onEndTurnBtn(Runnable r) {
        endTurnBtn.addActionListener(e -> r.run());
    }
}
