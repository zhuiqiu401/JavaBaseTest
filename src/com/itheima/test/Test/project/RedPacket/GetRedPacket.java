package com.itheima.test.Test.project.RedPacket;

import java.util.List;

public class GetRedPacket extends Thread
{
    private final List<Integer> redPacket;

    public GetRedPacket(List<Integer> redPacket, int name)
    {
        super(String.valueOf(name));
        this.redPacket = redPacket;
    }

    public void run()
    {
        while (true)
        {
            String threadName = Thread.currentThread().getName();
            synchronized (redPacket)
            {
                if (redPacket.isEmpty()) break;//判空写在同步块头防止其他线程等待完成瞬间进入抢空红包
                int index = (int) (Math.random() * redPacket.size());
                System.out.println("员工" + threadName + "获取了" + redPacket.get(index) + "元");
                redPacket.remove(index);
            }
            //休眠随机时间，模拟获取红包过程
            try
            {
                Thread.sleep((long) (Math.random() * 1000));
            } catch (InterruptedException e)
            {
                e.printStackTrace();
            }
        }
    }
}

