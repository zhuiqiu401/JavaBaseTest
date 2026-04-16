package com.itheima.test.Test.project.ChatSystem2.Tool;

import com.itheima.test.Test.project.ChatSystem2.Server.ClientConstant;

/**
 * 消息工具类 - 统一管理消息类型、打包和解析
 *
 * 统一消息格式：类型码@发送者@时间@消息体
 *   示例： 3@张三@12:30:00@大家好
 *   逐字段分隔符为 '@'，最多分成4分 (type, sender, time, body)
 */
public class MessageType
{
    // ==================== 消息类型常量 ====================
    /** 登录请求: 客户端 -> 服务器 */
    public static final int LOGIN        = 1;
    /** 私聊消息: 双向 */
    public static final int PRIVATE_CHAT = 2;
    /** 群聊消息: 双向 */
    public static final int GROUP_CHAT   = 3;
    /** 登录成功回复: 服务器 -> 客户端 */
    public static final int LOGIN_OK     = 4;
    /** 在线列表更新: 服务器 -> 客户端 */
    public static final int USER_LIST    = 5;

    // 分隔符
    private static final String SEP = "@";

    // ==================== 打包方法 ====================

    /**
     * 打包登录请求
     * @param nickname 昵称
     * @return 格式： "1@IP地址@time@nickname"
     */
    public static String buildLogin(String nickname) {
        return LOGIN + SEP + ClientConstant.socket.getInetAddress()+ SEP + ColorPrint.GetCurrentTime() + SEP + nickname;
    }

    /**
     * 打包登录成功回复
     * @param message 提示内容
     * @return 格式： "4@服务器@time@登录成功"
     */
    public static String buildLoginOk(String message) {
        return LOGIN_OK + SEP + "服务器" + SEP + ColorPrint.GetCurrentTime() + SEP + message;
    }

    /**
     * 打包在线列表更新
     * @param nameList 逗号分隔的昵称列表
     * @return 格式： "5@服务器@time@name1,name2"
     */
    public static String buildUserList(String nameList) {
        return USER_LIST + SEP + "服务器" + SEP + ColorPrint.GetCurrentTime() + SEP + nameList;
    }

    /**
     * 打包群聊消息
     * @param sender  发送者
     * @param message 消息内容
     * @return 格式： "3@sender@time@message"
     */
    public static String buildGroupChat(String sender, String message) {
        return GROUP_CHAT + SEP + sender + SEP + ColorPrint.GetCurrentTime() + SEP + message;
    }

    /**
     * 打包私聊消息
     * @param sender   发送者
     * @param receiver 接收者
     * @param message  消息内容
     * @return 格式： "2@sender@time@receiver:message"
     */
    public static String buildPrivateChat(String sender, String receiver, String message) {
        return PRIVATE_CHAT + SEP + sender + SEP + ColorPrint.GetCurrentTime() + SEP + receiver + ":" + message;
    }

    // ==================== 解析方法 ====================

    /**
     * 解析消息包，返回 ParsedMessage 对象
     * @param raw 原始字符串
     * @return ParsedMessage 对象，解析失败时返回 null
     */
    public static ParsedMessage parse(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        // 去除末尾 \r\n
        raw = raw.trim();
        String[] parts = raw.split(SEP, 4);
        if (parts.length < 2) return null;
        try {
            int type   = Integer.parseInt(parts[0]);
            String sender = parts.length > 1 ? parts[1] : "";
            String time   = parts.length > 2 ? parts[2] : "";
            String body   = parts.length > 3 ? parts[3] : "";
            return new ParsedMessage(type, sender, time, body);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ==================== 消息封装类 ====================

    /**
     * 解析后的消息对象
     */
    public static class ParsedMessage {
        public final int    type;    // 消息类型
        public final String sender;  // 发送者
        public final String time;    // 时间
        public final String body;    // 消息体

        public ParsedMessage(int type, String sender, String time, String body) {
            this.type   = type;
            this.sender = sender;
            this.time   = time;
            this.body   = body;
        }

        /** 格式化显示内容，用于UI展示 */
        public String toDisplayText() {
            return String.format("[%s %s] %s", time, sender, body);
        }

        @Override
        public String toString() {
            return String.format("ParsedMessage{type=%d, sender='%s', time='%s', body='%s'}",
                    type, sender, time, body);
        }
    }
}
