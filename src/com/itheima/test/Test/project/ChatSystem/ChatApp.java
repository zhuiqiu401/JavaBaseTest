package com.itheima.test.Test.project.ChatSystem;

import com.itheima.test.Test.project.ChatSystem.model.Contact;
import com.itheima.test.Test.project.ChatSystem.model.Message;
import com.itheima.test.Test.project.ChatSystem.network.ChatClient;
import com.itheima.test.Test.project.ChatSystem.network.MockChatClient;
import com.itheima.test.Test.project.ChatSystem.network.RealChatClient;
import com.itheima.test.Test.project.ChatSystem.ui.ChatPanel;
import com.itheima.test.Test.project.ChatSystem.ui.ContactListPanel;
import com.itheima.test.Test.project.ChatSystem.ui.CreateGroupDialog;
import com.itheima.test.Test.project.ChatSystem.ui.EditProfileDialog;
import com.itheima.test.Test.project.ChatSystem.ui.JoinGroupDialog;
import com.itheima.test.Test.project.ChatSystem.ui.LoginDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * ChatApp - 现代风格 Java Swing 聊天界面
 * 重构版本：支持网络通信模块接入
 * <p>
 * 运行方式: javac ChatApp.java && java ChatApp
 */
public class ChatApp extends JFrame {

    // ===== 颜色主题 =====
    static final Color BG_SIDEBAR = new Color(0x1A, 0x1D, 0x23);
    static final Color COLOR_PRIMARY = new Color(0x63, 0x66, 0xF1);

    // ===== 组件 =====
    private ContactListPanel contactListPanel;
    private ChatPanel chatPanel;

    // ===== 网络客户端 =====
    private ChatClient chatClient;

    // ===== 状态 =====
    private List<Contact> contacts;

    public ChatApp() {
        setTitle("简单聊天室 - 未登录");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 640);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        setBackground(BG_SIDEBAR);

        // 初始化网络客户端（可以使用 MockChatClient 进行测试，或替换为真实实现）
        initChatClient();

        // 构建UI
        buildUI();

        // 先显示窗口
        setVisible(true);

