package com.itheima.test.Test.project.ChatSystem.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * 角标组件（显示未读消息数）
 */
public class BadgeLabel extends JComponent {
    private final String text;
    private static final Color COLOR_PRIMARY = new Color(0x63, 0x66, 0xF1);

    public BadgeLabel(String text) {
        this.text = text;
        setPreferredSize(new Dimension(22, 16));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(COLOR_PRIMARY);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.setFont(new Font("微软雅黑", Font.BOLD, 10));
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (getWidth() - fm.stringWidth(text)) / 2;
        int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, tx, ty);
        g2.dispose();
    }
}
