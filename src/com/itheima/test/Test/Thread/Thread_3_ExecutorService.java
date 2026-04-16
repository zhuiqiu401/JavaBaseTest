package com.itheima.test.Test.Thread;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class Thread_3_ExecutorService
{
    public static void main(String[] args)
    {
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(3, 5, 10,
                TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(3), new ThreadPoolExecutor.AbortPolicy());
        threadPoolExecutor.execute(new MyThread());
        threadPoolExecutor.execute(new MyThread());
        threadPoolExecutor.execute(new MyThread());//前三个线程接收
        threadPoolExecutor.execute(new MyThread());
        threadPoolExecutor.execute(new MyThread());
        threadPoolExecutor.execute(new MyThread());//这三个存在任务队列
        threadPoolExecutor.execute(new MyThread());
        threadPoolExecutor.execute(new MyThread());//这两个临时线程创建接受
        threadPoolExecutor.execute(new MyThread());//这里满了到了线程拒绝策略

        threadPoolExecutor.shutdown();//等待已经提交的的任务执行完毕，关闭线程池
    }

    static class MyThread implements Runnable
    {
        @Override
        public void run()
        {
            for (int i = 0; i < 5; i++)
            {
                System.out.println(Thread.currentThread().getName() + "运行-" + i);
                try {Thread.sleep(Integer.MAX_VALUE);} catch (InterruptedException e) {e.printStackTrace();}
            }
        }
    }

}
