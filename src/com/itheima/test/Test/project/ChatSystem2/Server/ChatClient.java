package com.itheima.test.Test.project.ChatSystem2.Server;

import com.itheima.test.Test.project.ChatSystem2.UI.ChatEntryFrame;

import java.net.Socket;

public class ChatClient
{
    public static void main(String[] args)
    {
        try(Socket socket = new Socket(ClientConstant.HOST, ClientConstant.PORT))
        {
            ClientConstant.socket = socket;
            ClientWriter clientWriter = new ClientWriter(socket);
            ClientConstant.clientWriter = clientWriter;
            // 先启动读取线程，确保能接收服务器响应,因为提交任务后线程不一定立即执行，可能导致登陆消息接收失败
            ClientReaderThread readerThread = new ClientReaderThread(socket, null);
            ClientConstant.THREAD_POOL.execute(readerThread);
            // 再创建登录窗口，确保在登录窗口创建之前，读取线程已经启动
            ChatEntryFrame chatEntryFrame = new ChatEntryFrame(clientWriter);
            ClientConstant.chatEntryFrame = chatEntryFrame;
            // 将登录窗口引用设置给读取线程
            readerThread.setChatEntryFrame(chatEntryFrame);
            while (ClientConstant.isRunning){}
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
