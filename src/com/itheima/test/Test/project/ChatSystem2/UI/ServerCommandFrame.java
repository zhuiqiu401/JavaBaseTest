package com.itheima.test.Test.project.ChatSystem2.UI;

import com.itheima.test.Test.project.ChatSystem2.Server.ServerCommandThread;
import com.itheima.test.Test.project.ChatSystem2.Server.ServerConstant;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 服务器控制台窗口 - 显示聊天消息和服务器命令
 */
public class ServerCommandFrame extends JFrame {

    // 消息显示区域
    private JTextArea messageArea;
    // 命令输入框
    private JTextField commandField;
    // 显示/隐藏群聊消息按钮
    private JToggleButton groupMsgToggleBtn;
    // 清除消息按钮
    private JButton clearBtn;
    // 是否显示群聊消息
    private boolean showGroupMessage = true;

    public ServerCommandFrame() {
        initView();
    }

    private void initView() {
        // 窗口基础设置
        this.setTitle("服务器控制台");
        this.setSize(800, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);

        // 主面板使用边界布局
        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(0x2b, 0x2b, 0x2b));

        // ==================== 顶部工具栏 ====================
        JPanel toolbarPanel = createToolbarPanel();
        mainPanel.add(toolbarPanel, BorderLayout.NORTH);

        // ==================== 中部消息显示区 ====================
        JScrollPane messageScrollPane = createMessageArea();
        mainPanel.add(messageScrollPane, BorderLayout.CENTER);

