package com.itheima.test.Test.project.ChatSystem.ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * 圆角搜索输入框
 */
public class RoundTextField extends JTextField {
    private final String placeholder;
    private static final Font FONT_PLAIN_13 = new Font("微软雅黑", Font.PLAIN, 13);

    public RoundTextField(String placeholder, int cols) {
        super(cols);
        this.placeholder = placeholder;
        setOpaque(false);
        setBorder(new EmptyBorder(6, 28, 6, 10));
        setFont(FONT_PLAIN_13);
        setBackground(new Color(0xFF, 0xFF, 0xFF, 20));
        setForeground(new Color(0xCC, 0xCC, 0xCC));
        setCaretColor(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0xFF, 0xFF, 0xFF, 20));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        super.paintComponent(g2);
        if (getText().isEmpty()) {
            g2.setFont(FONT_PLAIN_13);
            g2.setColor(new Color(0x66, 0x66, 0x66));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, 10, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}
