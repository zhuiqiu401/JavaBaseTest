package com.itheima.test.Test.project.ChatSystem.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;

/**
 * 创建群聊对话框
 */
public class CreateGroupDialog extends JDialog {

    private static final Color COLOR_PRIMARY = new Color(0x63, 0x66, 0xF1);
    private static final Font FONT_BOLD_16 = new Font("微软雅黑", Font.BOLD, 16);
    private static final Font FONT_PLAIN_14 = new Font("微软雅黑", Font.PLAIN, 14);

    private JTextField groupNameField;
    private Consumer<String> onCreate;

    public CreateGroupDialog(JFrame parent, Consumer<String> onCreate) {
        super(parent, "创建群聊", true);
        this.onCreate = onCreate;

        setSize(320, 200);
        setLocationRelativeTo(parent);
        setResizable(false);

        buildUI();
    }

    private void buildUI() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(24, 32, 24, 32));
        panel.setBackground(Color.WHITE);

        // 标题
        JLabel title = new JLabel("创建新群聊");
        title.setFont(FONT_BOLD_16);
        title.setForeground(new Color(0x11, 0x11, 0x11));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(20));

        // 群聊名称输入
        JLabel nameLabel = new JLabel("群聊名称");
        nameLabel.setFont(FONT_PLAIN_14);
        nameLabel.setForeground(new Color(0x66, 0x66, 0x66));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(nameLabel);
        panel.add(Box.createVerticalStrut(8));

        groupNameField = new JTextField(20);
        groupNameField.setFont(FONT_PLAIN_14);
        groupNameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE0, 0xE0, 0xE0), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        groupNameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        groupNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        panel.add(groupNameField);
        panel.add(Box.createVerticalStrut(20));

        // 按钮面板
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnPanel.setOpaque(false);
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 取消按钮
        JButton cancelBtn = new JButton("取消");
        cancelBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        cancelBtn.setForeground(new Color(0x66, 0x66, 0x66));
        cancelBtn.setPreferredSize(new Dimension(100, 40));
        cancelBtn.setBorderPainted(false);
        cancelBtn.setContentAreaFilled(false);
        cancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dispose());
        btnPanel.add(cancelBtn);

        // 创建按钮
        JButton createBtn = new JButton("创建") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? new Color(0x4F, 0x46, 0xE5)
                        : (getModel().isRollover() ? new Color(0x55, 0x58, 0xF5) : COLOR_PRIMARY));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        createBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        createBtn.setForeground(Color.WHITE);
        createBtn.setPreferredSize(new Dimension(100, 40));
        createBtn.setBorderPainted(false);
        createBtn.setContentAreaFilled(false);
        createBtn.setFocusPainted(false);
        createBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createBtn.addActionListener(e -> doCreate());
        btnPanel.add(createBtn);

        panel.add(btnPanel);

        // 回车创建
        groupNameField.addActionListener(e -> doCreate());

        add(panel);
    }

    private void doCreate() {
        String groupName = groupNameField.getText().trim();

        if (groupName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入群聊名称", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (groupName.length() > 20) {
            JOptionPane.showMessageDialog(this, "群聊名称不能超过20个字符", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 调用创建回调
        if (onCreate != null) {
            onCreate.accept(groupName);
        }

        dispose();
    }

    public static void show(JFrame parent, Consumer<String> onCreate) {
        CreateGroupDialog dialog = new CreateGroupDialog(parent, onCreate);
        dialog.setVisible(true);
    }
}
