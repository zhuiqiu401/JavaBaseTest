package com.itheima.test.Test.project.ChatSystem.ui;

import com.itheima.test.Test.project.ChatSystem.model.Contact;
import com.itheima.test.Test.project.ChatSystem.model.Message;
import com.itheima.test.Test.project.ChatSystem.ui.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.function.Consumer;

/**
 * 聊天区域面板
 */
public class ChatPanel extends JPanel {

    // 颜色主题
    private static final Color BG_MAIN = new Color(0xFA, 0xFA, 0xFA);
    private static final Color BG_HEADER = Color.WHITE;
    private static final Color COLOR_DIVIDER = new Color(0xF0, 0xF0, 0xF0);
    private static final Color COLOR_PRIMARY = new Color(0x63, 0x66, 0xF1);
    private static final Color COLOR_ONLINE = new Color(0x22, 0xC5, 0x5E);
    private static final Color COLOR_AWAY = new Color(0xF5, 0x9E, 0x0B);
    private static final Color COLOR_OFFLINE = new Color(0x9C, 0xA3, 0xAF);
    private static final Font FONT_BOLD_16 = new Font("微软雅黑", Font.BOLD, 16);
    private static final Font FONT_PLAIN_14 = new Font("微软雅黑", Font.PLAIN, 14);
    private static final Font FONT_PLAIN_12 = new Font("微软雅黑", Font.PLAIN, 12);
    private static final Font FONT_PLAIN_11 = new Font("微软雅黑", Font.PLAIN, 11);

    private Contact activeContact;
    private JPanel messagesPanel;
    private JScrollPane messagesScroll;
    private JLabel chatTitleLabel;
    private JLabel chatStatusLabel;
    private AvatarLabel headerAvatar;
    private JPanel typingPanel;
    private JPanel titleBlock; // 保存 titleBlock 引用

    private Consumer<String> onSendMessage;
    private Consumer<String> onActionButtonClick;

