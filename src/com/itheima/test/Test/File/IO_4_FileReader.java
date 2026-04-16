package com.itheima.test.Test.File;

import java.io.*;

//做文件复制用字节流（因为文件底层都是字节）：FileInputStream，FileOutputStream,BufferedInputStream，BufferedOutputStream
// 读文本文档用字符流（字符流读取完整）FileReader，FileWriter，BufferedReader，BufferedWriter
public class IO_4_FileReader
{
    public static void main(String[] args)
    {
        copyFile("src/com/itheima/test/Test/txt_1.txt", "src/com/itheima/test/Test/txt_2.txt");
    }

    public static void copyFile(String srcPath, String destPath)
    {
        try (//Buffered表示缓冲类型，8kb默认，效率更高
             //把低级字符流转换为高级字符流，缓冲区大小默认8kb，新功能readLine，newLine
             Reader reader = new BufferedReader(new FileReader(srcPath));
             Writer writer = new BufferedWriter(new FileWriter(destPath, true))
        )
        {
            char[] chars = new char[1024];
            int len;
            while ((len = reader.read(chars)) != -1)
            {
                writer.write(chars, 0, len);
            }
            writer.write(("\nadfghb\n"));
            writer.write("hello world\r\naa");
            //将缓冲区中的数据刷新到文件中，数据是先写入到内存缓存区，然后flush才能写入到文件中，文件close会自动刷新
            writer.flush();
            System.out.println("复制完成");
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }
}
