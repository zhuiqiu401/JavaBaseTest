package com.itheima.test.Test.Thread;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

public class Thread_1_Callable
{
    //Callable的常见的多线程能提供返回值，解决前两种创建方式的局限性
    public static void main(String[] args)
    {
        Callable<String> callable1 = new MyCallable(100);
        Callable<String> callable2 = new MyCallable(50);
        //创建FutureTask线程对象接收,不加<>虽然不会报错，但是返回的是Object类型，加了<>指定返回类型
        //FutureTask实际是实现了Runnable接口的任务对象，所以可以交给Thread对象（参数是Runnable接口）来启动
        FutureTask<String> futureTask1 = new FutureTask<>(callable1);
        FutureTask<String> futureTask2 = new FutureTask<>(callable2);
        Thread thread1 = new Thread(futureTask1);
        Thread thread2 = new Thread(futureTask2);
        thread1.start();
        thread2.start();
        try
        {//如果到这里线程没执行完就会先释放CPU资源，等待线程执行完毕获取结果
            System.out.println(futureTask1.get());
        } catch (InterruptedException | ExecutionException e)
        {
            throw new RuntimeException(e);
        }//分开try catch，防止相互影响
        try
        {
            System.out.println(futureTask2.get());
        } catch (InterruptedException | ExecutionException e)
        {
            throw new RuntimeException(e);
        }
    }
}

class MyCallable implements Callable<String>
{
    private final int i;

    public MyCallable(int i)
    {
        this.i = i;
    }

    @Override
    public String call() throws Exception
    {
        //对于i进行1-i的累加
        int sum = 0;
        for (int j = 1; j <= i; j++)
        {
            sum += j;
        }
        return "子线程计算出的结果是：" + sum;
    }


}
