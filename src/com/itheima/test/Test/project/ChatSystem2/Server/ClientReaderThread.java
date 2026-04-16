package com.itheima.test.Test.project.ChatSystem2.Server;

import com.itheima.test.Test.project.ChatSystem2.Tool.ColorPrint;
import com.itheima.test.Test.project.ChatSystem2.Tool.MessageType;
import com.itheima.test.Test.project.ChatSystem2.Tool.MessageType.ParsedMessage;
import com.itheima.test.Test.project.ChatSystem2.UI.ChatEntryFrame;
import com.itheima.test.Test.project.ChatSystem2.UI.ClientChatFrame;
import lombok.Getter;
import lombok.Setter;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientReaderThread extends Thread
{
    private Socket socket = null;
    private DataInputStream dis = null;
    private ClientChatFrame clientChatFrame = null;
    @Setter
    private ChatEntryFrame chatEntryFrame = null;
    @Setter
    @Getter
    private boolean isRunning = true;
    private String allClientNames = "";
    // 登录成功后当前用户昵称
    private String nickname = "";

    public ClientReaderThread(Socket socket, ChatEntryFrame chatEntryFrame)
    {
        try
        {
            this.socket = socket;
            dis = new DataInputStream(socket.getInputStream());
            this.chatEntryFrame = chatEntryFrame;
        } catch (IOException e)
        {
            ColorPrint.printMsg(ColorPrint.ColorPrintType.RED, "客户端", "初始化读取流失败");
        }
    }

    public void run()
    {
        ColorPrint.printMsg(ColorPrint.ColorPrintType.GREEN, "客户端", "已连接服务器，开始监听消息");
        handleMessage();
    }

    private void handleMessage()
    {
        while (isRunning)
        {
            try
            {
                String raw = dis.readUTF();
                ColorPrint.printMsg(ColorPrint.ColorPrintType.WHITE, "客户端", "收到: " + raw);

                ParsedMessage msg = MessageType.parse(raw);
                if (msg == null) {
                    ColorPrint.printMsg(ColorPrint.ColorPrintType.YELLOW, "客户端", "消息解析失败: " + raw);
                    continue;
                }

                switch (msg.type)
                {
                    case MessageType.USER_LIST:    // 5: 在线列表更新
                        updateClientList(msg.body);
                        break;
                    case MessageType.PRIVATE_CHAT: // 2: 私聊
                        privateChat(msg.toDisplayText());
                        break;
                    case MessageType.GROUP_CHAT:   // 3: 群聊
                        groupChat(msg.toDisplayText());
                        break;
                    case MessageType.LOGIN_OK:     // 4: 登录成功
                        loginSuccess(msg.body);
                        break;
                    default:
                        ColorPrint.printMsg(ColorPrint.ColorPrintType.YELLOW, "客户端",
                                "未知消息类型: " + msg.type);
                }
            } catch (IOException e)
            {
                ColorPrint.printMsg(ColorPrint.ColorPrintType.RED,
                        socket.getInetAddress().getHostName(), "断开连接或接收异常: " + e.getMessage());
                isRunning = false;
            }
        }
    }

    private void updateClientList(String nameList)
    {
        this.allClientNames = nameList;
        ColorPrint.printMsg(ColorPrint.ColorPrintType.GREEN, "客户端", "在线列表更新：" + nameList);
        if (clientChatFrame != null) {
            javax.swing.SwingUtilities.invokeLater(() -> {
                String[] names = nameList.isEmpty() ? new String[0] : nameList.split(",");
                clientChatFrame.onLineUsers.setListData(names);
            });
        }
    }

    private void privateChat(String displayText)
    {
        if (clientChatFrame != null) {
            // 解析消息判断是否是私聊给自己的
            boolean isSelf = displayText.contains("->") && displayText.contains(nickname);
            javax.swing.SwingUtilities.invokeLater(() ->
                    clientChatFrame.appendMessage(displayText, isSelf));
        }
    }

    private void groupChat(String displayText)
    {
        if (clientChatFrame != null) {
            // 群聊消息，根据发送者判断是否是自己
            boolean isSelf = displayText.startsWith(nickname + ":");
            javax.swing.SwingUtilities.invokeLater(() ->
                    clientChatFrame.appendMessage(displayText, isSelf));
        }
    }

    private void loginSuccess(String body)
    {
        // 从body中提取昵称
        if (body.contains("欢迎 ")) {
            nickname = body.substring(body.indexOf("欢迎 ") + 3).trim();
        }
        ColorPrint.printMsg(ColorPrint.ColorPrintType.GREEN, "客户端", "登录成功: " + body);
        javax.swing.SwingUtilities.invokeLater(() -> {
            clientChatFrame = new ClientChatFrame(allClientNames);
            ClientConstant.clientChatFrame = clientChatFrame;
            // 显示系统欢迎消息
            clientChatFrame.appendSystemMessage(body);
            if (chatEntryFrame != null) {
                chatEntryFrame.dispose();
            }
        });
    }
}

