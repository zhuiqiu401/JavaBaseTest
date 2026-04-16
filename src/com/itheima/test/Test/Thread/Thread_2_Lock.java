package com.itheima.test.Test.Thread;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Thread_2_Lock
{
    public static void main(String[] args)
    {
        Account account = new Account("1", 1000.0);
        Thread t1 = new MyThread("张三", account);
        Thread t2 = new MyThread("李四", account);
        t1.start();
        t2.start();
        //未上锁情况下，两个同时取钱出现钱不够还取出钱的情况；
    }

    @Data
    @NoArgsConstructor
    public static class Account
    {
        private String ID;
        private double Money;
        private Lock lock = new ReentrantLock();

        public Account(String number, double v)
        {
            ID = number;
            Money = v;
        }

        public void NoLock_DrawMoney(double money)
        {
            if (Money >= money)
            {
                System.out.println(Thread.currentThread().getName() + "取钱成功");
                Money -= money;
                System.out.println(Thread.currentThread().getName() + "剩余" + Money);
            } else
            {
                System.out.println(Thread.currentThread().getName() + "取钱失败，余额不足");
            }
        }

        public synchronized void Sync1_DrawMoney(double money)
        {
            if (Money >= money)
            {
                Money -= money;
                System.out.println(Thread.currentThread().getName() + "取钱成功，剩余" + Money);
            } else
            {
                System.out.println(Thread.currentThread().getName() + "取钱失败，余额不足");
            }
        }

        public void Sync2_DrawMoney(double money)
        {
            synchronized (this)
            {
                if (Money >= money)
                {
                    Money -= money;
                    System.out.println(Thread.currentThread().getName() + "取钱成功，剩余" + Money);
                } else
                {
                    System.out.println(Thread.currentThread().getName() + "取钱失败，余额不足");
                }
            }
        }

        public void Lock_DrawMoney(double money)
        {
            lock.lock();
            if (Money >= money)
            {
                Money -= money;
                System.out.println(Thread.currentThread().getName() + "取钱成功，剩余" + Money);
            } else
            {
                System.out.println(Thread.currentThread().getName() + "取钱失败，余额不足");
            }
            lock.unlock();
        }
    }
}

class MyThread extends Thread
{
    Thread_2_Lock.Account acc;

    public MyThread(String name, Thread_2_Lock.Account acc)
    {
        super(name);
        this.acc = acc;
    }

    public void run()
    {
        acc.Sync2_DrawMoney(800.0);
    }
}