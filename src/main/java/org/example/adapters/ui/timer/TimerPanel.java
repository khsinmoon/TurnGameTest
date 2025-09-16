package org.example.adapters.ui.timer;

import javax.swing.*;
import java.awt.*;

public final class TimerPanel extends JPanel implements TimerView {
    private final JLabel label = new JLabel("00:00 ⏸", SwingConstants.CENTER);
    private final JButton start10 = new JButton("시작");
    private final JButton pause = new JButton("중지");
    private final JButton resume = new JButton("재개");
    private final JButton reset = new JButton("다시");

    public TimerPanel() {
        setLayout(new BorderLayout(8, 8));

        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
        add(label, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER));
        controls.add(start10);
        controls.add(pause);
        controls.add(resume);
        controls.add(reset);

        add(controls, BorderLayout.SOUTH);

        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    @Override
    public void render(TimerViewModel vm) {
        SwingUtilities.invokeLater(() -> {
            label.setText(vm.label());
            pause.setEnabled(vm.running());
            resume.setEnabled(!vm.running() && vm.remainingSec() > 0);
        });
    }

    @Override
    public void onStart(Runnable r) {
        start10.addActionListener(e -> r.run());
    }

    @Override
    public void onPause(Runnable r) {
        pause.addActionListener(e -> r.run());
    }

    @Override
    public void onResume(Runnable r) {
        resume.addActionListener(e -> r.run());
    }

    @Override
    public void onReset(Runnable r) {
        reset.addActionListener(e -> r.run());
    }
}