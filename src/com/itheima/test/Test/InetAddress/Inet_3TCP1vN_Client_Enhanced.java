package com.itheima.test.Test.InetAddress;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class Inet_3TCP1vN_Client_Enhanced
{
    public static void main(String[] args)
    {
        createSocket(8080);
    }
    
    public static void startClient(Socket socket, Scanner scanner) throws Exception
    {
        // 启动接收消息的线程
        Thread receiveThread = new Thread(() -> receiveMessage(socket));
        receiveThread.setDaemon(true);
        receiveThread.start();
        
        // 主线程用于发送消息
        DataOutputStream dataOutputStream = new DataOutputStream(socket.getOutputStream());
        sendMessage(dataOutputStream, scanner);
    }
    
    // 接收服务器发来的消息
    public static void receiveMessage(Socket socket)
    {
        try (DataInputStream dataInputStream = new DataInputStream(socket.getInputStream()))
        {
            while (true)
            {
                String message = dataInputStream.readUTF();
                System.out.println("\u001B[35m" + "[Server] " + message + "\u001B[0m");
                System.out.print("\u001B[32m" + "-> " + "\u001B[0m");
            }
        } catch (Exception e)
        {
            System.out.println("\u001B[31m" + "Connection lost" + "\u001B[0m");
        }
    }
    
    public static void sendMessage(DataOutputStream dataOutputStream, Scanner scanner) throws Exception
    {
        while (true)
        {
            System.out.print("\u001B[32m" + "-> " + "\u001B[0m");
            String message = scanner.nextLine();
            if (message.equals("exit")) break;
            else if (!message.isEmpty())
            {
                dataOutputStream.writeUTF(message);
                dataOutputStream.flush();
            }
        }
    }
    
    public static void createSocket(int port)
    {
        try (Socket socket = new Socket("127.0.0.1", port); Scanner scanner = new Scanner(System.in))
        {
            //打印绿色连接信息
            System.out.println("\u001B[32m" + "Client started" + "\u001B[0m");
            startClient(socket, scanner);
        } catch (Exception e)
        {
            System.err.println("Failed to connect to server: " + e.getMessage());
        }
    }
}
