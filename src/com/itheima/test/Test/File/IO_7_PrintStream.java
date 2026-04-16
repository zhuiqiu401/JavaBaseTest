package com.itheima.test.Test.File;

import java.io.FileOutputStream;
import java.io.PrintStream;

public class IO_7_PrintStream
{
    //printStream字节流，PrintWriter字符流，用了缓存包装
    public static void main(String[] args)
    {
        PrintStream("src/com/itheima/test/Test/txt_4.txt");
    }

    //创建字节流方法,用InputStreamReader读取
    static void PrintStream(String dest)
    {
        try (//用PrintWriter也是一样没区别，唯一区别就是按照字符或者字节
             PrintStream ps = new PrintStream(new FileOutputStream(dest, true));)
        {
            ps.write((1 + "\n").getBytes());
            ps.println(1);
            ps.println("abc");
            ps.print(true);
            ps.printf("abc %d %s", 1, "abc");
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }
}

