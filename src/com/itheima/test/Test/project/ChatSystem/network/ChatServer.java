package com.itheima.test.Test.project.ChatSystem.network;

import com.itheima.test.Test.project.ChatSystem.model.Message;

import java.awt.*;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天服务器
 * 支持多客户端连接、群聊、私聊功能
 */
public class ChatServer {
    private static final int PORT = 8888;
    private ServerSocket serverSocket;
    private boolean running = false;

    // 存储所有连接的客户端
    private final Map<Integer, ClientHandler> clients = new ConcurrentHashMap<>();
    // 存储所有用户信息
    private final Map<Integer, UserInfo> users = new ConcurrentHashMap<>();
    // 存储所有群聊
    private final Map<Integer, GroupInfo> groups = new ConcurrentHashMap<>();
    // 存储消息历史
    private final Map<String, List<Message>> messageHistory = new ConcurrentHashMap<>();

    private int nextUserId = 1000;
    private int nextGroupId = 100;

    public static void main(String[] args) {
        new ChatServer().start();
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            running = true;
            System.out.println("聊天服务器启动，端口: " + PORT);

            // 初始化一些测试群聊
            initTestGroups();

            // 接受客户端连接
            while (running) {
                Socket socket = serverSocket.accept();
                System.out.println("新客户端连接: " + socket.getInetAddress());
                new Thread(new ClientHandler(socket)).start();
            }
        } catch (IOException e) {
            System.err.println("服务器错误: " + e.getMessage());
        }
    }

    private void initTestGroups() {
        // 创建测试群聊
        GroupInfo group1 = new GroupInfo(nextGroupId++, "前端开发群", "前", new Color(0x63, 0x66, 0xF1));
        group1.addMember(1, "Alice", new Color(0xF5, 0x9E, 0x0B));
        group1.addMember(2, "Bob", new Color(0x10, 0xB9, 0x81));
        group1.addMember(3, "Carol", new Color(0xEC, 0x48, 0x99));
        group1.addMember(4, "Dave", new Color(0x3B, 0x82, 0xF6));
        groups.put(group1.id, group1);

        GroupInfo group2 = new GroupInfo(nextGroupId++, "Java技术交流", "J", new Color(0x10, 0xB9, 0x81));
        group2.addMember(1, "Alice", new Color(0xF5, 0x9E, 0x0B));
        group2.addMember(2, "Bob", new Color(0x10, 0xB9, 0x81));
        groups.put(group2.id, group2);
    }

    /**
     * 客户端处理器
     */
    private class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private UserInfo user;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

                String line;
                while ((line = in.readLine()) != null) {
                    handleCommand(line);
                }
            } catch (IOException e) {
                System.out.println("客户端断开: " + (user != null ? user.nickname : "未知"));
            } finally {
                disconnect();
            }
        }

        private void handleCommand(String line) {
            String[] parts = line.split("\\|", 3);
            String cmd = parts[0];

            switch (cmd) {
                case "LOGIN":
                    handleLogin(parts.length > 1 ? parts[1] : "");
                    break;
                case "MSG":
                    if (parts.length >= 3) {
                        handlePrivateMessage(Integer.parseInt(parts[1]), parts[2]);
                    }
                    break;
                case "GROUP_MSG":
                    if (parts.length >= 3) {
                        handleGroupMessage(Integer.parseInt(parts[1]), parts[2]);
                    }
                    break;
                case "GET_CONTACTS":
                    handleGetContacts();
                    break;
                case "GET_HISTORY":
                    if (parts.length >= 2) {
                        handleGetHistory(Integer.parseInt(parts[1]));
                    }
                    break;
                case "GET_GROUP_MEMBERS":
                    if (parts.length >= 2) {
                        handleGetGroupMembers(Integer.parseInt(parts[1]));
                    }
                    break;
                case "JOIN_GROUP":
                    if (parts.length >= 2) {
                        handleJoinGroup(Integer.parseInt(parts[1]));
                    }
                    break;
                case "LEAVE_GROUP":
                    if (parts.length >= 2) {
                        handleLeaveGroup(Integer.parseInt(parts[1]));
                    }
                    break;
                case "UPDATE_NICKNAME":
                    if (parts.length >= 2) {
                        handleUpdateNickname(parts[1]);
                    }
                    break;
                case "GET_AVAILABLE_GROUPS":
                    handleGetAvailableGroups();
                    break;
                case "CREATE_GROUP":
                    if (parts.length >= 2) {
                        handleCreateGroup(parts[1]);
                    }
                    break;
            }
        }

        private void handleLogin(String nickname) {
            // 检查是否已存在
            for (UserInfo u : users.values()) {
                if (u.nickname.equals(nickname)) {
                    user = u;
                    break;
                }
            }

            if (user == null) {
                // 创建新用户
                user = new UserInfo(nextUserId++, nickname);
                users.put(user.id, user);
            }

            user.online = true;
            user.handler = this;
            clients.put(user.id, this);

            send("LOGIN_OK|" + user.id + "|" + user.nickname);
            System.out.println("用户登录: " + nickname + " (ID: " + user.id + ")");

            // 通知其他用户有新用户上线，并发送新用户信息
            broadcastNewUser(user.id, nickname);

            // 给新登录用户发送所有已在线用户列表
            sendOnlineUsersList();
        }

        private void handlePrivateMessage(int toId, String content) {
            if (user == null) return;

            String time = new SimpleDateFormat("HH:mm").format(new Date());
            Message msg = new Message(false, content, time, user.nickname);
            msg.setSenderId(user.id);

            // 保存消息历史
            String key = getChatKey(user.id, toId);
            messageHistory.computeIfAbsent(key, k -> new ArrayList<>()).add(msg);

            // 发送给接收者
            ClientHandler toHandler = clients.get(toId);
            if (toHandler != null) {
                toHandler.send("MSG|" + user.id + "|" + user.nickname + "|" + content + "|" + time);
            }

            // 确认发送成功
            send("MSG_SENT|" + toId + "|" + content + "|" + time);
        }

        private void handleGroupMessage(int groupId, String content) {
            if (user == null) return;

            GroupInfo group = groups.get(groupId);
            if (group == null || !group.hasMember(user.id)) {
                send("ERROR|不在该群聊中");
                return;
            }

            String time = new SimpleDateFormat("HH:mm").format(new Date());

            // 广播给所有群成员
            for (int memberId : group.members.keySet()) {
                if (memberId != user.id) {
                    ClientHandler handler = clients.get(memberId);
                    if (handler != null) {
                        handler.send("GROUP_MSG|" + groupId + "|" + user.id + "|" + user.nickname + "|" + content + "|" + time);
                    }
                }
            }

            // 确认发送成功
            send("MSG_SENT|" + groupId + "|" + content + "|" + time);
        }

        private void handleGetContacts() {
            if (user == null) return;

            StringBuilder sb = new StringBuilder("CONTACTS");

            // 添加所有在线用户
            for (UserInfo u : users.values()) {
                if (u.id != user.id) {
                    sb.append("|").append(u.id).append(",").append(u.nickname).append(",")
                      .append(u.online ? "online" : "offline");
                }
            }

            // 添加用户加入的群聊
            for (GroupInfo g : groups.values()) {
                if (g.hasMember(user.id)) {
                    sb.append("|G:").append(g.id).append(",").append(g.name).append(",").append(g.members.size());
                }
            }

            send(sb.toString());
        }

        private void handleGetHistory(int contactId) {
            if (user == null) return;

            String key = getChatKey(user.id, contactId);
            List<Message> history = messageHistory.getOrDefault(key, new ArrayList<>());

            StringBuilder sb = new StringBuilder("HISTORY|" + contactId);
            for (Message msg : history) {
                sb.append("|").append(msg.isMe() ? "1" : "0").append(",")
                  .append(msg.getText()).append(",").append(msg.getTime());
            }
            send(sb.toString());
        }

        private void handleGetGroupMembers(int groupId) {
            GroupInfo group = groups.get(groupId);
            if (group == null) return;

            StringBuilder sb = new StringBuilder("GROUP_MEMBERS|" + groupId);
            for (Map.Entry<Integer, String> entry : group.members.entrySet()) {
                UserInfo u = users.get(entry.getKey());
                String name = u != null ? u.nickname : entry.getValue();
                sb.append("|").append(entry.getKey()).append(",").append(name);
            }
            send(sb.toString());
        }

        private void handleJoinGroup(int groupId) {
            GroupInfo group = groups.get(groupId);
            if (group == null) {
                send("JOIN_GROUP_FAIL|群聊不存在");
                return;
            }

            if (group.hasMember(user.id)) {
                send("JOIN_GROUP_FAIL|已在群中");
                return;
            }

            group.addMember(user.id, user.nickname, user.color);
            send("JOIN_GROUP_OK|" + groupId + "|" + group.name);

            // 通知群里的其他成员有新成员加入
            broadcastToGroup(groupId, "GROUP_MEMBER_JOINED|" + groupId + "|" + user.id + "|" + user.nickname, user.id);

            // 通知所有用户该群聊的成员数已更新
            broadcastGroupUpdate(groupId, group.name, group.members.size());
        }

        private void handleLeaveGroup(int groupId) {
            GroupInfo group = groups.get(groupId);
            if (group != null) {
                group.removeMember(user.id);
                send("LEAVE_GROUP_OK|" + groupId);
            }
        }

        private void handleUpdateNickname(String newNickname) {
            if (user == null) return;
            user.nickname = newNickname;
            send("UPDATE_NICKNAME_OK|" + newNickname);
        }

        private void handleGetAvailableGroups() {
            StringBuilder sb = new StringBuilder("AVAILABLE_GROUPS");
            for (GroupInfo g : groups.values()) {
                if (!g.hasMember(user.id)) {
                    sb.append("|").append(g.id).append(",").append(g.name).append(",").append(g.members.size());
                }
            }
            send(sb.toString());
        }

        private void handleCreateGroup(String groupName) {
            GroupInfo group = new GroupInfo(nextGroupId++, groupName, groupName.substring(0, 1), new Color(0x63, 0x66, 0xF1));
            group.addMember(user.id, user.nickname, user.color);
            groups.put(group.id, group);
            send("CREATE_GROUP_OK|" + group.id + "|" + group.name);

            // 广播给所有不在该群的用户，通知有新群聊可加入
            broadcastNewGroupAvailable(group.id, group.name, group.members.size());
        }

        private void broadcastUserStatus(int userId, String status, String nickname) {
            for (ClientHandler handler : clients.values()) {
                if (handler.user != null && handler.user.id != userId) {
                    handler.send("USER_STATUS|" + userId + "|" + status + "|" + nickname);
                }
            }
        }

        private void broadcastNewUser(int userId, String nickname) {
            for (ClientHandler handler : clients.values()) {
                if (handler.user != null && handler.user.id != userId) {
                    handler.send("NEW_CONTACT|" + userId + "," + nickname + ",online");
                }
            }
        }

        /**
         * 广播给群里的所有成员（排除指定用户）
         */
        private void broadcastToGroup(int groupId, String message, int excludeUserId) {
            GroupInfo group = groups.get(groupId);
            if (group == null) return;

            for (int memberId : group.members.keySet()) {
                if (memberId != excludeUserId) {
                    ClientHandler handler = clients.get(memberId);
                    if (handler != null) {
                        handler.send(message);
                    }
                }
            }
        }

        /**
         * 广播群聊更新信息给所有用户
         */
        private void broadcastGroupUpdate(int groupId, String groupName, int memberCount) {
            for (ClientHandler handler : clients.values()) {
                if (handler.user != null) {
                    handler.send("GROUP_UPDATE|" + groupId + "|" + groupName + "|" + memberCount);
                }
            }
        }

        /**
         * 广播新群聊可加入给所有不在该群的用户
         */
        private void broadcastNewGroupAvailable(int groupId, String groupName, int memberCount) {
            GroupInfo group = groups.get(groupId);
            if (group == null) return;

            for (ClientHandler handler : clients.values()) {
                if (handler.user != null && !group.hasMember(handler.user.id)) {
                    handler.send("NEW_GROUP_AVAILABLE|" + groupId + "|" + groupName + "|" + memberCount);
                }
            }
        }

        private void sendOnlineUsersList() {
            StringBuilder sb = new StringBuilder("ONLINE_USERS");
            for (UserInfo u : users.values()) {
                if (u.online && u.id != user.id) {
                    sb.append("|").append(u.id).append(",").append(u.nickname);
                }
            }
            send(sb.toString());
        }

        private void disconnect() {
            if (user != null) {
                user.online = false;
                clients.remove(user.id);
                broadcastUserStatus(user.id, "OFFLINE", user.nickname);
            }
            try {
                socket.close();
            } catch (IOException ignored) {}
        }

        public void send(String message) {
            if (out != null) {
                out.println(message);
            }
        }
    }

    private String getChatKey(int user1, int user2) {
        return Math.min(user1, user2) + "_" + Math.max(user1, user2);
    }

    /**
     * 用户信息
     */
    private static class UserInfo {
        int id;
        String nickname;
        Color color;
        boolean online = false;
        ClientHandler handler;

        UserInfo(int id, String nickname) {
            this.id = id;
            this.nickname = nickname;
            this.color = generateColor(id);
        }

        private Color generateColor(int seed) {
            Color[] colors = {
                new Color(0xF5, 0x9E, 0x0B),
                new Color(0x10, 0xB9, 0x81),
                new Color(0x3B, 0x82, 0xF6),
                new Color(0xEC, 0x48, 0x99),
                new Color(0x8B, 0x5C, 0xF6),
                new Color(0xF9, 0x73, 0x16),
                new Color(0x14, 0xB8, 0xA6),
                new Color(0xEF, 0x44, 0x44)
            };
            return colors[Math.abs(seed) % colors.length];
        }
    }

    /**
     * 群聊信息
     */
    private static class GroupInfo {
        int id;
        String name;
        String initial;
        Color color;
        Map<Integer, String> members = new HashMap<>();

        GroupInfo(int id, String name, String initial, Color color) {
            this.id = id;
            this.name = name;
            this.initial = initial;
            this.color = color;
        }

        void addMember(int userId, String nickname, Color color) {
            members.put(userId, nickname);
        }

        void removeMember(int userId) {
            members.remove(userId);
        }

        boolean hasMember(int userId) {
            return members.containsKey(userId);
        }
    }
}
