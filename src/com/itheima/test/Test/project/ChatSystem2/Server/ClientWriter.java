package com.itheima.test.Test.project.ChatSystem2.Server;

import com.itheima.test.Test.project.ChatSystem2.Tool.ColorPrint;
import com.itheima.test.Test.project.ChatSystem2.Tool.MessageType;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

/**
 * 客户端消息发送器 - 封装客户端向服务器发送消息的操作
 */
public class ClientWriter
{
    private final Socket socket;
    private final DataOutputStream dos;

    public ClientWriter(Socket socket) throws IOException
    {
        this.socket = socket;
        this.dos = new DataOutputStream(socket.getOutputStream());
    }

    /**
     * 发送登录请求
     * @param nickname 昵称
     * @return 发送结果提示
     */
    public String sendLogin(String nickname)
    {
        return send(MessageType.buildLogin(nickname));
    }

    /**
     * 发送群聊消息
     * @param nickname 发送者昵称
     * @param message  消息内容
     * @return 发送结果提示
     */
    public String sendGroupChat(String nickname, String message)
    {
        return send(MessageType.buildGroupChat(nickname, message));
    }

    /**
     * 发送私聊消息
     * @param nickname 发送者昵称
     * @param receiver 接收者昵称
     * @param message  消息内容
     * @return 发送结果提示
     */
    public String sendPrivateChat(String nickname, String receiver, String message)
    {
        return send(MessageType.buildPrivateChat(nickname, receiver, message));
    }

    /**
     * 底层发送方法
     */
    private String send(String msg)
    {
        try
        {
            dos.writeUTF(msg);
            dos.flush();
            ColorPrint.printMsg(ColorPrint.ColorPrintType.WHITE, "本地", "发送: " + msg);
            return "消息发送成功";
        } catch (IOException e)
        {
            return "消息发送失败: " + e.getMessage();
        }
    }
}