        // ==================== 底部命令输入区 ====================
        JPanel commandPanel = createCommandPanel();
        mainPanel.add(commandPanel, BorderLayout.SOUTH);
        this.add(mainPanel);
        this.setVisible(true);
    }

    /**
     * 创建顶部工具栏面板
     */
    private JPanel createToolbarPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBackground(new Color(0x3c, 0x3f, 0x41));
        panel.setBorder(new EmptyBorder(5, 10, 5, 10));

        // 显示/隐藏群聊消息按钮
        groupMsgToggleBtn = new JToggleButton("群聊消息: 开", true);
        groupMsgToggleBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        groupMsgToggleBtn.setForeground(Color.WHITE);
        groupMsgToggleBtn.setBackground(new Color(0x4a, 0x90, 0xd9));
        groupMsgToggleBtn.setFocusPainted(false);
        groupMsgToggleBtn.setBorderPainted(false);
        groupMsgToggleBtn.setPreferredSize(new Dimension(120, 30));
        groupMsgToggleBtn.addActionListener(this::toggleGroupMessage);

        // 清除消息按钮
        clearBtn = new JButton("清除消息");
        clearBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setBackground(new Color(0xe0, 0x6c, 0x75));
        clearBtn.setFocusPainted(false);
        clearBtn.setBorderPainted(false);
        clearBtn.setPreferredSize(new Dimension(100, 30));
        clearBtn.addActionListener(e -> clearMessages());

        // 服务器状态标签
        JLabel statusLabel = new JLabel("● 运行中");
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        statusLabel.setForeground(new Color(0x50, 0xc8, 0x78));

        panel.add(groupMsgToggleBtn);
        panel.add(clearBtn);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(statusLabel);

        return panel;
    }

    /**
     * 创建消息显示区域
     */
    private JScrollPane createMessageArea() {
        messageArea = new JTextArea();
        // 使用支持中文的字体
        messageArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        messageArea.setBackground(new Color(0x1e, 0x1e, 0x1e));
        messageArea.setForeground(new Color(0xcc, 0xcc, 0xcc));
        messageArea.setCaretColor(new Color(0xcc, 0xcc, 0xcc));
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(messageArea);
        scrollPane.setBorder(new LineBorder(new Color(0x3c, 0x3f, 0x41), 1));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // 自定义滚动条样式
        scrollPane.getVerticalScrollBar().setBackground(new Color(0x2b, 0x2b, 0x2b));
        scrollPane.getVerticalScrollBar().setUI(new DarkScrollBarUI());

        return scrollPane;
    }

    /**
     * 创建命令输入面板
     */
    private JPanel createCommandPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(new Color(0x2b, 0x2b, 0x2b));
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        // 命令提示标签
        JLabel promptLabel = new JLabel(">");
        promptLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        promptLabel.setForeground(new Color(0x4a, 0x90, 0xd9));

        // 命令输入框
        commandField = new JTextField();
        commandField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        commandField.setBackground(new Color(0x3c, 0x3f, 0x41));
        commandField.setForeground(Color.WHITE);
        commandField.setCaretColor(Color.WHITE);
        commandField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0x5a, 0x5a, 0x5a), 1),
                new EmptyBorder(8, 10, 8, 10)
        ));

        // 设置回车键执行命令
        commandField.addActionListener(this::executeCommand);

        // 提示文本
        commandField.setToolTipText("输入命令后按回车执行 (如: /list, /stop)");

        panel.add(promptLabel, BorderLayout.WEST);
        panel.add(commandField, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 切换群聊消息显示状态
     */
    private void toggleGroupMessage(ActionEvent e) {
        showGroupMessage = groupMsgToggleBtn.isSelected();
        if (showGroupMessage) {
            groupMsgToggleBtn.setText("群聊消息: 开");
            groupMsgToggleBtn.setBackground(new Color(0x4a, 0x90, 0xd9));
            appendSystemMessage("群聊消息显示已开启");
        } else {
            groupMsgToggleBtn.setText("群聊消息: 关");
            groupMsgToggleBtn.setBackground(new Color(0x80, 0x80, 0x80));
            appendSystemMessage("群聊消息显示已关闭");
        }
    }

    /**
     * 清除所有消息
     */
    private void clearMessages() {
        messageArea.setText("");
        appendSystemMessage("消息已清除");
    }

    /**
     * 执行命令
     */
    private void executeCommand(ActionEvent e) {
        String command = commandField.getText().trim();
        if (!command.isEmpty()) {
            appendCommandMessage(command);
            // TODO: 在这里处理命令逻辑
            // 例如: 解析命令并调用相应的服务器功能
            try
            {
                ServerConstant.serverCommandThread.executeCommand(command);
            } catch (Exception ex)
            {
                appendSystemMessage("命令执行失败: " + ex.getMessage());
            }
            commandField.setText("");
        }
    }

    /**
     * 添加系统消息到显示区域
     */
    public void appendSystemMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            String time = getCurrentTime();
            messageArea.append(String.format("[%s] [系统] %s\n", time, message));
            scrollToBottom();
        });
    }

    /**
     * 添加群聊消息到显示区域
     */
    public void appendGroupMessage(String sender, String message) {
        if (!showGroupMessage) return;

        SwingUtilities.invokeLater(() -> {
            String time = getCurrentTime();
            messageArea.append(String.format("[%s] [群聊] %s: %s\n", time, sender, message));
            scrollToBottom();
        });
    }

    /**
     * 添加私聊消息到显示区域
     */
    public void appendPrivateMessage(String sender, String receiver, String message) {
        SwingUtilities.invokeLater(() -> {
            String time = getCurrentTime();
            messageArea.append(String.format("[%s] [私聊] %s -> %s: %s\n", time, sender, receiver, message));
            scrollToBottom();
        });
    }

    /**
     * 添加命令消息到显示区域
     */
    private void appendCommandMessage(String command) {
        SwingUtilities.invokeLater(() -> {
            String time = getCurrentTime();
            messageArea.append(String.format("[%s] [命令] > %s\n", time, command));
            scrollToBottom();
        });
    }

    /**
     * 滚动到底部
     */
    private void scrollToBottom() {
        messageArea.setCaretPosition(messageArea.getDocument().getLength());
    }

    /**
     * 获取当前时间
     */
    private String getCurrentTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    /**
     * 深色滚动条UI
     */
    private static class DarkScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = new Color(0x5a, 0x5a, 0x5a);
            this.trackColor = new Color(0x2b, 0x2b, 0x2b);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            return button;
        }
    }

    // ==================== 测试入口 ====================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ServerCommandFrame frame = new ServerCommandFrame();
            frame.setVisible(true);

            // 测试数据
            frame.appendSystemMessage("服务器启动成功，等待客户端连接...");
            frame.appendSystemMessage("当前在线人数: 0");

            // 模拟收到消息
            new Timer(2000, e -> {
                frame.appendGroupMessage("用户" + (int)(Math.random() * 100), "这是一条测试消息");
            }).start();
        });
    }
}
