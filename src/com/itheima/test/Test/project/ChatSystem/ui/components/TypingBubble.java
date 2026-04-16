package com.itheima.test.Test.project.ChatSystem.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 正在输入动画气泡
 */
public class TypingBubble extends JComponent implements ActionListener {
    private final javax.swing.Timer animator;
    private int phase = 0;

    public TypingBubble() {
        setPreferredSize(new Dimension(70, 38));
        setMaximumSize(new Dimension(70, 38));
        animator = new javax.swing.Timer(300, this);
        animator.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        phase = (phase + 1) % 3;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 4, 66, 30, 18, 18);
        g2.setColor(new Color(0, 0, 0, 12));
        g2.drawRoundRect(0, 4, 66, 30, 18, 18);
        // dots
        int[] xs = {14, 28, 42};
        for (int i = 0; i < 3; i++) {
            int bounce = (i == phase) ? -4 : 0;
            g2.setColor(new Color(0xCC, 0xCC, 0xCC));
            g2.fillOval(xs[i] - 4, 17 + bounce, 8, 8);
        }
        g2.dispose();
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        animator.stop();
    }
}
