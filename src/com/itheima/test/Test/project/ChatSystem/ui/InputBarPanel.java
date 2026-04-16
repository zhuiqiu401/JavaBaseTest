package com.itheima.test.Test.project.ChatSystem.ui;

import com.itheima.test.Test.project.ChatSystem.ui.components.RoundPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

/**
 * 输入框面板
 */
public class InputBarPanel extends JPanel {

    private static final Color BG_INPUT = Color.WHITE;
    private static final Color COLOR_DIVIDER = new Color(0xF0, 0xF0, 0xF0);
    private static final Color COLOR_PRIMARY = new Color(0x63, 0x66, 0xF1);
    private static final Font FONT_PLAIN_14 = new Font("微软雅黑", Font.PLAIN, 14);

    private JTextArea inputArea;
    private Consumer<String> onSendMessage;

    public InputBarPanel(Consumer<String> onSendMessage) {
        this.onSendMessage = onSendMessage;
        setLayout(new BorderLayout());
        setBackground(BG_INPUT);
        setBorder(new MatteBorder(1, 0, 0, 0, COLOR_DIVIDER));

        buildUI();
    }

    private void buildUI() {
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 6));
        toolbar.setOpaque(false);
        String[] tools = {"😊", "🖼️", "📎", "{ }"};
        String[] tips = {"表情", "图片", "文件", "代码片段"};
        for (int i = 0; i < tools.length; i++) {
            JButton tb = new JButton(tools[i]);
            tb.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
            tb.setBorderPainted(false);
            tb.setContentAreaFilled(false);
            tb.setFocusPainted(false);
            tb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tb.setToolTipText(tips[i]);
            final int idx = i;
            tb.addActionListener(e -> {
                if (idx == 0) {
                    inputArea.append("😊");
                    inputArea.requestFocus();
                } else if (idx == 3) {
                    inputArea.append("```\n// 粘贴代码\n```");
                    inputArea.requestFocus();
                } else {
                    showToast(tips[idx] + " 功能开发中…");
                }
            });
            toolbar.add(tb);
        }
        add(toolbar, BorderLayout.NORTH);

        // Input row
        JPanel inputRow = new JPanel(new BorderLayout(10, 0));
        inputRow.setOpaque(false);
        inputRow.setBorder(new EmptyBorder(0, 12, 12, 12));

        inputArea = new JTextArea(2, 1);
        inputArea.setFont(FONT_PLAIN_14);
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        inputArea.setBackground(new Color(0xF5, 0xF5, 0xF7));
        inputArea.setForeground(new Color(0x22, 0x22, 0x22));
        inputArea.setCaretColor(COLOR_PRIMARY);

        RoundPanel inputWrap = new RoundPanel(12);
        inputWrap.setBackground(new Color(0xF5, 0xF5, 0xF7));
        inputWrap.setLayout(new BorderLayout());
        inputWrap.add(inputArea);

        // Enter sends, Shift+Enter newline
        inputArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && !e.isShiftDown()) {
                    e.consume();
                    sendMessage();
                }
            }
        });

        JButton sendBtn = new JButton("➤") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = isEnabled()
                        ? (getModel().isPressed() ? new Color(0x4F, 0x46, 0xE5)
                        : (getModel().isRollover() ? new Color(0x55, 0x58, 0xF5) : COLOR_PRIMARY))
                        : new Color(0xD1, 0xD5, 0xDB);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        sendBtn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setPreferredSize(new Dimension(44, 44));
        sendBtn.setBorderPainted(false);
        sendBtn.setContentAreaFilled(false);
        sendBtn.setFocusPainted(false);
        sendBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sendBtn.addActionListener(e -> sendMessage());

        inputRow.add(inputWrap, BorderLayout.CENTER);
        inputRow.add(sendBtn, BorderLayout.EAST);
        add(inputRow, BorderLayout.CENTER);
    }

    private void sendMessage() {
        String text = inputArea.getText().trim();
        if (text.isEmpty()) return;

        if (onSendMessage != null) {
            onSendMessage.accept(text);
        }
        inputArea.setText("");
    }

    private void showToast(String text) {
        // 简单的提示，实际应用中可以使用更复杂的Toast实现
        JOptionPane.showMessageDialog(this, text, "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    public void requestFocusOnInput() {
        inputArea.requestFocus();
    }

    public JTextArea getInputArea() {
        return inputArea;
    }
}
