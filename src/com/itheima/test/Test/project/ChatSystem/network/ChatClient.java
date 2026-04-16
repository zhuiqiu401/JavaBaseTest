package com.itheima.test.Test.project.ChatSystem.network;

import com.itheima.test.Test.project.ChatSystem.model.Contact;
import com.itheima.test.Test.project.ChatSystem.model.Message;

import java.util.List;

/**
 * 聊天客户端接口
 * 定义了网络通信所需的基本方法
 */
public interface ChatClient {

    /**
     * 连接到服务器
     *
     * @param host 服务器地址
     * @param port 服务器端口
     * @return 是否连接成功
     */
    boolean connect(String host, int port);

    /**
     * 断开连接
     */
    void disconnect();

    /**
     * 是否已连接
     */
    boolean isConnected();

    /**
     * 发送消息
     *
     * @param contactId 联系人ID
     * @param message   消息内容
     * @return 是否发送成功
     */
    boolean sendMessage(int contactId, String message);

    /**
     * 发送消息（带消息类型）
     *
     * @param contactId   联系人ID
     * @param message     消息内容
     * @param messageType 消息类型
     * @return 是否发送成功
     */
    boolean sendMessage(int contactId, String message, Message.MessageType messageType);

    /**
     * 登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 是否登录成功
     */
    boolean login(String username, String password);

    /**
     * 登出
     */
    void logout();

    /**
     * 获取联系人列表
     */
    List<Contact> getContacts();

    /**
     * 获取与指定联系人的历史消息
     *
     * @param contactId 联系人ID
     * @param limit     消息数量限制
     */
    List<Message> getHistoryMessages(int contactId, int limit);

    /**
     * 创建群聊
     *
     * @param groupName 群名称
     * @param memberIds 成员ID列表
     * @return 群聊联系人对象
     */
    Contact createGroup(String groupName, List<Integer> memberIds);

    /**
     * 发送群消息
     *
     * @param groupId 群ID
     * @param message 消息内容
     * @return 是否发送成功
     */
    boolean sendGroupMessage(int groupId, String message);

    /**
     * 获取群成员列表
     *
     * @param groupId 群ID
     * @return 成员列表
     */
    List<Contact.GroupMember> getGroupMembers(int groupId);

    /**
     * 加入群聊
     *
     * @param groupId 群ID
     * @return 是否加入成功
     */
    boolean joinGroup(int groupId);

    /**
     * 退出群聊
     *
     * @param groupId 群ID
     * @return 是否退出成功
     */
    boolean leaveGroup(int groupId);

    /**
     * 获取当前用户信息
     *
     * @return 当前用户ID
     */
    int getCurrentUserId();

    /**
     * 获取当前用户昵称
     *
     * @return 当前用户昵称
     */
    String getCurrentUserNickname();

    /**
     * 修改当前用户昵称
     *
     * @param nickname 新昵称
     * @return 是否修改成功
     */
    boolean updateNickname(String nickname);

    /**
     * 获取可加入的群聊列表
     *
     * @return 群聊列表
     */
    List<Contact> getAvailableGroups();

    /**
     * 设置消息接收监听器
     */
    void setOnMessageReceived(MessageReceivedListener listener);

    /**
     * 设置连接状态监听器
     */
    void setOnConnectionStatusChanged(ConnectionStatusListener listener);

    /**
     * 设置联系人状态变化监听器
     */
    void setOnContactStatusChanged(ContactStatusListener listener);

    /**
     * 设置群聊状态变化监听器
     */
    void setOnGroupStatusChanged(GroupStatusListener listener);

    /**
     * 消息接收监听器接口
     */
    interface MessageReceivedListener {
        void onMessageReceived(int contactId, Message message);
    }

    /**
     * 连接状态监听器接口
     */
    interface ConnectionStatusListener {
        void onConnected();

        void onDisconnected(String reason);

        void onError(String error);
    }

    /**
     * 联系人状态变化监听器接口
     */
    interface ContactStatusListener {
        void onContactStatusChanged(int contactId, String status);

        void onContactOnline(int contactId);

        void onContactOffline(int contactId);
    }

    /**
     * 群聊状态变化监听器接口
     */
    interface GroupStatusListener {
        /**
         * 新群聊可加入
         */
        void onNewGroupAvailable(Contact group);

        /**
         * 群聊信息更新（如成员数变化）
         */
        void onGroupUpdated(int groupId, String groupName, int memberCount);

        /**
         * 新成员加入群聊
         */
        void onGroupMemberJoined(int groupId, int userId, String nickname);

        /**
         * 成功加入群聊
         */
        void onJoinedGroup(Contact group);
    }
}
