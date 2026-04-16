package com.itheima.test.Test.project.ChatSystem2.Server;

import com.itheima.test.Test.project.ChatSystem2.Tool.ColorPrint;
import com.itheima.test.Test.project.ChatSystem2.UI.ServerCommandFrame;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer
{
    public static void main(String[] args)
    {
        ColorPrint.printMsg(ColorPrint.ColorPrintType.GREEN, "Chat Server", "is running...");
        startServer();
    }

    public static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(ServerConstant.PORT)) {
            ServerConstant.serverCommandFrame = new ServerCommandFrame();
            ServerConstant.serverSocket = serverSocket;
            ServerConstant.THREAD_POOL.execute(new ServerCommandThread(serverSocket));
            while (ServerConstant.isRunning) {
                Socket socket = serverSocket.accept();
                ServerConstant.THREAD_POOL.execute(new ServerReaderThread(socket));
                ColorPrint.printMsg(ColorPrint.ColorPrintType.GREEN, socket.getRemoteSocketAddress().toString(), "已连接");
            }
        } catch (IOException e) {
            ColorPrint.printMsg(ColorPrint.ColorPrintType.RED, "服务器", "服务器启动异常或者已经关闭: " + e.getMessage());
        }
    }

}
