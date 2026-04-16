package com.itheima.test.Test.project.ChatSystem.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * 头像组件
 */
public class AvatarLabel extends JComponent {
    private String initial;
    private Color color;
    private final int size;

    public AvatarLabel(String initial, Color color, int size) {
        this.initial = initial;
        this.color = color;
        this.size = size;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    public void setInitial(String s) {
        this.initial = s;
        repaint();
    }

    public void setColor(Color c) {
        this.color = c;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(color);
        g2.fillOval(0, 0, size, size);
        g2.setFont(new Font("微软雅黑", Font.BOLD, size / 3 + 2));
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (size - fm.stringWidth(initial)) / 2;
        int ty = (size - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(initial, tx, ty);
        g2.dispose();
    }
}
