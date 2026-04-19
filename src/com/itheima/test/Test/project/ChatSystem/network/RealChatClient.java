package com.itheima.test.Test.project.ChatSystem.network;

import com.itheima.test.Test.project.ChatSystem.model.Contact;
import com.itheima.test.Test.project.ChatSystem.model.Message;

import java.awt.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 真实网络聊天客户端实现
 * 连接到 ChatServer 进行通信
 */
public class RealChatClient implements ChatClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8888;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private boolean connected = false;

    private int currentUserId = 0;
    private String currentUserNickname = "";
    private List<Contact> contacts = new CopyOnWriteArrayList<>();
    private Map<Integer, List<Message>> messageHistory = new ConcurrentHashMap<>();

    private MessageReceivedListener messageListener;
    private ConnectionStatusListener connectionListener;
    private ContactStatusListener contactStatusListener;
    private GroupStatusListener groupStatusListener;

    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    public boolean connect(String host, int port) {
        try {
            System.out.println("正在连接服务器: " + host + ":" + port);
            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), 5000); // 5秒超时
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            connected = true;

            // 启动消息接收线程
            executor.execute(this::receiveLoop);

            System.out.println("服务器连接成功！");
            if (connectionListener != null) {
                connectionListener.onConnected();
            }
            return true;
        } catch (IOException e) {
            System.err.println("连接服务器失败: " + e.getMessage());
            if (connectionListener != null) {
                connectionListener.onError(e.getMessage());
            }
            return false;
        }
    }

    @Override
    public void disconnect() {
        connected = false;
        executor.shutdown();
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}

        if (connectionListener != null) {
            connectionListener.onDisconnected("用户断开连接");
        }
    }

    @Override
    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }

    @Override
    public boolean login(String username, String password) {
        if (!isConnected()) return false;
        send("LOGIN|" + username);
        // 等待服务器响应，实际应该在 receiveLoop 中处理
        currentUserNickname = username;
        return true;
    }

    @Override
    public void logout() {
        disconnect();
    }

    @Override
    public boolean sendMessage(int contactId, String message) {
        if (!isConnected()) return false;
        send("MSG|" + contactId + "|" + message);

        // 本地保存消息
        String time = getCurrentTime();
        Message msg = new Message(true, message, time, "我");
        messageHistory.computeIfAbsent(contactId, k -> new ArrayList<>()).add(msg);

        return true;
    }

    @Override
    public boolean sendMessage(int contactId, String message, Message.MessageType messageType) {
        return sendMessage(contactId, message);
    }

    @Override
    public boolean sendGroupMessage(int groupId, String message) {
        if (!isConnected()) return false;
        send("GROUP_MSG|" + groupId + "|" + message);

        // 本地保存消息
        String time = getCurrentTime();
        Message msg = new Message(true, message, time, "我");
        messageHistory.computeIfAbsent(groupId, k -> new ArrayList<>()).add(msg);

        return true;
    }

    @Override
    public List<Contact> getContacts() {
        if (!isConnected()) return new ArrayList<>();
        send("GET_CONTACTS");
        return new ArrayList<>(contacts);
    }

    @Override
    public List<Message> getHistoryMessages(int contactId, int limit) {
        List<Message> history = messageHistory.getOrDefault(contactId, new ArrayList<>());
        if (history.size() <= limit) {
            return new ArrayList<>(history);
        }
        return new ArrayList<>(history.subList(history.size() - limit, history.size()));
    }

    @Override
    public Contact createGroup(String groupName, List<Integer> memberIds) {
        if (!isConnected()) return null;
        send("CREATE_GROUP|" + groupName);
        // 服务器会返回创建成功的群聊信息
        return null;
    }

    @Override
    public List<Contact.GroupMember> getGroupMembers(int groupId) {
        if (!isConnected()) return new ArrayList<>();
        send("GET_GROUP_MEMBERS|" + groupId);
        return new ArrayList<>();
    }

    @Override
    public boolean joinGroup(int groupId) {
        if (!isConnected()) return false;
        send("JOIN_GROUP|" + groupId);
        return true;
    }

    @Override
    public boolean leaveGroup(int groupId) {
        if (!isConnected()) return false;
        send("LEAVE_GROUP|" + groupId);
        return true;
    }

    @Override
    public int getCurrentUserId() {
        return currentUserId;
    }

    @Override
    public String getCurrentUserNickname() {
        return currentUserNickname;
    }

    @Override
    public boolean updateNickname(String nickname) {
        if (!isConnected()) return false;
        send("UPDATE_NICKNAME|" + nickname);
        currentUserNickname = nickname;
        return true;
    }

    @Override
    public List<Contact> getAvailableGroups() {
        if (!isConnected()) return new ArrayList<>();
        send("GET_AVAILABLE_GROUPS");
        return new ArrayList<>();
    }

    @Override
    public void setOnMessageReceived(MessageReceivedListener listener) {
        this.messageListener = listener;
    }

    @Override
    public void setOnConnectionStatusChanged(ConnectionStatusListener listener) {
        this.connectionListener = listener;
    }

    @Override
    public void setOnContactStatusChanged(ContactStatusListener listener) {
        this.contactStatusListener = listener;
    }

    @Override
    public void setOnGroupStatusChanged(GroupStatusListener listener) {
        this.groupStatusListener = listener;
    }

    private void send(String message) {
        if (out != null && connected) {
            out.println(message);
        }
    }

    private void receiveLoop() {
        try {
            String line;
            while (connected && (line = in.readLine()) != null) {
                handleServerMessage(line);
            }
        } catch (IOException e) {
            if (connected) {
                System.err.println("与服务器的连接断开: " + e.getMessage());
                connected = false;
                if (connectionListener != null) {
                    connectionListener.onDisconnected("连接异常断开");
                }
            }
        }
    }

    private void handleServerMessage(String line) {
        String[] parts = line.split("\\|", 3);
        String cmd = parts[0];

        switch (cmd) {
            case "LOGIN_OK":
                if (parts.length >= 3) {
                    currentUserId = Integer.parseInt(parts[1]);
                    currentUserNickname = parts[2];
                }
                break;
            case "MSG":
                // MSG|fromId|fromName|content|time
                if (parts.length >= 2) {
                    String[] msgParts = parts[1].split("\\|");
                    if (msgParts.length >= 4) {
                        int fromId = Integer.parseInt(msgParts[0]);
                        String fromName = msgParts[1];
                        String content = msgParts[2];
                        String time = msgParts[3];

                        Message msg = new Message(false, content, time, fromName);
                        msg.setSenderId(fromId);
                        messageHistory.computeIfAbsent(fromId, k -> new ArrayList<>()).add(msg);

                        if (messageListener != null) {
                            messageListener.onMessageReceived(fromId, msg);
                        }
                    }
                }
                break;
            case "GROUP_MSG":
                // GROUP_MSG|groupId|fromId|fromName|content|time
                if (parts.length >= 2) {
                    String[] msgParts = parts[1].split("\\|");
                    if (msgParts.length >= 5) {
                        int groupId = Integer.parseInt(msgParts[0]);
                        int fromId = Integer.parseInt(msgParts[1]);
                        String fromName = msgParts[2];
                        String content = msgParts[3];
                        String time = msgParts[4];

                        Message msg = new Message(false, content, time, fromName);
                        msg.setSenderId(fromId);
                        messageHistory.computeIfAbsent(groupId, k -> new ArrayList<>()).add(msg);

                        if (messageListener != null) {
                            messageListener.onMessageReceived(groupId, msg);
                        }
                    }
                }
                break;
            case "MSG_SENT":
                // 消息发送成功确认
                break;
            case "CONTACTS":
                // CONTACTS|id,name,status|id,name,status|G:id,name,memberCount...
                contacts.clear();
                for (int i = 1; i < parts.length; i++) {
                    String[] contactParts = parts[i].split(",");
                    if (contactParts.length >= 3) {
                        if (contactParts[0].startsWith("G:")) {
                            // 群聊
                            int groupId = Integer.parseInt(contactParts[0].substring(2));
                            String name = contactParts[1];
                            int memberCount = Integer.parseInt(contactParts[2]);
                            Contact group = Contact.createGroup(groupId, name, name.substring(0, 1), new Color(0x63, 0x66, 0xF1), "", 0, "");
                            contacts.add(group);
                        } else {
                            // 普通联系人
                            int id = Integer.parseInt(contactParts[0]);
                            String name = contactParts[1];
                            String status = contactParts[2];
                            Contact contact = new Contact(id, name, name.substring(0, 1), generateColor(id), status, "", 0, "");
                            contacts.add(contact);
                        }
                    }
                }
                break;
            case "USER_STATUS":
                // USER_STATUS|userId|status|nickname
                if (parts.length >= 4) {
                    int userId = Integer.parseInt(parts[1]);
                    String status = parts[2];
                    String nickname = parts[3];

                    // 更新联系人列表
                    boolean found = false;
                    for (Contact c : contacts) {
                        if (c.getId() == userId && !c.isGroup()) {
                            c.setStatus(status.toLowerCase());
                            found = true;
                            break;
                        }
                    }
                    // 如果是新用户上线，添加到列表
                    if (!found && "ONLINE".equals(status)) {
                        Contact newContact = new Contact(userId, nickname, nickname.substring(0, 1),
                                generateColor(userId), "online", "", 0, "");
                        contacts.add(newContact);
                    }

                    if (contactStatusListener != null) {
                        if ("ONLINE".equals(status)) {
                            contactStatusListener.onContactOnline(userId);
                        } else if ("OFFLINE".equals(status)) {
                            contactStatusListener.onContactOffline(userId);
                        } else {
                            contactStatusListener.onContactStatusChanged(userId, status);
                        }
                    }
                }
                break;
            case "NEW_CONTACT":
                // NEW_CONTACT|id,name,status
                if (parts.length >= 2) {
                    String[] contactParts = parts[1].split(",");
                    if (contactParts.length >= 3) {
                        int id = Integer.parseInt(contactParts[0]);
                        String name = contactParts[1];
                        String status = contactParts[2];
                        Contact contact = new Contact(id, name, name.substring(0, 1),
                                generateColor(id), status, "", 0, "");
                        contacts.add(contact);
                    }
                }
                break;
            case "ONLINE_USERS":
                // ONLINE_USERS|id,name|id,name...
                for (int i = 1; i < parts.length; i++) {
                    String[] userParts = parts[i].split(",");
                    if (userParts.length >= 2) {
                        int id = Integer.parseInt(userParts[0]);
                        String name = userParts[1];
                        // 检查是否已存在
                        boolean exists = false;
                        for (Contact c : contacts) {
                            if (c.getId() == id && !c.isGroup()) {
                                exists = true;
                                break;
                            }
                        }
                        if (!exists) {
                            Contact contact = new Contact(id, name, name.substring(0, 1),
                                    generateColor(id), "online", "", 0, "");
                            contacts.add(contact);
                        }
                    }
                }
                break;
            case "ERROR":
                System.err.println("服务器错误: " + (parts.length > 1 ? parts[1] : ""));
                break;
            case "CREATE_GROUP_OK":
                // CREATE_GROUP_OK|groupId|groupName
                if (parts.length >= 3) {
                    int groupId = Integer.parseInt(parts[1]);
                    String groupName = parts[2];
                    Contact group = Contact.createGroup(groupId, groupName, groupName.substring(0, 1),
                            new Color(0x63, 0x66, 0xF1), "", 1, "");
                    contacts.add(group);
                    if (groupStatusListener != null) {
                        groupStatusListener.onJoinedGroup(group);
                    }
                }
                break;
            case "JOIN_GROUP_OK":
                // JOIN_GROUP_OK|groupId|groupName
                if (parts.length >= 3) {
                    int groupId = Integer.parseInt(parts[1]);
                    String groupName = parts[2];
                    Contact group = Contact.createGroup(groupId, groupName, groupName.substring(0, 1),
                            new Color(0x63, 0x66, 0xF1), "", 1, "");
                    contacts.add(group);
                    if (groupStatusListener != null) {
                        groupStatusListener.onJoinedGroup(group);
                    }
                }
                break;
            case "NEW_GROUP_AVAILABLE":
                // NEW_GROUP_AVAILABLE|groupId|groupName|memberCount
                if (parts.length >= 4) {
                    int groupId = Integer.parseInt(parts[1]);
                    String groupName = parts[2];
                    int memberCount = Integer.parseInt(parts[3]);
                    Contact group = Contact.createGroup(groupId, groupName, groupName.substring(0, 1),
                            new Color(0x63, 0x66, 0xF1), "", memberCount, "");
                    if (groupStatusListener != null) {
                        groupStatusListener.onNewGroupAvailable(group);
                    }
                }
                break;
            case "GROUP_UPDATE":
                // GROUP_UPDATE|groupId|groupName|memberCount
                if (parts.length >= 4) {
                    int groupId = Integer.parseInt(parts[1]);
                    String groupName = parts[2];
                    int memberCount = Integer.parseInt(parts[3]);
                    // 更新本地群聊信息
                    for (Contact c : contacts) {
                        if (c.getId() == groupId && c.isGroup()) {
                            // 更新成员数
                            break;
                        }
                    }
                    if (groupStatusListener != null) {
                        groupStatusListener.onGroupUpdated(groupId, groupName, memberCount);
                    }
                }
                break;
            case "GROUP_MEMBER_JOINED":
                // GROUP_MEMBER_JOINED|groupId|userId|nickname
                if (parts.length >= 4) {
                    int groupId = Integer.parseInt(parts[1]);
                    int userId = Integer.parseInt(parts[2]);
                    String nickname = parts[3];
                    if (groupStatusListener != null) {
                        groupStatusListener.onGroupMemberJoined(groupId, userId, nickname);
                    }
                }
                break;
        }
    }

    private String getCurrentTime() {
        return new java.text.SimpleDateFormat("HH:mm").format(new Date());
    }

    private Color generateColor(int seed) {
        Color[] colors = {
            new Color(0xF5, 0x9E, 0x0B),
            new Color(0x10, 0xB9, 0x81),
            new Color(0x3B, 0x82, 0xF6),
            new Color(0xEC, 0x48, 0x99),
            new Color(0x8B, 0x5C, 0xF6),
            new Color(0xF9, 0x73, 0x16)
        };
        return colors[Math.abs(seed) % colors.length];
    }
}
