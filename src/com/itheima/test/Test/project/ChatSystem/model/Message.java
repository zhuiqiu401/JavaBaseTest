package com.itheima.test.Test.project.ChatSystem.model;

/**
 * 消息实体类
 */
public class Message {
    private String text;
    private String time;
    private String sender;
    private int senderId;
    private boolean isMe;
    private MessageType type;

    public enum MessageType {
        TEXT, IMAGE, FILE, SYSTEM
    }

    public Message(boolean isMe, String text, String time) {
        this.isMe = isMe;
        this.text = text;
        this.time = time;
        this.type = MessageType.TEXT;
    }

    public Message(boolean isMe, String text, String time, String sender) {
        this(isMe, text, time);
        this.sender = sender;
    }

    public Message(boolean isMe, String text, String time, String sender, MessageType type) {
        this(isMe, text, time, sender);
        this.type = type;
    }

    // Getters and Setters
    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public boolean isMe() {
        return isMe;
    }

    public void setMe(boolean me) {
        isMe = me;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }
}
