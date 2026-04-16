package com.itheima.test.Test.File;

import lombok.SneakyThrows;

import java.io.*;

public class IO_3_FileStream
{
    @SneakyThrows
    public static void main(String[] args)
    {
        File file = new File("C:\\Users\\追求\\Pictures\\Screenshots");
        CopyFile(file.getPath() + "\\屏幕截图(23).png", file.getPath() + "\\1.png");
        File file1 = new File(file.getPath() + "\\1.png");
        file1.deleteOnExit();//退出时删除
    }

    public static void CopyFile(String src, String dest) throws IOException
    {
        try (//这里只能写资源对象，用完会调用close自动关闭，不需要finally：资源对象指的是继承了AutoCloseable接口的对象
             FileInputStream fis = new FileInputStream(src);
             FileOutputStream fos = new FileOutputStream(dest);
             MyConn myConn = new MyConn();)
        {
            int len;
            byte[] b = new byte[1024];
            while ((len = fis.read(b)) != -1)
            {
                fos.write(b, 0, len);
            }
            System.out.println("复制完成");
        } catch (IOException e)
        {
            e.printStackTrace();
        }
    }//静态内部类，没有inner不能对外访问；

    static class MyConn implements Closeable
    {
        @Override
        public void close() throws IOException
        {
            System.out.println("MyConn关闭了");
        }
    }
}

