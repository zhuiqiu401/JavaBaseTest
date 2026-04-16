package com.itheima.test.Test.Thread;

public class Thread_Test
{
    public static void main(String[] args)
    {

        //把接口作为参数进行传递，可以使用lambda表达式
        //下面括号里面的内容，是Runnable接口的run方法的实现
        new java.lang.Thread(() -> {
            for (int i = 0; i < 10; i++)
            {
                System.out.println("Thread-1运行-" + i);
                Sleep(100); // 增加100ms延迟
            }
        }).start();

        //使用实现类
        java.lang.Thread thread1 = new java.lang.Thread(new MyThread());
        thread1.start();

        //通过传递任务来解耦合
        Runnable runnable = new MyRunnable();
        java.lang.Thread thread2 = new java.lang.Thread(runnable);
        thread2.start();
    }

    static void Sleep(long ms)
    {
        try
        {
            java.lang.Thread.sleep(ms);
        } catch (InterruptedException e)
        {
            e.printStackTrace();
        }
    }

    static class MyRunnable implements Runnable
    {
        @Override
        public void run()
        {
            for (int i = 0; i < 10; i++)
            {
                System.out.println(java.lang.Thread.currentThread().getName() + "运行-" + i);
                Sleep(100); // 增加100ms延迟
            }
        }
    }

    static class MyThread extends java.lang.Thread
    {
        @Override
        public void run()
        {
            for (int i = 0; i < 10; i++)
            {
                System.out.println(java.lang.Thread.currentThread().getName() + "运行-" + i);
                Sleep(100);
            }
        }
    }
}