package com.itheima.test.Test.project.ChatSystem.ui.components;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/**
 * 自定义滚动条样式
 */
public class ScrollBarUI {

    /**
     * 深色滚动条（用于侧边栏）
     */
    public static class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xFF, 0xFF, 0xFF, 25);
            trackColor = new Color(0, 0, 0, 0);
        }

        @Override
        protected JButton createDecreaseButton(int o) {
            return invisibleButton();
        }

        @Override
        protected JButton createIncreaseButton(int o) {
            return invisibleButton();
        }

        private JButton invisibleButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setVisible(false);
            return b;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 4, 4);
            g2.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        }
    }

    /**
     * 浅色滚动条（用于聊天区域）
     */
    public static class LightScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xDD, 0xDD, 0xDD);
            trackColor = new Color(0, 0, 0, 0);
        }

        @Override
        protected JButton createDecreaseButton(int o) {
            return invisibleButton();
        }

        @Override
        protected JButton createIncreaseButton(int o) {
            return invisibleButton();
        }

        private JButton invisibleButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setVisible(false);
            return b;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 4, 4);
            g2.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        }
    }
}
