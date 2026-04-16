package com.itheima.test.Test.project.ChatSystem2.Server;

import com.itheima.test.Test.project.ChatSystem2.Tool.ColorPrint;
import com.itheima.test.Test.project.ChatSystem2.Tool.MessageType;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class ServerCommandThread extends Thread
{
    private final ServerSocket serverSocket;
    private boolean running = true;
    private final Scanner scanner = new Scanner(System.in);

    public ServerCommandThread(ServerSocket serverSocket)
    {
        this.serverSocket = serverSocket;
        ServerConstant.serverCommandThread = this;
    }
    public void run()
    {
        commandHandler();
    }
    public void commandHandler()
    {
        System.out.println("\u001B[36m" + "Available commands:" + "\u001B[0m");
        System.out.println("  list - Show connected clients");
        System.out.println("  send <address> <message> - Send message to specific client");
        System.out.println("  broadcast <message> - Send message to all clients");
        System.out.println("  stop - Stop server");
        while (running)
        {
            String input = scanner.nextLine().trim();//trim()去除开头和结尾的空格
            if (!input.startsWith("/")) continue;
            input = input.substring(1).trim();
            //把下面改回if-else的，不用switch
            if (input.startsWith("stop")) stopServer();
            else if (input.startsWith("list")) listConnectedClients();
            else if (input.startsWith("send")) sendOneClientMessage(input.substring(4));
            else if (input.startsWith("broadcast")) broadcastMessage(input.substring(9));
            else ColorPrint.printMsg(ColorPrint.ColorPrintType.RED, "Server", "Unknown command. Available: list, send, broadcast, stop");
            ServerConstant.THREAD_POOL.shutdown();
        }
    }

    private void broadcastMessage(String message)
    {
        String packet = MessageType.buildGroupChat("服务器", message.trim());
        for (Socket clientSocket : ServerConstant.ONLINE_USER_MAP.keySet())
        {
            try
            {
                DataOutputStream dataOutputStream = new DataOutputStream(clientSocket.getOutputStream());
                dataOutputStream.writeUTF(packet);
                dataOutputStream.flush();
            } catch (IOException e)
            {
                ColorPrint.printMsg(ColorPrint.ColorPrintType.RED, "Server",
                        "Failed to broadcast message to " + ServerConstant.ONLINE_USER_MAP.get(clientSocket));
            }
        }
    }
    private void stopServer()
    {
        running = false;
        if (scanner != null) scanner.close();
        try
        {
            serverSocket.close();
        } catch (IOException e)
        {
            ColorPrint.printMsg(ColorPrint.ColorPrintType.RED, "Server", "Failed to close server socket");
        }
        ColorPrint.printMsg(ColorPrint.ColorPrintType.GREEN, "Server", "stopped");
        ServerConstant.isRunning = false;
        ServerConstant.ONLINE_USER_MAP.forEach((clientSocket, name) -> {
            try {
                clientSocket.close();
            } catch (IOException ex) {
                ColorPrint.printMsg(ColorPrint.ColorPrintType.RED, "Server", "Failed to close client socket: " + ServerConstant.ONLINE_USER_MAP.get(clientSocket));
            }
        });
        ServerConstant.serverCommandFrame.appendSystemMessage("Server is stopping...");
        ServerConstant.serverCommandFrame.dispose();
        ServerConstant.THREAD_POOL.shutdown();
    }
    private void listConnectedClients()
    {
        // 显示已连接的客户端
        //获取map的值，用StringBulider拼接所有名字，然后用Color Print打印
        StringBuilder sb = new StringBuilder();
        //得到名字和ip
        for (Socket clientSocket : ServerConstant.ONLINE_USER_MAP.keySet())
        {
            sb.append("[").append(ServerConstant.ONLINE_USER_MAP.get(clientSocket)).append("-").append(clientSocket.getRemoteSocketAddress().toString()).append("]");
        }
        ServerConstant.serverCommandFrame.appendSystemMessage(sb.toString());
        ColorPrint.printMsg(ColorPrint.ColorPrintType.WHITE, "Server", "Connected clients: " + sb.toString());
    }
    private void sendOneClientMessage(String input)
    {
        // 解析命令: send <address> <message>
        String[] parts = input.split(" ", 2);
        if (parts.length>=2)
        {
            String targetAddress = parts[0].trim();
            String messageContent = parts[1].trim();
            //根据目标地址找到对应socket
            Socket targetClientSocket = ServerConstant.findSocketByRemoteAddress(targetAddress);
            // 先检查 socket 是否为 null，再获取用户名
            if (targetClientSocket != null)
            {
                String targetClientName = ServerConstant.ONLINE_USER_MAP.get(targetClientSocket);

                // Send the message to the target client
                ColorPrint.printMsg(ColorPrint.ColorPrintType.WHITE, "Server", "Sending message to " + targetAddress + ": " + messageContent);
                try {
                    DataOutputStream dataOutputStream = new DataOutputStream(targetClientSocket.getOutputStream());
                    dataOutputStream.writeUTF(MessageType.buildPrivateChat("服务器", targetClientName, messageContent));
                    dataOutputStream.flush();
                } catch (IOException e)
                {
                    ColorPrint.printMsg(ColorPrint.ColorPrintType.RED, "Server", "Failed to send message to " + targetAddress);
                    ServerConstant.serverCommandFrame.appendSystemMessage("Failed to send message to " + targetAddress);
                }
            }
            else
            {
                ColorPrint.printMsg(ColorPrint.ColorPrintType.YELLOW, "Server", "未找到客户端: " + targetAddress);
                ServerConstant.serverCommandFrame.appendSystemMessage("未找到客户端: " + targetAddress);
            }
        } else
        {
            System.err.println("Usage: send <address> <message>");
            ServerConstant.serverCommandFrame.appendSystemMessage("Usage: send <address> <message>");
        }
    }
    public void executeCommand(String command)
    {
        String input = command.trim();
        if (!input.startsWith("/")) return;
        input = input.substring(1).trim();
        //把下面改回if-else的，不用switch
        if (input.startsWith("stop")) stopServer();
        else if (input.startsWith("list")) listConnectedClients();
        else if (input.startsWith("send")) sendOneClientMessage(input.substring(4));
        else if (input.startsWith("broadcast")) broadcastMessage(input.substring(9));
        else ColorPrint.printMsg(ColorPrint.ColorPrintType.RED, "Server", "Unknown command. Available: list, send, broadcast, stop");
    }
}
