package com.itheima.test.Test.project.ChatSystem2.UI;

import com.itheima.test.Test.project.ChatSystem2.Server.ClientConstant;
import com.itheima.test.Test.project.ChatSystem2.Tool.ColorPrint;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class ClientChatFrame extends JFrame {

    // 使用 JTextPane 替代 JTextArea 以支持彩色文本
    private JTextPane smsContentPane;
    private StyledDocument smsDoc;
    private JTextArea smsSend = new JTextArea(4, 40);
    public JList<String> onLineUsers = new JList<>();
    private JButton sendBn = new JButton("发送");

    // 样式定义
    private Style selfStyle;      // 自己发送的消息 - 蓝色
    private Style otherStyle;     // 他人消息 - 黑色
    private Style systemStyle;    // 系统消息 - 绿色
    private Style timeStyle;      // 时间戳 - 灰色

    public ClientChatFrame(String allClientNames) {
        initView();
        this.setVisible(true);
        onLineUsers.setListData(allClientNames.split(","));
    }

    private void initView() {
        // 窗口基础配置
        this.setSize(700, 600);
        this.setLayout(new BorderLayout());
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);

        // 窗口背景色
        this.getContentPane().setBackground(new Color(0xf0, 0xf0, 0xf0));

        // 全局字体
        Font font = new Font("微软雅黑", Font.PLAIN, 14);

        // ---------------------- 消息内容区配置 (JTextPane) ----------------------
        smsContentPane = new JTextPane();
        smsContentPane.setFont(font);
        smsContentPane.setBackground(new Color(0xdd, 0xdd, 0xdd));
        smsContentPane.setEditable(false);
        smsDoc = smsContentPane.getStyledDocument();
        initStyles();

        // ---------------------- 消息输入框配置 ----------------------
        smsSend.setFont(font);
        smsSend.setWrapStyleWord(true);
        smsSend.setLineWrap(true);

        // ---------------------- 在线用户列表配置 ----------------------
        onLineUsers.setFont(font);
        onLineUsers.setFixedCellWidth(120);
        onLineUsers.setVisibleRowCount(13);

        // ---------------------- 底部面板 ----------------------
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(0xf0, 0xf0, 0xf0));

        JScrollPane smsSendScrollPane = new JScrollPane(smsSend);
        smsSendScrollPane.setBorder(BorderFactory.createEmptyBorder());
        smsSendScrollPane.setPreferredSize(new Dimension(500, 50));

        sendBn.setBackground(Color.decode("#007BFF"));
        sendBn.setForeground(Color.WHITE);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        btns.setBackground(new Color(0xf0, 0xf0, 0xf0));
        btns.add(sendBn);

        bottomPanel.add(smsSendScrollPane, BorderLayout.CENTER);
        bottomPanel.add(btns, BorderLayout.EAST);

        // ---------------------- 在线用户列表滚动面板 ----------------------
        JScrollPane userListScrollPane = new JScrollPane(onLineUsers);
        userListScrollPane.setBorder(BorderFactory.createEmptyBorder());
        userListScrollPane.setPreferredSize(new Dimension(120, 500));

        // ---------------------- 消息内容区滚动面板 ----------------------
        JScrollPane smsContentScrollPane = new JScrollPane(smsContentPane);
        smsContentScrollPane.setBorder(BorderFactory.createEmptyBorder());

        // ---------------------- 窗口组件布局 ----------------------
        this.add(smsContentScrollPane, BorderLayout.CENTER);
        this.add(bottomPanel, BorderLayout.SOUTH);
        this.add(userListScrollPane, BorderLayout.EAST);
        smsSend.setBorder(BorderFactory.createSoftBevelBorder(1, Color.GRAY, Color.BLACK));
        smsSend.addKeyListener(new KeyAdapter()
        {
            @Override
            public void keyPressed(KeyEvent e)
            {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && !e.isShiftDown())
                {
                    e.consume();
                    ClientConstant.clientWriter.sendGroupChat(ClientConstant.nickname, smsSend.getText());
                    smsSend.setText("");
                }
            }
        });
        sendBn.addActionListener(e -> {
            ClientConstant.clientWriter.sendGroupChat(ClientConstant.nickname,smsSend.getText());
            smsSend.setText("");
        });
    }

    /**
     * 初始化文本样式
     */
    private void initStyles() {
        // 自己的消息 - 蓝色
        selfStyle = smsDoc.addStyle("self", null);
        StyleConstants.setFontFamily(selfStyle, "微软雅黑");
        StyleConstants.setFontSize(selfStyle, 14);
        StyleConstants.setForeground(selfStyle, new Color(0x00, 0x7B, 0xFF));

        // 他人消息 - 黑色
        otherStyle = smsDoc.addStyle("other", null);
        StyleConstants.setFontFamily(otherStyle, "微软雅黑");
        StyleConstants.setFontSize(otherStyle, 14);
        StyleConstants.setForeground(otherStyle, new Color(0x33, 0x33, 0x33));

        // 系统消息 - 绿色
        systemStyle = smsDoc.addStyle("system", null);
        StyleConstants.setFontFamily(systemStyle, "微软雅黑");
        StyleConstants.setFontSize(systemStyle, 14);
        StyleConstants.setForeground(systemStyle, new Color(0x28, 0xa7, 0x45));

        // 时间戳 - 灰色
        timeStyle = smsDoc.addStyle("time", null);
        StyleConstants.setFontFamily(timeStyle, "微软雅黑");
        StyleConstants.setFontSize(timeStyle, 12);
        StyleConstants.setForeground(timeStyle, new Color(0x88, 0x88, 0x88));
    }

    /**
     * 添加消息到显示区（带颜色）
     * @param message 消息内容
     * @param isSelf 是否是自己发送的
     */
    public void appendMessage(String message, boolean isSelf) {
        SwingUtilities.invokeLater(() -> {
            try {
                Style style = isSelf ? selfStyle : otherStyle;
                smsDoc.insertString(smsDoc.getLength(), message + "\n", style);
                smsContentPane.setCaretPosition(smsDoc.getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * 添加系统消息（绿色）
     */
    public void appendSystemMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            try {
                smsDoc.insertString(smsDoc.getLength(), "[系统] " + message + "\n", systemStyle);
                smsContentPane.setCaretPosition(smsDoc.getLength());
            } catch (BadLocationException e) {
                ColorPrint.printMsg(ColorPrint.ColorPrintType.RED, "ClientChatFrame", "Error: " + e.getMessage());

            }
        });
    }

    /**
     * 添加带时间戳的消息
     */
    public void appendMessageWithTime(String sender, String message, boolean isSelf) {
        SwingUtilities.invokeLater(() -> {
            try {
                String time = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
                smsDoc.insertString(smsDoc.getLength(), "[" + time + "] ", timeStyle);
                Style style = isSelf ? selfStyle : otherStyle;
                smsDoc.insertString(smsDoc.getLength(), sender + ": " + message + "\n", style);
                smsContentPane.setCaretPosition(smsDoc.getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    public static void main(String[] args) {
        ClientChatFrame frame = new ClientChatFrame("user1,user2,user3");
        // 测试彩色文本
        frame.appendSystemMessage("欢迎来到聊天室！");
        frame.appendMessageWithTime("张三", "大家好！", false);
        frame.appendMessageWithTime("我", "你好，张三！", true);
        frame.appendMessageWithTime("李四", "这是一条测试消息", false);
    }
}