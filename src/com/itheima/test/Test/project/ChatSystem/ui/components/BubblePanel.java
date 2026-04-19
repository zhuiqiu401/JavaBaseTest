package com.itheima.test.Test.project.ChatSystem.ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * 圆角消息气泡组件
 */
public class BubblePanel extends JPanel {
    private final String text;
    private final boolean isMe;
    private static final int PADDING = 10;
    private static final int RADIUS = 18;
    private static final int MAX_WIDTH = 340;

    // 颜色配置
    private static final Color COLOR_BUBBLE_ME = new Color(0x63, 0x66, 0xF1);
    private static final Color COLOR_BUBBLE_THEM = Color.WHITE;
    private static final Font FONT_PLAIN_14 = new Font("微软雅黑", Font.PLAIN, 14);

    public BubblePanel(String text, boolean isMe) {
        this.text = text;
        this.isMe = isMe;
        setOpaque(false);
        setBorder(new EmptyBorder(PADDING, PADDING + 4, PADDING, PADDING + 4));
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(FONT_PLAIN_14);
        int availW = MAX_WIDTH - PADDING * 2 - 8;

        // 计算实际需要多少行
        int lines = calculateLines(fm, text, availW);

        // 计算实际宽度（取内容宽度和最大宽度的较小值）
        int textWidth = fm.stringWidth(text);
        int w = Math.min(textWidth + PADDING * 2 + 12, MAX_WIDTH);

        // 计算高度
        int h = lines * (fm.getHeight() + 2) + PADDING * 2 + 4;

        return new Dimension(w, h);
    }

    /**
     * 计算文本需要多少行
     */
    private int calculateLines(FontMetrics fm, String text, int maxWidth) {
        if (text == null || text.isEmpty()) {
            return 1;
        }

        int lines = 1;
        int currentLineWidth = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c == '\n') {
                lines++;
                currentLineWidth = 0;
            } else {
                int charWidth = fm.charWidth(c);
                if (currentLineWidth + charWidth > maxWidth) {
                    lines++;
                    currentLineWidth = charWidth;
                } else {
                    currentLineWidth += charWidth;
                }
            }
        }

        return lines;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int cornerTip = 4;

        // Build rounded rect with one small corner
        RoundRectangle2D rr = new RoundRectangle2D.Float(0, 0, w, h, RADIUS, RADIUS);
        if (isMe) {
            g2.setColor(COLOR_BUBBLE_ME);
            g2.fill(rr);
            // flatten bottom-right
            g2.fillRect(w - RADIUS, h - RADIUS, RADIUS, RADIUS);
            g2.fillRoundRect(w - RADIUS - cornerTip, h - RADIUS, RADIUS, RADIUS, cornerTip, cornerTip);
        } else {
            g2.setColor(COLOR_BUBBLE_THEM);
            g2.fill(rr);
            g2.setColor(new Color(0, 0, 0, 15));
            g2.draw(rr);
            g2.setColor(COLOR_BUBBLE_THEM);
            g2.fillRect(0, h - RADIUS, RADIUS, RADIUS);
        }

        // Draw text with wrapping
        g2.setFont(FONT_PLAIN_14);
        g2.setColor(isMe ? Color.WHITE : new Color(0x22, 0x22, 0x22));
        drawWrappedText(g2, text, PADDING + 4, PADDING + getFontMetrics(FONT_PLAIN_14).getAscent(), w - PADDING * 2 - 8);
        g2.dispose();
    }

    private void drawWrappedText(Graphics2D g2, String text, int x, int y, int maxW) {
        FontMetrics fm = g2.getFontMetrics();
        StringBuilder line = new StringBuilder();
        int curY = y;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\n') {
                g2.drawString(line.toString(), x, curY);
                line.setLength(0);
                curY += fm.getHeight() + 2;
            } else {
                line.append(c);
                if (fm.stringWidth(line.toString()) > maxW) {
                    line.deleteCharAt(line.length() - 1);
                    g2.drawString(line.toString(), x, curY);
                    line.setLength(0);
                    line.append(c);
                    curY += fm.getHeight() + 2;
                }
            }
        }
        if (!line.isEmpty())
        {
            g2.drawString(line.toString(), x, curY);
        }
    }
}
