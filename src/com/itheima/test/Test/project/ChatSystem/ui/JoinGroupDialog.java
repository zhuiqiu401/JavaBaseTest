package com.itheima.test.Test.project.ChatSystem.ui;

import com.itheima.test.Test.project.ChatSystem.model.Contact;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * 加入群聊对话框
 */
public class JoinGroupDialog extends JDialog {

    private static final Color COLOR_PRIMARY = new Color(0x63, 0x66, 0xF1);
    private static final Font FONT_BOLD_16 = new Font("微软雅黑", Font.BOLD, 16);
    private static final Font FONT_PLAIN_14 = new Font("微软雅黑", Font.PLAIN, 14);

    private JList<Contact> groupList;
    private Consumer<Contact> onJoin;

    public JoinGroupDialog(JFrame parent, List<Contact> availableGroups, Consumer<Contact> onJoin) {
        super(parent, "加入群聊", true);
        this.onJoin = onJoin;

        setSize(360, 400);
        setLocationRelativeTo(parent);
        setResizable(false);

        buildUI(availableGroups);
    }

    private void buildUI(List<Contact> availableGroups) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));
        panel.setBackground(Color.WHITE);

        // 标题
        JLabel title = new JLabel("选择群聊加入");
        title.setFont(FONT_BOLD_16);
        title.setForeground(new Color(0x11, 0x11, 0x11));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(20));

        // 群聊列表
        if (availableGroups.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无可加入的群聊");
            emptyLabel.setFont(FONT_PLAIN_14);
            emptyLabel.setForeground(new Color(0x99, 0x99, 0x99));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(emptyLabel);
        } else {
            groupList = new JList<>(availableGroups.toArray(new Contact[0]));
            groupList.setCellRenderer(new GroupListRenderer());
            groupList.setFont(FONT_PLAIN_14);
            groupList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            groupList.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            JScrollPane scroll = new JScrollPane(groupList);
            scroll.setBorder(BorderFactory.createLineBorder(new Color(0xE0, 0xE0, 0xE0), 1, true));
            scroll.setPreferredSize(new Dimension(0, 200));
            scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(scroll);
        }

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

        // 加入按钮
        JButton joinBtn = new JButton("加入") {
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
        joinBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        joinBtn.setForeground(Color.WHITE);
        joinBtn.setPreferredSize(new Dimension(100, 40));
        joinBtn.setBorderPainted(false);
        joinBtn.setContentAreaFilled(false);
        joinBtn.setFocusPainted(false);
        joinBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        joinBtn.addActionListener(e -> doJoin());
        btnPanel.add(joinBtn);

        panel.add(btnPanel);

        add(panel);
    }

    private void doJoin() {
        Contact selectedGroup = groupList.getSelectedValue();
        if (selectedGroup == null) {
            JOptionPane.showMessageDialog(this, "请选择一个群聊", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 调用加入回调
        if (onJoin != null) {
            onJoin.accept(selectedGroup);
        }

        dispose();
    }

    /**
     * 群聊列表渲染器
     */
    private static class GroupListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            if (value instanceof Contact group) {
                setText(group.getName() + " (" + group.getMembers().size() + "人)");
                setFont(new Font("微软雅黑", Font.PLAIN, 14));
                setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            }

            return this;
        }
    }

    public static void show(JFrame parent, List<Contact> availableGroups, Consumer<Contact> onJoin) {
        JoinGroupDialog dialog = new JoinGroupDialog(parent, availableGroups, onJoin);
        dialog.setVisible(true);
    }
}
