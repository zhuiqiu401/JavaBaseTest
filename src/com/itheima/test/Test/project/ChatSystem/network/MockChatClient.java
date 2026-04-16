package com.itheima.test.Test.project.ChatSystem.network;

import com.itheima.test.Test.project.ChatSystem.model.Contact;
import com.itheima.test.Test.project.ChatSystem.model.Message;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * 模拟聊天客户端实现
 * 用于测试和演示，不连接真实服务器
 */
public class MockChatClient implements ChatClient {

    private boolean connected = false;
    private String currentUser;
    private List<Contact> contacts = new ArrayList<>();
    private Map<Integer, List<Message>> messageHistory = new HashMap<>();

    private MessageReceivedListener messageListener;
    private ConnectionStatusListener connectionListener;
    private ContactStatusListener contactStatusListener;
    private GroupStatusListener groupStatusListener;

    private Random random = new Random();
    private String[] autoReplies = {
            "好的，收到！",
            "明白了，稍等一下",
            "嗯嗯，我看看 🤔",
            "没问题！",
            "收到，马上处理",
            "好的，我等会回复你",
            "稍等哦~"
    };

    public MockChatClient() {
        // 初始化模拟数据
        initMockData();
    }

    private void initMockData() {
        Contact alice = new Contact(1, "Alice Wang", "A", new Color(0xF5, 0x9E, 0x0B), "online", "14:32", 2, "明天的需求评审几点？");
        Contact bob = new Contact(2, "Bob Chen", "B", new Color(0x10, 0xB9, 0x81), "away", "13:15", 0, "代码已经合并到 main 了");
        Contact dave = new Contact(4, "Dave Liu", "D", new Color(0xEC, 0x48, 0x99), "offline", "昨天", 0, "下次再聊，我去开会了");

        // 创建群聊
        Contact group = Contact.createGroup(3, "前端开发群", "前", new Color(0x63, 0x66, 0xF1), "12:00", 0, "Carol: 新版 UI 组件库发布了");
        // 添加群成员
        group.addMember(new Contact.GroupMember(1, "Alice", "A", new Color(0xF5, 0x9E, 0x0B)));
        group.addMember(new Contact.GroupMember(2, "Bob", "B", new Color(0x10, 0xB9, 0x81)));
        group.addMember(new Contact.GroupMember(5, "Carol", "C", new Color(0xEC, 0x48, 0x99)));
        group.addMember(new Contact.GroupMember(6, "Dave", "D", new Color(0x3B, 0x82, 0xF6)));

        contacts.addAll(Arrays.asList(alice, bob, group, dave));

        // 初始化消息历史
        messageHistory.put(1, new ArrayList<>());
        messageHistory.put(2, new ArrayList<>());
        messageHistory.put(3, new ArrayList<>());
        messageHistory.put(4, new ArrayList<>());
    }

    @Override
    public boolean connect(String host, int port) {
        // 模拟连接
        connected = true;
        if (connectionListener != null) {
            connectionListener.onConnected();
        }
        return true;
    }