    public ChatPanel(Consumer<String> onSendMessage, Consumer<String> onActionButtonClick) {
        this.onSendMessage = onSendMessage;
        this.onActionButtonClick = onActionButtonClick;
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);

        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_HEADER);
        header.setPreferredSize(new Dimension(0, 64));
        header.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_DIVIDER));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.setOpaque(false);
        headerAvatar = new AvatarLabel("", COLOR_PRIMARY, 40);
        chatTitleLabel = new JLabel("选择联系人");
        chatTitleLabel.setFont(FONT_BOLD_16);
        chatTitleLabel.setForeground(new Color(0x11, 0x11, 0x11));

        titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        chatStatusLabel = new JLabel("  ");
        chatStatusLabel.setFont(FONT_PLAIN_12);
        chatStatusLabel.setForeground(COLOR_ONLINE);
        titleBlock.add(chatTitleLabel);
        titleBlock.add(chatStatusLabel);

        left.add(headerAvatar);
        left.add(titleBlock);
        header.add(left, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 14));
        actions.setOpaque(false);
        actions.add(createIconButton("📞", "语音通话"));
        actions.add(createIconButton("📹", "视频通话"));
        actions.add(createIconButton("⋯", "更多"));
        header.add(actions, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Messages
        messagesPanel = new JPanel();
        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        messagesPanel.setBackground(BG_MAIN);
        messagesPanel.setBorder(new EmptyBorder(16, 16, 8, 16));

        messagesScroll = new JScrollPane(messagesPanel);
        messagesScroll.setBorder(null);
        messagesScroll.setBackground(BG_MAIN);
        messagesScroll.getViewport().setBackground(BG_MAIN);
        messagesScroll.getVerticalScrollBar().setUI(new ScrollBarUI.LightScrollBarUI());
        messagesScroll.getVerticalScrollBar().setPreferredSize(new Dimension(5, 0));
        // 设置滚动单位，加快滚动速度
        messagesScroll.getVerticalScrollBar().setUnitIncrement(16);
        messagesScroll.getVerticalScrollBar().setBlockIncrement(80);
        add(messagesScroll, BorderLayout.CENTER);

        // Input bar
        add(new InputBarPanel(onSendMessage), BorderLayout.SOUTH);
    }

    private JButton createIconButton(String icon, String tooltip) {
        JButton btn = new JButton(icon) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(0xED, 0xE9, 0xFE));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        btn.setPreferredSize(new Dimension(36, 36));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setToolTipText(tooltip);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            if (onActionButtonClick != null) {
                onActionButtonClick.accept(tooltip);
            }
        });
        return btn;
    }

    public void setActiveContact(Contact contact) {
        this.activeContact = contact;

        if (contact == null) {
            chatTitleLabel.setText("选择联系人");
            chatStatusLabel.setText("");
            headerAvatar.setInitial("");
            messagesPanel.removeAll();
            messagesPanel.revalidate();
            messagesPanel.repaint();
            return;
        }

        headerAvatar.setInitial(contact.getInitial());
        headerAvatar.setColor(contact.getColor());
        chatTitleLabel.setText(contact.getName());

        // 群聊显示成员预览，单聊显示在线状态
        if (contact.isGroup()) {
            updateGroupStatus(contact);
        } else {
            // 恢复 titleBlock 为默认状态
            if (titleBlock != null) {
                titleBlock.removeAll();
                titleBlock.add(chatTitleLabel);
                titleBlock.add(chatStatusLabel);
            }
            switch (contact.getStatus()) {
                case "online" -> {
                    chatStatusLabel.setText("● 在线");
                    chatStatusLabel.setForeground(COLOR_ONLINE);
                }
                case "away" -> {
                    chatStatusLabel.setText("● 离开");
                    chatStatusLabel.setForeground(COLOR_AWAY);
                }
                default -> {
                    chatStatusLabel.setText("● 离线");
                    chatStatusLabel.setForeground(COLOR_OFFLINE);
                }
            }
        }

        renderMessages();
    }

    /**
     * 更新群聊状态显示（成员预览）
     */
    private void updateGroupStatus(Contact group) {
        if (titleBlock == null) return;

        // 清空状态标签，使用自定义面板显示群成员
        chatStatusLabel.setText("");

        // 清空 titleBlock 并重新添加标题
        titleBlock.removeAll();
        titleBlock.add(chatTitleLabel);

        // 创建群成员预览面板
        JPanel memberPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        memberPanel.setOpaque(false);

        // 添加成员头像预览
        if (!group.getMembers().isEmpty()) {
            GroupMemberPreview preview = new GroupMemberPreview(group.getMembers());
            memberPanel.add(preview);
        }

        // 添加成员数量标签
        JLabel countLabel = new JLabel(group.getMembers().size() + " 人");
        countLabel.setFont(FONT_PLAIN_12);
        countLabel.setForeground(new Color(0x99, 0x99, 0x99));
        memberPanel.add(countLabel);

        // 添加查看所有成员按钮
        if (group.getMembers().size() > 4) {
            JButton viewAllBtn = new JButton("查看全部");
            viewAllBtn.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            viewAllBtn.setForeground(COLOR_PRIMARY);
            viewAllBtn.setBorderPainted(false);
            viewAllBtn.setContentAreaFilled(false);
            viewAllBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            viewAllBtn.addActionListener(e -> showAllMembersDialog(group));
            memberPanel.add(viewAllBtn);
        }

        titleBlock.add(memberPanel);
        titleBlock.revalidate();
        titleBlock.repaint();
    }

    /**
     * 显示所有成员对话框
     */
    private void showAllMembersDialog(Contact group) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "群成员 - " + group.getName(), true);
        dialog.setSize(300, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setBackground(Color.WHITE);

        // 标题
        JLabel title = new JLabel("群成员 (" + group.getMembers().size() + ")");
        title.setFont(FONT_BOLD_16);
        title.setForeground(new Color(0x11, 0x11, 0x11));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(16));

        // 成员列表
        for (Contact.GroupMember member : group.getMembers()) {
            JPanel memberRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
            memberRow.setOpaque(false);
            memberRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            memberRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

            AvatarLabel avatar = new AvatarLabel(member.getInitial(), member.getColor(), 32);
            JLabel nameLabel = new JLabel(member.getName());
            nameLabel.setFont(FONT_PLAIN_14);
            nameLabel.setForeground(new Color(0x22, 0x22, 0x22));

            memberRow.add(avatar);
            memberRow.add(nameLabel);
            panel.add(memberRow);
        }

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(scroll);

        dialog.setVisible(true);
    }

    public void renderMessages() {
        messagesPanel.removeAll();

        if (activeContact == null) {
            messagesPanel.revalidate();
            messagesPanel.repaint();
            return;
        }

        // Date divider
        messagesPanel.add(createDateDivider("今天"));

        java.util.List<Message> msgs = activeContact.getMessages();
        for (int i = 0; i < msgs.size(); i++) {
            Message msg = msgs.get(i);
            boolean hideAvatar = i > 0 && msgs.get(i - 1).isMe() == msg.isMe();
            messagesPanel.add(createMessageRow(msg, hideAvatar));
            messagesPanel.add(Box.createVerticalStrut(2));
        }

        messagesPanel.add(Box.createVerticalGlue());
        messagesPanel.revalidate();
        messagesPanel.repaint();

        // Scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = messagesScroll.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    private JPanel createDateDivider(String text) {
        JPanel simple = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        simple.setOpaque(false);
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(FONT_PLAIN_11);
        lbl.setForeground(new Color(0xAA, 0xAA, 0xAA));
        lbl.setPreferredSize(new Dimension(80, 16));
        simple.add(lbl);
        simple.setBorder(new EmptyBorder(8, 0, 12, 0));
        simple.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return simple;
    }

    private JPanel createMessageRow(Message msg, boolean hideAvatar) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 4, 0, 4);
        gbc.anchor = GridBagConstraints.NORTHWEST;

        // 判断是否是群聊消息，获取正确的头像和颜色
        String avatarInitial;
        Color avatarColor;

        if (msg.isMe()) {
            avatarInitial = "我";
            avatarColor = COLOR_PRIMARY;
        } else if (activeContact != null && activeContact.isGroup() && msg.getSender() != null) {
            // 群聊消息：根据发送者名称获取对应成员的头像和颜色
            Contact.GroupMember member = activeContact.getMemberByName(msg.getSender());
            if (member != null) {
                avatarInitial = member.getInitial();
                avatarColor = member.getColor();
            } else {
                // 发送者不在成员列表中，使用首字母
                avatarInitial = msg.getSender().substring(0, 1);
                avatarColor = activeContact.getColor();
            }
        } else {
            // 单聊消息
            avatarInitial = activeContact != null ? activeContact.getInitial() : "";
            avatarColor = activeContact != null ? activeContact.getColor() : COLOR_PRIMARY;
        }

        AvatarLabel avatar = new AvatarLabel(avatarInitial, avatarColor, 32);
        avatar.setVisible(!hideAvatar);

        // 内容面板
        JPanel contentCol = new JPanel();
        contentCol.setLayout(new BoxLayout(contentCol, BoxLayout.Y_AXIS));
        contentCol.setOpaque(false);

        // 显示发送者名称（群聊中对方的消息）
        if (!msg.isMe() && activeContact != null && activeContact.isGroup()
                && msg.getSender() != null && !hideAvatar) {
            JLabel sender = new JLabel(msg.getSender());
            sender.setFont(FONT_PLAIN_12);
            sender.setForeground(new Color(0x99, 0x99, 0x99));
            sender.setBorder(new EmptyBorder(0, 4, 2, 0));
            sender.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentCol.add(sender);
        }

        BubblePanel bubble = new BubblePanel(msg.getText(), msg.isMe());
        bubble.setAlignmentX(msg.isMe() ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
        contentCol.add(bubble);

        JLabel timeLabel = new JLabel((msg.isMe() ? "✔✔  " : "") + msg.getTime());
        timeLabel.setFont(FONT_PLAIN_11);
        timeLabel.setForeground(new Color(0xBB, 0xBB, 0xBB));
        timeLabel.setBorder(new EmptyBorder(2, 4, 0, 4));
        timeLabel.setAlignmentX(msg.isMe() ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
        contentCol.add(timeLabel);

        // 占位面板
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        spacer.setPreferredSize(new Dimension(40, 32));

        if (msg.isMe()) {
            // 我的消息: [弹性空间][spacer][内容][头像]
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            row.add(Box.createGlue(), gbc);

            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            row.add(spacer, gbc);
            row.add(contentCol, gbc);
            row.add(avatar, gbc);
        } else {
            // 对方消息: [头像][内容][spacer][弹性空间]
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            row.add(avatar, gbc);
            row.add(contentCol, gbc);
            row.add(spacer, gbc);

            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            row.add(Box.createGlue(), gbc);
        }

        row.setBorder(new EmptyBorder(2, 0, 2, 0));
        return row;
    }

    public void addTypingIndicator() {
        if (typingPanel != null || activeContact == null) return;

        typingPanel = new JPanel(new BorderLayout(8, 0));
        typingPanel.setOpaque(false);
        typingPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        AvatarLabel av = new AvatarLabel(activeContact.getInitial(), activeContact.getColor(), 32);
        TypingBubble tb = new TypingBubble();

        JPanel sp = new JPanel();
        sp.setOpaque(false);
        sp.setPreferredSize(new Dimension(40, 0));
        typingPanel.add(av, BorderLayout.WEST);
        typingPanel.add(tb, BorderLayout.CENTER);
        typingPanel.add(sp, BorderLayout.EAST);

        messagesPanel.add(Box.createVerticalStrut(2));
        messagesPanel.add(typingPanel);
        messagesPanel.revalidate();
        messagesPanel.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = messagesScroll.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    public void removeTypingIndicator() {
        if (typingPanel == null) return;
        messagesPanel.remove(typingPanel);
        typingPanel = null;
        messagesPanel.revalidate();
        messagesPanel.repaint();
    }

    public Contact getActiveContact() {
        return activeContact;
    }
}
