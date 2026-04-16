package com.itheima.test.Test.project.ChatSystem.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;

/**
 * 编辑个人资料对话框
 */
public class EditProfileDialog extends JDialog {

    private static final Color COLOR_PRIMARY = new Color(0x63, 0x66, 0xF1);
    private static final Font FONT_BOLD_16 = new Font("微软雅黑", Font.BOLD, 16);
    private static final Font FONT_PLAIN_14 = new Font("微软雅黑", Font.PLAIN, 14);

    private JTextField nicknameField;
    private Consumer<String> onSave;

    public EditProfileDialog(JFrame parent, String currentNickname, Consumer<String> onSave) {
        super(parent, "编辑资料", true);
        this.onSave = onSave;

        setSize(320, 200);
        setLocationRelativeTo(parent);
        setResizable(false);

        buildUI(currentNickname);
    }

    private void buildUI(String currentNickname) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(24, 32, 24, 32));
        panel.setBackground(Color.WHITE);

        // 标题
        JLabel title = new JLabel("修改昵称");
        title.setFont(FONT_BOLD_16);
        title.setForeground(new Color(0x11, 0x11, 0x11));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(20));

        // 昵称输入
        JLabel nickLabel = new JLabel("昵称");
        nickLabel.setFont(FONT_PLAIN_14);
        nickLabel.setForeground(new Color(0x66, 0x66, 0x66));
        nickLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(nickLabel);
        panel.add(Box.createVerticalStrut(8));

        nicknameField = new JTextField(currentNickname, 20);
        nicknameField.setFont(FONT_PLAIN_14);
        nicknameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE0, 0xE0, 0xE0), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        nicknameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        nicknameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        panel.add(nicknameField);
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

        // 保存按钮
        JButton saveBtn = new JButton("保存") {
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
        saveBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setPreferredSize(new Dimension(100, 40));
        saveBtn.setBorderPainted(false);
        saveBtn.setContentAreaFilled(false);
        saveBtn.setFocusPainted(false);
        saveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveBtn.addActionListener(e -> doSave());
        btnPanel.add(saveBtn);

        panel.add(btnPanel);

        // 回车保存
        nicknameField.addActionListener(e -> doSave());

        add(panel);
    }

    private void doSave() {
        String nickname = nicknameField.getText().trim();

        if (nickname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "昵称不能为空", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (nickname.length() > 20) {
            JOptionPane.showMessageDialog(this, "昵称不能超过20个字符", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 调用保存回调
        if (onSave != null) {
            onSave.accept(nickname);
        }

        dispose();
    }

    public static void show(JFrame parent, String currentNickname, Consumer<String> onSave) {
        EditProfileDialog dialog = new EditProfileDialog(parent, currentNickname, onSave);
        dialog.setVisible(true);
    }
}
