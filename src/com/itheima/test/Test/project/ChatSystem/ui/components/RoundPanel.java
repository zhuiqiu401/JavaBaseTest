package com.itheima.test.Test.project.ChatSystem.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * 圆角容器面板
 */
public class RoundPanel extends JPanel {
    private final int radius;

    public RoundPanel(int radius) {
        this.radius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        g2.dispose();
    }
}
