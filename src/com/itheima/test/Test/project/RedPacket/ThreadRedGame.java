package com.itheima.test.Test.project.RedPacket;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ThreadRedGame
{
    public static void main(String[] args)
    {
        List<Integer> redPacket = getRedPacket();
        for (int i = 0; i < 100; i++)
        {
            new GetRedPacket(redPacket, i).start();
        }
    }

    public static List<Integer> getRedPacket()
    {
        //小红包1-30元，占比80：大红包31-100元，占比20，总共200个红包
        List<Integer> redPacket = new ArrayList<>();
        Random random = new Random();
        for (int i = 0; i < 160; i++)
        {
            int red = random.nextInt(30) + 1;
            redPacket.add(red);
        }
        for (int i = 0; i < 40; i++)
        {
            int red = random.nextInt(70) + 31;
            redPacket.add(red);
        }
        return redPacket;
    }
}
