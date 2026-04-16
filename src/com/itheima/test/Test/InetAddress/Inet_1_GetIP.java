package com.itheima.test.Test.InetAddress;

import java.net.InetAddress;

public class Inet_1_GetIP
{
    public static void main(String[] args)
    {
        try
        {
            InetAddress inet = InetAddress.getByName("www.baidu.com");
            System.out.println(inet.getHostName());
            System.out.println(inet.getHostAddress());
            System.out.println(inet.isReachable(3000) + "\n");

            InetAddress inet1 = InetAddress.getLocalHost();
            System.out.println(inet1.getHostName());
            System.out.println(inet1.getHostAddress());
            System.out.println(inet1.isReachable(3000) + "\n");

            InetAddress inet2 = InetAddress.getByName("10.20.255.4");
            System.out.println(inet2.getHostName());
            System.out.println(inet2.getHostAddress());
            System.out.println(inet2.isReachable(3000) + "\n");
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }
}
