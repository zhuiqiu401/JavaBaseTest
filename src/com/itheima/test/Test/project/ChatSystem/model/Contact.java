package com.itheima.test.Test.project.ChatSystem.model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * 联系人实体类（支持群聊）
 */
public class Contact {
    private int id;
    private String name;
    private String initial;
    private String status; // online, away, offline
    private String preview;
    private String time;
    private Color color;
    private int unread;
    private List<Message> messages;

    // 群聊相关字段
    private boolean isGroup; // 是否是群聊
    private List<GroupMember> members; // 群成员列表（仅群聊有效）

    /**
     * 群成员内部类
     */
    public static class GroupMember {
        private int userId;
        private String name;
        private String initial;
        private Color color;

        public GroupMember(int userId, String name, String initial, Color color) {
            this.userId = userId;
            this.name = name;
            this.initial = initial;
            this.color = color;
        }

        public int getUserId() { return userId; }
        public String getName() { return name; }
        public String getInitial() { return initial; }
        public Color getColor() { return color; }
    }

    public Contact(int id, String name, String initial, Color color, String status, String time, int unread, String preview) {
        this.id = id;
        this.name = name;
        this.initial = initial;
        this.color = color;
        this.status = status;
        this.time = time;
        this.unread = unread;
        this.preview = preview;
        this.messages = new ArrayList<>();
        this.isGroup = false;
        this.members = new ArrayList<>();
    }

    public Contact(int id, String name, String initial, Color color) {
        this(id, name, initial, color, "offline", "", 0, "");
    }

    /**
     * 创建群聊
     */
    public static Contact createGroup(int id, String name, String initial, Color color, String time, int unread, String preview) {
        Contact group = new Contact(id, name, initial, color, "online", time, unread, preview);
        group.setGroup(true);
        return group;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInitial() {
        return initial;
    }

    public void setInitial(String initial) {
        this.initial = initial;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPreview() {
        return preview;
    }

    public void setPreview(String preview) {
        this.preview = preview;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public int getUnread() {
        return unread;
    }

    public void setUnread(int unread) {
        this.unread = unread;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    public void addMessage(Message message) {
        this.messages.add(message);
    }

    public boolean isOnline() {
        return "online".equals(status);
    }

    public boolean isGroup() {
        return isGroup;
    }

    public void setGroup(boolean group) {
        isGroup = group;
    }

    public List<GroupMember> getMembers() {
        return members;
    }

    public void setMembers(List<GroupMember> members) {
        this.members = members;
    }

    public void addMember(GroupMember member) {
        this.members.add(member);
    }

    /**
     * 根据用户ID获取群成员信息
     */
    public GroupMember getMemberById(int userId) {
        for (GroupMember member : members) {
            if (member.getUserId() == userId) {
                return member;
            }
        }
        return null;
    }

    /**
     * 根据名称获取群成员信息
     */
    public GroupMember getMemberByName(String name) {
        for (GroupMember member : members) {
            if (member.getName().equals(name)) {
                return member;
            }
        }
        return null;
    }
}
