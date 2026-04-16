package com.itheima.test.Test.InetAddress;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.*;

import static com.itheima.test.Test.InetAddress.Inet_2_UDP1vN_Server.CurrentTime;

public class Inet_3TCP1vN_Server
{
    static ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(5, 5, 10,
            TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(3), new ThreadPoolExecutor.AbortPolicy());
    public static void main(String[] args)
    {
        //绿色启动信息
        System.out.println("\u001B[32m" + "Server started" + "\u001B[0m");
        //给线程池自己提供一个任务，检测输入，如果输入为stop就停止
        threadPoolExecutor.execute(Inet_3TCP1vN_Server::ServerCommand);
        threadPoolExecutor.execute(() -> createSocket(8080));
    }
    public static void startServer(ServerSocket serverSocket) throws IOException
    {
        Socket socket = serverSocket.accept();
        threadPoolExecutor.execute(() -> {
            try
            {
                startServer(serverSocket);
            } catch (IOException e)
            {
                throw new RuntimeException(e);
            }
        });
        InputStream inputStream = socket.getInputStream();
        DataInputStream dataInputStream = new DataInputStream(inputStream);
        //打印绿色连接信息
        System.out.println("\u001B[32m" + "Client connected: " + socket.getRemoteSocketAddress() + "\u001B[0m");
        handleClient(socket, dataInputStream, serverSocket);
    }
    public static void handleClient(Socket socket, DataInputStream dataInputStream, ServerSocket serverSocket)
    {
        while (true)
        {
            try
            {
                String message = dataInputStream.readUTF();
                String result = "[" + CurrentTime() + " " + socket.getRemoteSocketAddress() + "] " + message;
                System.out.println(result);
            } catch (Exception e)
            {
                //打印红色断开信息
                System.out.println("\u001B[31m" + "[" + CurrentTime() + " " + socket.getRemoteSocketAddress() + " disconnected]" + "\u001B[0m");
                break;
            }
        }
    }
    public static void createSocket(int port)
    {
        try (ServerSocket serverSocket = new ServerSocket(port))
        {
            startServer(serverSocket);
            while (true)
            {
            }
        } catch (Exception e)
        {
            e.fillInStackTrace();
        }
    }
    public static void ServerCommand()
    {
        Scanner scanner = new Scanner(System.in);
        while (true)
        {
            String input = scanner.nextLine();
            if (input.equals("stop"))
            {
                scanner.close();
                System.out.println("\u001B[32m" + "Server stopped" + "\u001B[0m");
                break;
            }
        }
        threadPoolExecutor.shutdown();
    }
}