    @Override
    public void disconnect() {
        connected = false;
        if (connectionListener != null) {
            connectionListener.onDisconnected("用户主动断开");
        }
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public boolean sendMessage(int contactId, String message) {
        return sendMessage(contactId, message, Message.MessageType.TEXT);
    }

    @Override
    public boolean sendMessage(int contactId, String message, Message.MessageType messageType) {
        if (!connected) return false;

        String time = new SimpleDateFormat("HH:mm").format(new Date());
        Message msg = new Message(true, message, time);
        msg.setType(messageType);

        // 保存到历史
        List<Message> history = messageHistory.computeIfAbsent(contactId, k -> new ArrayList<>());
        history.add(msg);

        // 更新联系人预览
        for (Contact c : contacts) {
            if (c.getId() == contactId) {
                c.setPreview("我: " + message);
                c.setTime(time);
                break;
            }
        }

        // 模拟自动回复（仅用于测试）
        Contact contact = getContactById(contactId);
        if (contact != null && contact.isOnline() && random.nextBoolean()) {
            scheduleAutoReply(contactId);
        }

        return true;
    }

    private void scheduleAutoReply(int contactId) {
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                String time = new SimpleDateFormat("HH:mm").format(new Date());
                String replyText = autoReplies[random.nextInt(autoReplies.length)];
                Message reply = new Message(false, replyText, time);

                List<Message> history = messageHistory.computeIfAbsent(contactId, k -> new ArrayList<>());
                history.add(reply);

                // 更新联系人预览
                for (Contact c : contacts) {
                    if (c.getId() == contactId) {
                        c.setPreview(replyText);
                        c.setTime(time);
                        if (messageListener != null) {
                            messageListener.onMessageReceived(contactId, reply);
                        }
                        break;
                    }
                }
            }
        }, 1000 + random.nextInt(2000));
    }

    @Override
    public boolean login(String username, String password) {
        // 模拟登录验证
        if (username != null && !username.isEmpty()) {
            currentUser = username;
            return true;
        }
        return false;
    }

    @Override
    public void logout() {
        currentUser = null;
        disconnect();
    }

    @Override
    public List<Contact> getContacts() {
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

    @Override
    public Contact createGroup(String groupName, List<Integer> memberIds) {
        int groupId = contacts.size() + 1;
        Contact group = Contact.createGroup(groupId, groupName, groupName.substring(0, 1), new Color(0x63, 0x66, 0xF1), "", 0, "");

        // 添加成员
        for (int memberId : memberIds) {
            Contact member = getContactById(memberId);
            if (member != null) {
                group.addMember(new Contact.GroupMember(memberId, member.getName(), member.getInitial(), member.getColor()));
            }
        }

        contacts.add(group);
        messageHistory.put(groupId, new ArrayList<>());
        return group;
    }

    @Override
    public boolean sendGroupMessage(int groupId, String message) {
        if (!connected) return false;

        Contact group = getContactById(groupId);
        if (group == null || !group.isGroup()) return false;

        String time = new SimpleDateFormat("HH:mm").format(new Date());
        Message msg = new Message(true, message, time, "我");
        msg.setType(Message.MessageType.TEXT);

        // 保存到历史
        List<Message> history = messageHistory.computeIfAbsent(groupId, k -> new ArrayList<>());
        history.add(msg);

        // 更新群预览
        group.setPreview("我: " + message);
        group.setTime(time);

        // 模拟群成员回复
        scheduleGroupReply(groupId);

        return true;
    }

    private void scheduleGroupReply(int groupId) {
        Contact group = getContactById(groupId);
        if (group == null || !group.isGroup() || group.getMembers().isEmpty()) return;

        // 随机选择一个群成员回复
        List<Contact.GroupMember> members = group.getMembers();
        Contact.GroupMember replier = members.get(random.nextInt(members.size()));

        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                String time = new SimpleDateFormat("HH:mm").format(new Date());
                String replyText = autoReplies[random.nextInt(autoReplies.length)];
                Message reply = new Message(false, replyText, time, replier.getName());

                List<Message> history = messageHistory.computeIfAbsent(groupId, k -> new ArrayList<>());
                history.add(reply);

                group.setPreview(replier.getName() + ": " + replyText);
                group.setTime(time);

                if (messageListener != null) {
                    messageListener.onMessageReceived(groupId, reply);
                }
            }
        }, 1000 + random.nextInt(2000));
    }

    @Override
    public List<Contact.GroupMember> getGroupMembers(int groupId) {
        Contact group = getContactById(groupId);
        if (group != null && group.isGroup()) {
            return new ArrayList<>(group.getMembers());
        }
        return new ArrayList<>();
    }

    private Contact getContactById(int contactId) {
        for (Contact c : contacts) {
            if (c.getId() == contactId) {
                return c;
            }
        }
        return null;
    }

    /**
     * 模拟联系人上线
     */
    public void simulateContactOnline(int contactId) {
        Contact contact = getContactById(contactId);
        if (contact != null) {
            contact.setStatus("online");
            if (contactStatusListener != null) {
                contactStatusListener.onContactOnline(contactId);
            }
        }
    }

    /**
     * 模拟联系人下线
     */
    public void simulateContactOffline(int contactId) {
        Contact contact = getContactById(contactId);
        if (contact != null) {
            contact.setStatus("offline");
            if (contactStatusListener != null) {
                contactStatusListener.onContactOffline(contactId);
            }
        }
    }

    /**
     * 模拟接收消息
     */
    public void simulateReceiveMessage(int contactId, String text) {
        String time = new SimpleDateFormat("HH:mm").format(new Date());
        Message msg = new Message(false, text, time);

        List<Message> history = messageHistory.computeIfAbsent(contactId, k -> new ArrayList<>());
        history.add(msg);

        for (Contact c : contacts) {
            if (c.getId() == contactId) {
                c.setPreview(text);
                c.setTime(time);
                c.setUnread(c.getUnread() + 1);
                break;
            }
        }

        if (messageListener != null) {
            messageListener.onMessageReceived(contactId, msg);
        }
    }

    // ========== 新增的用户管理方法 ==========

    @Override
    public boolean joinGroup(int groupId) {
        Contact group = getContactById(groupId);
        if (group == null || !group.isGroup()) return false;

        // 检查是否已在群中
        for (Contact.GroupMember member : group.getMembers()) {
            if (member.getName().equals(currentUser)) {
                return false; // 已在群中
            }
        }

        // 添加当前用户到群成员
        group.addMember(new Contact.GroupMember(
                getCurrentUserId(),
                currentUser,
                currentUser.substring(0, 1),
                new Color(0x63, 0x66, 0xF1)
        ));

        return true;
    }

    @Override
    public boolean leaveGroup(int groupId) {
        Contact group = getContactById(groupId);
        if (group == null || !group.isGroup()) return false;

        // 从群成员中移除当前用户
        group.getMembers().removeIf(m -> m.getName().equals(currentUser));
        return true;
    }

    @Override
    public int getCurrentUserId() {
        // 根据用户名生成固定ID
        return currentUser != null ? currentUser.hashCode() : 0;
    }

    @Override
    public String getCurrentUserNickname() {
        return currentUser != null ? currentUser : "未登录";
    }

    @Override
    public boolean updateNickname(String nickname) {
        if (nickname == null || nickname.isEmpty()) return false;
        currentUser = nickname;
        return true;
    }

    @Override
    public List<Contact> getAvailableGroups() {
        List<Contact> available = new ArrayList<>();
        for (Contact c : contacts) {
            if (c.isGroup()) {
                // 检查是否已加入
                boolean joined = false;
                for (Contact.GroupMember member : c.getMembers()) {
                    if (member.getName().equals(currentUser)) {
                        joined = true;
                        break;
                    }
                }
                if (!joined) {
                    available.add(c);
                }
            }
        }
        return available;
    }
}
