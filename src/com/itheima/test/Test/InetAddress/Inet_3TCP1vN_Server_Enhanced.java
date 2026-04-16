package com.itheima.test.Test.InetAddress;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.*;
import java.util.concurrent.ConcurrentHashMap;

import static com.itheima.test.Test.InetAddress.Inet_2_UDP1vN_Server.CurrentTime;

public class Inet_3TCP1vN_Server_Enhanced
{
    // 使用ConcurrentHashMap存储所有连接的客户端，key为客户端地址，value为Socket
    static ConcurrentHashMap<String, Socket> clientMap = new ConcurrentHashMap<>();
    static ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(5, 5, 10,
            TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(3), new ThreadPoolExecutor.AbortPolicy());
    static boolean running = true; // 标记服务器是否正在运行
    public static void main(String[] args)
    {
        //绿色启动信息
        System.out.println("\u001B[32m" + "Server started" + "\u001B[0m");
        threadPoolExecutor.execute(() -> createSocket(8080));
    }
    
    public static void startServer(ServerSocket serverSocket) throws IOException
    {
        Socket socket = serverSocket.accept();
        String clientAddress = socket.getRemoteSocketAddress().toString();

        // 将客户端添加到map中
        clientMap.put(clientAddress, socket);
        System.out.println("\u001B[32m" + "Client connected: " + clientAddress + " (Total: " + clientMap.size() + ")" + "\u001B[0m");

        if(running) threadPoolExecutor.execute(() -> {
            try
            {
                startServer(serverSocket);
            } catch (IOException e)
            {
                //打印红色线程池信息
                if(running) System.out.println("\u001B[31m" + "Thread pool error: " + e.getMessage() + "\u001B[0m");
            }
        });
        PrintWriter dataOutputStream = new PrintWriter(socket.getOutputStream());
        dataOutputStream.println("HTTP/1.1 200 OK");
        dataOutputStream.println("Content-Type: text/html; charset=UTF-8");
        dataOutputStream.write("\r\n");
        dataOutputStream.println("<html><body>");
        dataOutputStream.println("<h1>Hello, World!</h1>");
        dataOutputStream.println("<img src=\"https://www.baidu.com/img/bd_logo1.png\" alt=\"Baidu\">");
        dataOutputStream.println("</body></html>");
        dataOutputStream.flush();
        // 为每个客户端启动一个线程处理消息
        handleClient(socket, clientAddress);
    }
    
    public static void handleClient(Socket socket, String clientAddress)
    {
        try (DataInputStream dataInputStream = new DataInputStream(socket.getInputStream()))
        {
            while (running)
            {
                String message = dataInputStream.readUTF();
                String result = "[" + CurrentTime() + " " + clientAddress + "] " + message;
                System.out.println(result);
            }
        } catch (Exception e)
        {
            //打印红色断开信息
            System.out.println("\u001B[31m" + "[" + CurrentTime() + " " + clientAddress + " disconnected]" + "\u001B[0m");
            // 从map中移除断开的客户端
            try
            {
                clientMap.remove(clientAddress).close();
            } catch (IOException ex)
            {
                //打印红色移除失败信息
                System.out.println("\u001B[31m" + "Failed to remove client " + clientAddress + "\u001B[0m");
            }
        }
    }
    
    // 向指定客户端发送消息
    public static void sendMessageToClient(String targetAddress, String message)
    {
        Socket targetSocket = clientMap.get(targetAddress);
        if (targetSocket != null && !targetSocket.isClosed())
        {
            DataOutputStream dos=null;
            try
            {
                dos = new DataOutputStream(targetSocket.getOutputStream());
                dos.writeUTF(message);
                dos.flush();
                System.out.println("\u001B[36m" + "Message sent to " + targetAddress + "\u001B[0m");
            } catch (IOException e)
            {
                System.err.println("Failed to send message to " + targetAddress + ": " + e.getMessage());
            }
        } else
        {
            System.err.println("Client not found: " + targetAddress);
        }
    }
    
    // 向所有客户端广播消息
    public static void broadcastMessage(String message)
    {
        for (String address : clientMap.keySet())
        {
            sendMessageToClient(address, message);
        }
    }
    
    // 显示所有连接的客户端
    public static void showConnectedClients()
    {
        System.out.println("\u001B[33m" + "Connected clients (" + clientMap.size() + "):" + "\u001B[0m");
        for (String address : clientMap.keySet())
        {
            Socket socket = clientMap.get(address);
            String status = (socket != null && !socket.isClosed()) ? "Connected" : "Disconnected";
            System.out.println("  - " + address + " [" + status + "]");
        }
    }
    
    // 命令行处理器
    public static void commandHandler(ServerSocket serverSocket)
    {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\u001B[36m" + "Available commands:" + "\u001B[0m");
        System.out.println("  list - Show connected clients");
        System.out.println("  send <address> <message> - Send message to specific client");
        System.out.println("  broadcast <message> - Send message to all clients");
        System.out.println("  stop - Stop server");
        
        while (true)
        {
            System.out.print("\u001B[36m" + "Server> " + "\u001B[0m");
            String input = scanner.nextLine().trim();
            
            if (input.equals("stop"))//关闭ServerSocket和线程池,所有客户端Socket保证能正常断开所有连接停止服务器并且避免资源泄漏
            {
                scanner.close();
                try
                {
                    serverSocket.close();
                } catch (IOException e)
                {
                    throw new RuntimeException(e);
                }
                System.out.println("\u001B[32m" + "Server stopped" + "\u001B[0m");
                running = false;
                clientMap.forEach((s, clientSocket) -> {
                    try {
                        clientSocket.close();
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                });
                break;
            } else if (input.equals("list"))
            {
                showConnectedClients();
            } else if (input.startsWith("send "))
            {
                // 解析命令: send <address> <message>
                String[] parts = input.split(" ", 3);
                if (parts.length >= 3)
                {
                    String targetAddress = parts[1];
                    String message = parts[2];
                    sendMessageToClient(targetAddress, message);
                } else
                {
                    System.err.println("Usage: send <address> <message>");
                }
            } else if (input.startsWith("broadcast "))
            {
                String message = input.substring("broadcast ".length());
                broadcastMessage(message);
            } else if (!input.isEmpty())
            {
                System.err.println("Unknown command. Available: list, send, broadcast, stop");
            }
        }
        threadPoolExecutor.shutdown();
    }
    
    public static void createSocket(int port)
    {
        try (ServerSocket serverSocket = new ServerSocket(port))
        {
            threadPoolExecutor.execute(() -> commandHandler(serverSocket));
            startServer(serverSocket);
            while (running)
            {
            }
        } catch (Exception e)
        {
            //打印红色创建失败信息
            System.out.println("\u001B[31m" + "ServerSocket closed: " + e.getMessage() + "\u001B[0m");
        }
    }
}
