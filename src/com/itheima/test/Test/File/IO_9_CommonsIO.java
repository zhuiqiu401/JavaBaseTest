package com.itheima.test.Test.File;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

public class IO_9_CommonsIO
{
    public static void main(String[] args)
    {
        try
        {
            File srcFile = new File("src/com/itheima/test/Test/txt_4.txt");
            File destFile = new File("src/com/itheima/test/Test/txt_5.txt");
            FileUtils.copyFile(srcFile, destFile);
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }//无条件删除文件
        FileUtils.deleteQuietly(new File("src/com/itheima/test/Test/txt_5.txt"));
        //java本身也有复制文件
        try
        {
            File srcFile = new File("src/com/itheima/test/Test/txt_4.txt");
            File destFile = new File("src/com/itheima/test/Test/txt_6.txt");
            if (!destFile.exists())
            {
                java.nio.file.Files.copy(srcFile.toPath(), destFile.toPath());
            }
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
        try
        {//Java原本的复制文件如果目标文件存则复制失败
            java.nio.file.Files.deleteIfExists(new File("src/com/itheima/test/Test/txt_6.txt").toPath());
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }
}
