package com.itheima.test.Test.project.ChatSystem2.Server;

import com.itheima.test.Test.project.ChatSystem2.Tool.ColorPrint;
import com.itheima.test.Test.project.ChatSystem2.Tool.MessageType;
import com.itheima.test.Test.project.ChatSystem2.Tool.MessageType.ParsedMessage;
import lombok.Getter;
import lombok.Setter;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;


public class ServerReaderThread extends Thread
{
    private final Socket socket;
    private final DataInputStream dis;
    private final DataOutputStream dos;
    @Getter
    @Setter
    private Boolean isRunning = true;

    public ServerReaderThread(Socket socket) throws IOException
    {
        this.socket = socket;
        this.dis = new DataInputStream(socket.getInputStream());
        this.dos = new DataOutputStream(socket.getOutputStream());
    }

    public void run()
    {
        handleMessage();
    }

    private void handleMessage()
    {
        while (isRunning)
        {
            try
            {
                String raw = dis.readUTF();
                ColorPrint.printMsg(ColorPrint.ColorPrintType.WHITE,
                        socket.getRemoteSocketAddress().toString(), "收到消息: " + raw);

                ParsedMessage msg = MessageType.parse(raw);
                if (msg == null) {
                    ColorPrint.printMsg(ColorPrint.ColorPrintType.YELLOW, "服务器", "消息解析失败: " + raw);
                    ServerConstant.serverCommandFrame.appendGroupMessage(ServerConstant.ONLINE_USER_MAP.get(socket), "消息解析失败: " + raw);
                    continue;
                }

                switch (msg.type)
                {
                    case MessageType.LOGIN:        // 1: 登录
                        Login(msg.body);
                        break;
                    case MessageType.PRIVATE_CHAT: // 2: 私聊
                        // TODO: 私聊转发逻辑
                        break;
                    case MessageType.GROUP_CHAT:   // 3: 群聊
                        groupChat(msg.sender, msg.body);
                        break;
                    default:
                        ColorPrint.printMsg(ColorPrint.ColorPrintType.YELLOW, "服务器",
                                "未知消息类型: " + msg.type);
                        ServerConstant.serverCommandFrame.appendGroupMessage(ServerConstant.ONLINE_USER_MAP.get(socket), "未知消息类型: " + msg.type);
                }
            } catch (IOException e)
            {
                ServerConstant.ONLINE_USER_MAP.remove(socket);
                ColorPrint.printMsg(ColorPrint.ColorPrintType.RED,
                        socket.getRemoteSocketAddress().toString(), "断开连接或者接收异常: " + e.getMessage());
                ServerConstant.serverCommandFrame.appendGroupMessage(ServerConstant.ONLINE_USER_MAP.get(socket), "断开连接或者接收异常: " + e.getMessage());
                updateClientList();
                isRunning = false;
            }
        }
    }

    private void Login(String userName)
    {
        try
        {
            ServerConstant.ONLINE_USER_MAP.put(socket, userName);
            ColorPrint.printMsg(ColorPrint.ColorPrintType.GREEN,
                    socket.getRemoteSocketAddress().toString(), "[登录] " + userName + " 登录成功");
            //获取用户地址
            String userAddress = socket.getRemoteSocketAddress().toString();
            ServerConstant.serverCommandFrame.appendSystemMessage("[" + userAddress + "] " + userName + " 登录成功");
            // 回复登录成功
            dos.writeUTF(MessageType.buildLoginOk("登录成功，欢迎 " + userName));
            dos.flush();
            // 广播在线列表更新
            updateClientList();
        } catch (IOException e)
        {
            ColorPrint.printMsg(ColorPrint.ColorPrintType.RED,
                    socket.getRemoteSocketAddress().toString(), "[登录] 异常");
            ServerConstant.serverCommandFrame.appendSystemMessage("[登录] 异常");
        }
    }

    // 登陆后更新客户端在线人数列表
    private void updateClientList()
    {
        String allClientNames = String.join(",", ServerConstant.ONLINE_USER_MAP.values());
        ColorPrint.printMsg(ColorPrint.ColorPrintType.WHITE, "服务器", "广播在线列表：" + allClientNames);
        ServerConstant.serverCommandFrame.appendSystemMessage("广播在线列表：" + allClientNames);
        String packet = MessageType.buildUserList(allClientNames);
        for (Socket clientSocket : ServerConstant.ONLINE_USER_MAP.keySet())
        {
            try
            {
                DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());
                out.writeUTF(packet);
                out.flush();
            } catch (IOException e)
            {
                ColorPrint.printMsg(ColorPrint.ColorPrintType.RED,
                        clientSocket.getRemoteSocketAddress().toString(), "广播在线列表异常");
                ServerConstant.serverCommandFrame.appendSystemMessage("广播在线列表异常");
            }
        }
    }

    // 群聊转发
    private void groupChat(String senderName, String message)
    {
        ColorPrint.printMsg(ColorPrint.ColorPrintType.WHITE, senderName, "[群聊] " + message);
        String packet = MessageType.buildGroupChat(senderName, message);
        ServerConstant.serverCommandFrame.appendGroupMessage(senderName, message);
        for (Socket clientSocket : ServerConstant.ONLINE_USER_MAP.keySet())
        {
            try
            {
                DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());
                out.writeUTF(packet);
                out.flush();
            } catch (IOException e)
            {
                ColorPrint.printMsg(ColorPrint.ColorPrintType.RED,
                        clientSocket.getRemoteSocketAddress().toString(),
                        "转发群聊失败 -> " + ServerConstant.ONLINE_USER_MAP.get(clientSocket));
                ServerConstant.serverCommandFrame.appendSystemMessage("转发群聊失败 -> " + ServerConstant.ONLINE_USER_MAP.get(clientSocket));
            }
        }
    }
}

