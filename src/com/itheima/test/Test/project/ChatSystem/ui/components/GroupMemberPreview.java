package com.itheima.test.Test.project.ChatSystem.ui.components;

import com.itheima.test.Test.project.ChatSystem.model.Contact;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * 群成员头像预览组件
 * 显示前几个成员的头像，超出显示...
 */
public class GroupMemberPreview extends JPanel {

    private static final int MAX_VISIBLE_MEMBERS = 4; // 最多显示的头像数
    private static final int AVATAR_SIZE = 24;
    private static final int AVATAR_OVERLAP = 8; // 头像重叠像素

    public GroupMemberPreview(List<Contact.GroupMember> members) {
        setOpaque(false);
        setLayout(null); // 使用绝对布局实现重叠效果

        int visibleCount = Math.min(members.size(), MAX_VISIBLE_MEMBERS);
        int width = AVATAR_SIZE + (visibleCount - 1) * (AVATAR_SIZE - AVATAR_OVERLAP);
        if (members.size() > MAX_VISIBLE_MEMBERS) {
            width += 30; // 为"..."预留空间
        }
        setPreferredSize(new Dimension(width, AVATAR_SIZE));
        setMaximumSize(new Dimension(width, AVATAR_SIZE));

        // 添加成员头像
        for (int i = 0; i < visibleCount; i++) {
            Contact.GroupMember member = members.get(i);
            AvatarLabel avatar = new AvatarLabel(member.getInitial(), member.getColor(), AVATAR_SIZE);
            avatar.setBounds(i * (AVATAR_SIZE - AVATAR_OVERLAP), 0, AVATAR_SIZE, AVATAR_SIZE);
            add(avatar);
        }

        // 如果成员过多，显示"..."
        if (members.size() > MAX_VISIBLE_MEMBERS) {
            JLabel moreLabel = new JLabel("...");
            moreLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
            moreLabel.setForeground(new Color(0x99, 0x99, 0x99));
            moreLabel.setBounds(visibleCount * (AVATAR_SIZE - AVATAR_OVERLAP) + 4, 0, 24, AVATAR_SIZE);
            add(moreLabel);
        }
    }
}
