package com.itheima.test.Test.InetAddress;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import static com.itheima.test.Test.InetAddress.Inet_2_UDP1vN_Client.ReadLine;

public class Inet_2_UDP1vN_Server
{
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args)
    {
        try (DatagramSocket socket = new DatagramSocket(8080);)
        {
            System.out.println("Socket created on port 8080");
            byte[] buffer = new byte[1024 * 64];
            Thread readLineThread = new ReadLineThread(Thread.currentThread());
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            receiveData(packet, socket);

        } catch (IOException e)
        {
            throw new RuntimeException(e);
        } finally
        {
            scanner.close();
            System.out.println("Socket closed on port 8080");
        }
    }

    static void receiveData(DatagramPacket packet, DatagramSocket socket) throws IOException
    {
        socket.receive(packet);
        String received = new String(packet.getData(), 0, packet.getLength());
        String result = "[" + CurrentTime() + " " + packet.getSocketAddress() + "] " + received;
        System.out.println(result);
        receiveData(packet, socket);
    }

    static String CurrentTime()
    {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return now.format(formatter);
    }
}

class ReadLineThread extends Thread
{
    Thread mainThread;

    public ReadLineThread(Thread main)
    {
        this.mainThread = main;
        this.start();
    }

    public void run()
    {
        while (true)
        {
            String input = ReadLine();
            if (input.equals("exit")) mainThread.interrupt();
        }
    }
}

