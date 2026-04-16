package com.itheima.test.Test.File;

import java.io.FileInputStream;
import java.io.InputStreamReader;

public class IO_6_InputStreamReader
{
    //把读取的文件以指定格式转换为字符输入流
    public static void main(String[] args)
    {
        //创建一个字节输入流对象
        try
        {//先创建低级输入流
            FileInputStream fis = new FileInputStream("src/com/itheima/test/Test/txt_4.txt");
            //创建一个字符输入流对象，指定格式读取
            InputStreamReader isr = new InputStreamReader(fis, "gbk");
            //读取文件
            int len = 0;
            while ((len = isr.read()) != -1)
            {
                System.out.print((char) len);
            }
            //关闭资源
            isr.close();
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }
}