        // 显示登录对话框
        SwingUtilities.invokeLater(this::showLoginDialog);
    }

    /**
     * 初始化网络客户端
     * 可以在这里切换为真实的网络实现
     */
    private void initChatClient() {
        // 使用真实网络客户端
        chatClient = new RealChatClient();

        // 设置消息接收监听器
        chatClient.setOnMessageReceived((contactId, message) -> {
            SwingUtilities.invokeLater(() -> {
                handleReceivedMessage(contactId, message);
            });
        });

        // 设置连接状态监听器
        chatClient.setOnConnectionStatusChanged(new ChatClient.ConnectionStatusListener() {
            @Override
            public void onConnected() {
                SwingUtilities.invokeLater(() -> showToast("已连接到服务器"));
            }

            @Override
            public void onDisconnected(String reason) {
                SwingUtilities.invokeLater(() -> showToast("连接已断开: " + reason));
            }

            @Override
            public void onError(String error) {
                SwingUtilities.invokeLater(() -> showToast("连接错误: " + error));
            }
        });

        // 设置联系人状态变化监听器
        chatClient.setOnContactStatusChanged(new ChatClient.ContactStatusListener() {
            @Override
            public void onContactStatusChanged(int contactId, String status) {
                SwingUtilities.invokeLater(() -> {
                    updateContactStatus(contactId, status);
                });
            }

            @Override
            public void onContactOnline(int contactId) {
                SwingUtilities.invokeLater(() -> {
                    updateContactStatus(contactId, "online");
                });
            }

            @Override
            public void onContactOffline(int contactId) {
                SwingUtilities.invokeLater(() -> {
                    updateContactStatus(contactId, "offline");
                });
            }
        });

        // 设置群聊状态变化监听器
        chatClient.setOnGroupStatusChanged(new ChatClient.GroupStatusListener() {
            @Override
            public void onNewGroupAvailable(Contact group) {
                SwingUtilities.invokeLater(() -> {
                    showToast("新群聊可加入: " + group.getName());
                });
            }

            @Override
            public void onGroupUpdated(int groupId, String groupName, int memberCount) {
                SwingUtilities.invokeLater(() -> {
                    // 更新群聊成员数显示
                    for (Contact c : contacts) {
                        if (c.getId() == groupId && c.isGroup()) {
                            // 可以在这里更新成员数
                            contactListPanel.renderContactList("");
                            break;
                        }
                    }
                });
            }

            @Override
            public void onGroupMemberJoined(int groupId, int userId, String nickname) {
                SwingUtilities.invokeLater(() -> {
                    // 查找群聊并显示提示
                    for (Contact c : contacts) {
                        if (c.getId() == groupId && c.isGroup()) {
                            showToast(nickname + " 加入了群聊 " + c.getName());
                            break;
                        }
                    }
                });
            }

            @Override
            public void onJoinedGroup(Contact group) {
                SwingUtilities.invokeLater(() -> {
                    // 检查是否已存在该群聊
                    boolean exists = false;
                    for (Contact c : contacts) {
                        if (c.getId() == group.getId() && c.isGroup()) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        contacts.add(group);
                        contactListPanel.setContacts(contacts);
                        contactListPanel.renderContactList("");
                        showToast("成功加入群聊: " + group.getName());
                    }
                });
            }
        });

        // 连接到服务器（模拟）
        chatClient.connect("localhost", 8080);
    }

    /**
     * 显示登录对话框
     */
    private void showLoginDialog() {
        LoginDialog.show(this, username -> {
            if (username != null && !username.isEmpty()) {
                // 先连接到服务器
                if (!chatClient.isConnected()) {
                    boolean connected = chatClient.connect("localhost", 8888);
                    if (!connected) {
                        JOptionPane.showMessageDialog(this, "无法连接到服务器", "错误", JOptionPane.ERROR_MESSAGE);
                        showLoginDialog();
                        return;
                    }
                }

                // 执行登录
                boolean success = chatClient.login(username, "password");
                if (success) {
                    setTitle("简单聊天室 - " + username);
                    showToast("登录成功，欢迎 " + username);

                    // 更新左下角用户名显示
                    contactListPanel.setCurrentUser(username);

                    // 加载联系人数据
                    loadContacts();

                    // 默认选中第一个联系人
                    if (!contacts.isEmpty()) {
                        openChat(contacts.get(0));
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "登录失败", "错误", JOptionPane.ERROR_MESSAGE);
                    showLoginDialog(); // 重新显示登录框
                }
            }
        });
    }

    /**
     * 构建UI
     */
    private void buildUI() {
        setLayout(new BorderLayout());

        // 创建菜单栏
        buildMenuBar();

        // 创建联系人列表面板
        contactListPanel = new ContactListPanel(null, this::openChat);

        // 创建聊天面板
        chatPanel = new ChatPanel(
                this::sendMessage,
                action -> showToast(action + " 功能开发中…")
        );

        // 使用分割面板
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, contactListPanel, chatPanel);
        split.setDividerLocation(265);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setContinuousLayout(true);
        add(split, BorderLayout.CENTER);
    }

    /**
     * 创建菜单栏
     */
    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // 用户菜单
        JMenu userMenu = new JMenu("用户");
        userMenu.setMnemonic(KeyEvent.VK_U);

        // 修改昵称
        JMenuItem editProfileItem = new JMenuItem("修改昵称");
        editProfileItem.setMnemonic(KeyEvent.VK_N);
        editProfileItem.addActionListener(e -> showEditProfileDialog());
        userMenu.add(editProfileItem);

        userMenu.addSeparator();

        // 退出登录
        JMenuItem logoutItem = new JMenuItem("退出登录");
        logoutItem.setMnemonic(KeyEvent.VK_Q);
        logoutItem.addActionListener(e -> doLogout());
        userMenu.add(logoutItem);

        // 群聊菜单
        JMenu groupMenu = new JMenu("群聊");
        groupMenu.setMnemonic(KeyEvent.VK_G);

        // 创建群聊
        JMenuItem createGroupItem = new JMenuItem("创建群聊");
        createGroupItem.setMnemonic(KeyEvent.VK_C);
        createGroupItem.addActionListener(e -> showCreateGroupDialog());
        groupMenu.add(createGroupItem);

        // 加入群聊
        JMenuItem joinGroupItem = new JMenuItem("加入群聊");
        joinGroupItem.setMnemonic(KeyEvent.VK_J);
        joinGroupItem.addActionListener(e -> showJoinGroupDialog());
        groupMenu.add(joinGroupItem);

        menuBar.add(userMenu);
        menuBar.add(groupMenu);

        setJMenuBar(menuBar);
    }

    /**
     * 显示修改昵称对话框
     */
    private void showEditProfileDialog() {
        String currentNickname = chatClient.getCurrentUserNickname();
        EditProfileDialog.show(this, currentNickname, newNickname -> {
            boolean success = chatClient.updateNickname(newNickname);
            if (success) {
                setTitle("简单聊天室 - " + newNickname);
                showToast("昵称已修改为: " + newNickname);
            } else {
                JOptionPane.showMessageDialog(this, "修改失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    /**
     * 显示加入群聊对话框
     */
    private void showJoinGroupDialog() {
        List<Contact> availableGroups = chatClient.getAvailableGroups();
        JoinGroupDialog.show(this, availableGroups, group -> {
            boolean success = chatClient.joinGroup(group.getId());
            if (success) {
                // 刷新联系人列表
                contacts = chatClient.getContacts();
                contactListPanel.setContacts(contacts);
                contactListPanel.renderContactList("");
                showToast("成功加入群聊: " + group.getName());
            } else {
                JOptionPane.showMessageDialog(this, "加入群聊失败，可能已在群中", "提示", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    /**
     * 显示创建群聊对话框
     */
    private void showCreateGroupDialog() {
        CreateGroupDialog.show(this, groupName -> {
            Contact newGroup = chatClient.createGroup(groupName, new ArrayList<>());
            if (newGroup != null) {
                // 刷新联系人列表
                contacts = chatClient.getContacts();
                contactListPanel.setContacts(contacts);
                contactListPanel.renderContactList("");
                showToast("成功创建群聊: " + groupName);
            } else {
                // 由于网络异步，我们假设创建成功，刷新列表
                contacts = chatClient.getContacts();
                contactListPanel.setContacts(contacts);
                contactListPanel.renderContactList("");
                showToast("群聊创建请求已发送");
            }
        });
    }

    /**
     * 退出登录
     */
    private void doLogout() {
        int result = JOptionPane.showConfirmDialog(this,
                "确定要退出登录吗？", "确认退出",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            chatClient.logout();
            setTitle("简单聊天室 - 未登录");

            // 重置左下角用户名
            contactListPanel.setCurrentUser("未登录");

            // 清空联系人和消息
            contacts.clear();
            contactListPanel.setContacts(contacts);
            chatPanel.setActiveContact(null);

            // 重新显示登录对话框
            showLoginDialog();
        }
    }

    /**
     * 加载联系人列表
     */
    private void loadContacts() {
        contacts = chatClient.getContacts();
        for (Contact contact : contacts) {
            // 加载历史消息
            List<Message> history = chatClient.getHistoryMessages(contact.getId(), 50);
            contact.getMessages().addAll(history);
        }
        contactListPanel.setContacts(contacts);
    }

    /**
     * 打开与指定联系人的聊天
     */
    private void openChat(Contact contact) {
        if (contact == null) return;

        contactListPanel.setActiveContact(contact);
        chatPanel.setActiveContact(contact);

        // 刷新联系人列表以更新未读消息数
        contactListPanel.renderContactList("");
    }

    /**
     * 发送消息
     */
    private void sendMessage(String text) {
        Contact activeContact = chatPanel.getActiveContact();
        if (activeContact == null) {
            showToast("请先选择联系人");
            return;
        }

        // 判断是否是群聊，使用不同的发送方法
        boolean sent;
        if (activeContact.isGroup()) {
            sent = chatClient.sendGroupMessage(activeContact.getId(), text);
        } else {
            sent = chatClient.sendMessage(activeContact.getId(), text);
        }

        if (sent) {
            // 创建本地消息记录
            String time = new SimpleDateFormat("HH:mm").format(new Date());
            Message msg = new Message(true, text, time, "我");
            activeContact.addMessage(msg);
            activeContact.setPreview("我: " + text);
            activeContact.setTime(time);

            // 刷新UI
            chatPanel.renderMessages();
            contactListPanel.renderContactList("");
        } else {
            showToast("消息发送失败");
        }
    }

    /**
     * 处理接收到的消息
     */
    private void handleReceivedMessage(int contactId, Message message) {
        // 查找对应的联系人
        Contact contact = findContactById(contactId);
        if (contact == null) return;

        // 添加消息到联系人
        contact.addMessage(message);

        // 更新预览文本（群聊显示发送者名称）
        String preview;
        if (contact.isGroup() && message.getSender() != null) {
            preview = message.getSender() + ": " + message.getText();
        } else {
            preview = message.getText();
        }
        contact.setPreview(preview);
        contact.setTime(message.getTime());

        // 如果不是当前正在聊天的联系人，增加未读数
        Contact activeContact = chatPanel.getActiveContact();
        if (activeContact == null || activeContact.getId() != contactId) {
            contact.setUnread(contact.getUnread() + 1);
        }

        // 刷新UI
        contactListPanel.renderContactList("");

        // 如果是当前聊天对象，刷新消息列表
        if (activeContact != null && activeContact.getId() == contactId) {
            chatPanel.renderMessages();
        }
    }

    /**
     * 更新联系人状态
     */
    private void updateContactStatus(int contactId, String status) {
        Contact contact = findContactById(contactId);
        if (contact == null) return;

        contact.setStatus(status);

        // 如果这是当前聊天对象，更新状态显示
        Contact activeContact = chatPanel.getActiveContact();
        if (activeContact != null && activeContact.getId() == contactId) {
            chatPanel.setActiveContact(contact);
        }

        // 刷新联系人列表
        contactListPanel.renderContactList("");
    }

    /**
     * 根据ID查找联系人
     */
    private Contact findContactById(int contactId) {
        for (Contact c : contacts) {
            if (c.getId() == contactId) {
                return c;
            }
        }
        return null;
    }

    /**
     * 显示提示信息
     */
    private void showToast(String text) {
        JWindow toast = new JWindow(this);
        JLabel label = new JLabel("  " + text + "  ", SwingConstants.CENTER);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        label.setForeground(Color.WHITE);
        label.setBackground(new Color(0x1A, 0x1D, 0x23));
        label.setOpaque(true);
        label.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        toast.add(label);
        toast.pack();

        // 居中显示
        Point loc = getLocation();
        toast.setLocation(loc.x + (getWidth() - toast.getWidth()) / 2, loc.y + getHeight() - 80);
        toast.setVisible(true);

        Timer t = new Timer();
        t.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    toast.setVisible(false);
                    toast.dispose();
                });
            }
        }, 2200);
    }

    /**
     * 获取网络客户端（供外部使用）
     */
    public ChatClient getChatClient() {
        return chatClient;
    }

    // ===== main =====
    public static void main(String[] args) {
        // 开启抗锯齿渲染提示
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(ChatApp::new);
    }
}
