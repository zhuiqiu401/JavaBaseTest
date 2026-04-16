package com.itheima.test.Test.InetAddress;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class Inet_3_TCP1vN_Client
{
    public static void main(String[] args)
    {
        createSocket(8080);
    }
    public static void startClient(Socket socket, Scanner scanner) throws Exception
    {
        DataOutputStream dataOutputStream = new DataOutputStream(socket.getOutputStream());
        sendMessage(dataOutputStream, scanner);
    }
    public static void sendMessage(DataOutputStream dataOutputStream, Scanner scanner) throws Exception
    {
        while (true)
        {
            System.out.print("->");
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
        try (Socket socket = new Socket("127.0.0.1", port);Scanner scanner = new Scanner(System.in))
        {
            //打印绿色连接信息
            System.out.println("\u001B[32m" + "Client started" + "\u001B[0m");
            startClient(socket, scanner);
        } catch (Exception e)
        {
            e.fillInStackTrace();
        }
    }
}
