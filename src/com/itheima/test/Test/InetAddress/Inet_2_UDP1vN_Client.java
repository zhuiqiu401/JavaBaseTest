package com.itheima.test.Test.InetAddress;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class Inet_2_UDP1vN_Client
{
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args)
    {
        try (DatagramSocket socket = new DatagramSocket())
        {
            System.out.println("Socket created on port 8080");
            byte[] data = new byte[1024 * 64];
            DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName("127.0.0.1"), 8080);
            SenderData(socket, packet);
        } catch (Exception e)
        {
            e.printStackTrace();
        } finally
        {
            scanner.close();
            System.out.println("Socket closed");
        }
    }

    static void SenderData(DatagramSocket socket, DatagramPacket packet) throws IOException
    {
        byte[] msgBytes = ReadLine().getBytes();
        packet.setData(msgBytes);
        packet.setLength(msgBytes.length);
        socket.send(packet);
        SenderData(socket, packet);
    }

    static String ReadLine()
    {
        String msg;
        if ((msg = scanner.nextLine()).isEmpty()) ReadLine();
        else if (msg.equals("exit")) {scanner.close(); System.exit(0);}
        return msg;
    }
}
