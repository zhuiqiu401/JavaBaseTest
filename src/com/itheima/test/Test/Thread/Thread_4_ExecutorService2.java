package com.itheima.test.Test.Thread;

import java.util.concurrent.*;

public class Thread_4_ExecutorService2
{//Callable包含返回值类型的线程池调用方法

    public static void main(String[] args)
    {
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(3, 5, 10,
                TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(3), new ThreadPoolExecutor.AbortPolicy());

        //ThreadPoolExecutor threadPoolExecutor = (ThreadPoolExecutor) Executors.newFixedThreadPool(5);
        //被包装好的线程池
        Future<String> futureTask1 = threadPoolExecutor.submit(new MyCallable(100));
        Future<String> futureTask2 = threadPoolExecutor.submit(new MyCallable(200));
        Future<String> futureTask3 = threadPoolExecutor.submit(new MyCallable(300));
        Future<String> futureTask4 = threadPoolExecutor.submit(new MyCallable(400));
        Future<String> futureTask5 = threadPoolExecutor.submit(new MyCallable(500));
        try
        {
            System.out.println(futureTask1.get());
            System.out.println(futureTask2.get());
            System.out.println(futureTask3.get());
            System.out.println(futureTask4.get());
            System.out.println(futureTask5.get());
        } catch (InterruptedException | ExecutionException e)
        {
            e.printStackTrace();
        }
        threadPoolExecutor.shutdown();//等待已经提交的的任务执行完毕，关闭线程池
    }

    static class MyCallable implements Callable<String>
    {
        private int n = 0;
        private int sum = 0;

        public MyCallable(int n)
        {
            this.n = n;
        }

        @Override
        public String call()
        {
            for (int i = 1; i <= n; i++)
            {
                sum += i;
            }
            return "子线程1-" + n + "和为" + sum;
        }
    }

}
