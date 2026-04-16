package com.itheima.test.Test.File;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

public class IO_2_FileInputOutputStream
{
    // 文件输出输入相对于内存，输出即内存输出带硬盘，输入即硬盘输入到内存
    // 创建文件输出流对象，用于将数据写入文件
    FileOutputStream fos = new FileOutputStream("src/com/itheima/test/Test/txt_1.txt", true);
    // 创建文件输入流对象，用于从文件中读取数据
    FileInputStream fis = new FileInputStream("src/com/itheima/test/Test/txt_1.txt");

    public IO_2_FileInputOutputStream() throws FileNotFoundException {}

    public static void main(String[] args)
    {
        try
        {
            IO_2_FileInputOutputStream IO2 = new IO_2_FileInputOutputStream();
            IO2.method();
        } catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    public void method() throws IOException
    {
        fos.write("\n黄振震是猪八戒".getBytes());//write(char a)默认写一个字节，即中文有三个字节，只读第一个，会出现乱码，所以用getBytes()
        int len;
        byte[] b = new byte[1024];
        while ((len = fis.read(b)) != -1)
        {
            System.out.println(new String(b, 0, len));
        }
        fos.close();
    }
}
