package com.itheima.test.Test.Thread;

import static java.lang.Thread.sleep;

public class Test_3
{
    //线程1任务里面join一个线程0会导致立即暂停当前线程1任务，并且等待join的线程0执行完毕在执行join语句下面的任务
    public static void main(String[] args)
    {
        //new一个线程
        Thread thread0 = new Thread(new Runnable_1());
        thread0.start();

        //创建线程1，传入线程参数0
        Thread thread1 = new Thread(new Runnable_2(thread0));
        thread1.start();

        //创建线程2，传入线程参数1
        Thread thread2 = new Thread(new Runnable_2(thread1));
        thread2.start();
    }

    static class Runnable_1 implements Runnable
    {
        @Override
        public void run()
        {
            //获取当前线程名字
            String name = Thread.currentThread().getName();
            for (int i = 0; i < 100; i++)
            {
                System.out.println(name + "运行-" + i);
                try {sleep(100);} catch (InterruptedException e) {e.printStackTrace();} // 增加100ms延迟
            }
        }
    }

    static class Runnable_2 implements Runnable
    {
        Thread threadJoin;

        public Runnable_2(Thread thread)
        {
            threadJoin = thread;
        }

        @Override
        public void run()
        {
            //获取当前线程名字
            String name = Thread.currentThread().getName();
            for (int i = 0; i < 100; i++)
            {
                //当i==10时，join一个线程
                if (i == 5)
                {
                    try {threadJoin.join(1000);} catch (InterruptedException e) {e.printStackTrace();}
                    System.out.println(name + "线程已加入");
                }
                System.out.println(name + "运行-" + i);
                //try { sleep(100); } catch (InterruptedException e) { e.printStackTrace(); } // 增加100ms延迟
            }
        }
    }
}
