package com.itheima.test.Test.project.ChatSystem.ui;

import com.itheima.test.Test.project.ChatSystem.model.Contact;
import com.itheima.test.Test.project.ChatSystem.ui.components.AvatarLabel;
import com.itheima.test.Test.project.ChatSystem.ui.components.BadgeLabel;
import com.itheima.test.Test.project.ChatSystem.ui.components.RoundTextField;
import com.itheima.test.Test.project.ChatSystem.ui.components.ScrollBarUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 联系人列表面板
 */
public class ContactListPanel extends JPanel {

    // 颜色主题
    private static final Color BG_SIDEBAR = new Color(0x1A, 0x1D, 0x23);
    private static final Color COLOR_TEXT_LIGHT = new Color(0xE0, 0xE0, 0xE0);
    private static final Color COLOR_TEXT_DIM = new Color(0x66, 0x66, 0x66);
    private static final Color COLOR_PRIMARY = new Color(0x63, 0x66, 0xF1);
    private static final Font FONT_BOLD_14 = new Font("微软雅黑", Font.BOLD, 14);
    private static final Font FONT_PLAIN_12 = new Font("微软雅黑", Font.PLAIN, 12);
    private static final Font FONT_PLAIN_11 = new Font("微软雅黑", Font.PLAIN, 11);

    private List<Contact> contacts;
    private Contact activeContact;
    private JPanel contactListContainer;
    private Consumer<Contact> onContactSelected;
    private JLabel myNameLabel;
    private AvatarLabel myAvatarLabel;

    public ContactListPanel(List<Contact> contacts, Consumer<Contact> onContactSelected) {
        this.contacts = contacts != null ? contacts : new ArrayList<>();
        this.onContactSelected = onContactSelected;
        setLayout(new BorderLayout());
        setBackground(BG_SIDEBAR);
        setPreferredSize(new Dimension(265, 0));

        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BG_SIDEBAR);
        header.setBorder(new EmptyBorder(18, 14, 12, 14));

        JLabel title = new JLabel("💬  消息");
        title.setFont(new Font("微软雅黑", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(12));

        // Search box
        RoundTextField searchField = new RoundTextField("🔍  搜索联系人...", 12);
        searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        searchField.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterContacts(searchField.getText());
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterContacts(searchField.getText());
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
            }
        });
        header.add(searchField);

        add(header, BorderLayout.NORTH);

        // Contacts list
        contactListContainer = new JPanel();
        contactListContainer.setLayout(new BoxLayout(contactListContainer, BoxLayout.Y_AXIS));
        contactListContainer.setBackground(BG_SIDEBAR);

        JScrollPane scroll = new JScrollPane(contactListContainer);
        scroll.setBorder(null);
        scroll.setBackground(BG_SIDEBAR);
        scroll.getViewport().setBackground(BG_SIDEBAR);
        scroll.getVerticalScrollBar().setUI(new ScrollBarUI.DarkScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(4, 0));
        // 设置滚动单位，加快滚动速度
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setBlockIncrement(80);
        add(scroll, BorderLayout.CENTER);

        // Bottom user info
        JPanel me = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        me.setBackground(new Color(0x13, 0x15, 0x1A));
        myAvatarLabel = new AvatarLabel("我", COLOR_PRIMARY, 36);
        myNameLabel = new JLabel("未登录");
        myNameLabel.setFont(FONT_BOLD_14);
        myNameLabel.setForeground(COLOR_TEXT_LIGHT);
        me.add(myAvatarLabel);
        me.add(myNameLabel);
        add(me, BorderLayout.SOUTH);

        renderContactList("");
    }

    private void filterContacts(String keyword) {
        renderContactList(keyword.trim().isEmpty() || keyword.equals("🔍  搜索联系人...") ? "" : keyword);
    }

    public void renderContactList(String filter) {
        contactListContainer.removeAll();

        // Section label
        JLabel label = new JLabel("  最近");
        label.setFont(new Font("微软雅黑", Font.BOLD, 11));
        label.setForeground(new Color(0x55, 0x55, 0x55));
        label.setBorder(new EmptyBorder(8, 14, 4, 0));
        contactListContainer.add(label);

        for (Contact c : contacts) {
            if (!filter.isEmpty() && !c.getName().contains(filter)) continue;
            contactListContainer.add(createContactItem(c));
        }
        contactListContainer.revalidate();
        contactListContainer.repaint();
    }

    private JPanel createContactItem(Contact c) {
        JPanel item = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (activeContact != null && activeContact.getId() == c.getId()) {
                    g2.setColor(new Color(0x63, 0x66, 0xF1, 60));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        item.setOpaque(false);
        item.setBorder(new EmptyBorder(8, 10, 8, 10));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Avatar
        AvatarLabel avatar = new AvatarLabel(c.getInitial(), c.getColor(), 40);

        // Info
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        // 群聊显示人数
        String displayName = c.getName();
        if (c.isGroup()) {
            displayName = c.getName() + " (" + c.getMembers().size() + ")";
        }
        JLabel name = new JLabel(displayName);
        name.setFont(FONT_BOLD_14);
        name.setForeground(COLOR_TEXT_LIGHT);

        JLabel preview = new JLabel(c.getPreview());
        preview.setFont(FONT_PLAIN_12);
        preview.setForeground(COLOR_TEXT_DIM);

        info.add(name);
        info.add(Box.createVerticalStrut(2));
        info.add(preview);

        // Meta (time + badge)
        JPanel meta = new JPanel();
        meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));
        meta.setOpaque(false);
        meta.setAlignmentY(Component.TOP_ALIGNMENT);

        JLabel time = new JLabel(c.getTime());
        time.setFont(FONT_PLAIN_11);
        time.setForeground(COLOR_TEXT_DIM);

        meta.add(time);
        if (c.getUnread() > 0) {
            meta.add(Box.createVerticalStrut(4));
            BadgeLabel badge = new BadgeLabel(String.valueOf(c.getUnread()));
            meta.add(badge);
        }

        item.add(avatar, BorderLayout.WEST);
        item.add(info, BorderLayout.CENTER);
        item.add(meta, BorderLayout.EAST);

        // Click handler
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                setActiveContact(c);
                if (onContactSelected != null) {
                    onContactSelected.accept(c);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                item.setBackground(new Color(0xFF, 0xFF, 0xFF, 15));
                item.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                item.repaint();
            }
        });

        return item;
    }

    public void setActiveContact(Contact contact) {
        this.activeContact = contact;
        if (contact != null) {
            contact.setUnread(0);
        }
        renderContactList("");
    }

    public Contact getActiveContact() {
        return activeContact;
    }

    public void setContacts(List<Contact> contacts) {
        this.contacts = contacts != null ? contacts : new ArrayList<>();
        renderContactList("");
    }

    public List<Contact> getContacts() {
        return contacts;
    }

    public void updateContact(Contact contact) {
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).getId() == contact.getId()) {
                contacts.set(i, contact);
                renderContactList("");
                return;
            }
        }
    }

    /**
     * 更新当前用户信息显示
     */
    public void setCurrentUser(String nickname) {
        if (myNameLabel != null) {
            myNameLabel.setText(nickname);
        }
        if (myAvatarLabel != null && nickname != null && !nickname.isEmpty()) {
            myAvatarLabel.setInitial(nickname.substring(0, 1));
        }
    }
}
