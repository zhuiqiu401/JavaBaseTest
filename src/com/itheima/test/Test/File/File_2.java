package com.itheima.test.Test.File;

import java.io.File;
import java.io.IOException;
import java.util.LinkedList;
import java.util.Queue;

public class File_2
{
    public static void main(String[] args)
    {
        String fileName = "GameViewer.exe";
        File path = new File("C:\\");

        try
        {
            File file = ResearchFile_BFS(path, fileName);
            System.out.println(fileName + "打开成功！");
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    static File ResearchFile(File path, String fileName) throws IOException
    {
        if (path.isFile() || !path.exists())
        {
            return null;
        }
        File[] files = path.listFiles();
        if (files != null)
        {
            for (File file : files)
            {
                if (file.isFile())
                {
                    if (file.getName().equals(fileName))
                    {
                        System.out.println(fileName + " 文件路径：" + file.getAbsolutePath());
                        ProcessBuilder processBuilder = new ProcessBuilder(file.getAbsolutePath());
                        processBuilder.start();
                        return file;
                    }
                } else ResearchFile(file, fileName);
            }
        }
        return null;
    }

    /*
    广度优先寻找文件：
    使用队列实现，先将根目录加入队列，然后循环遍历队列，出队并判断是否是文件->如果是文件则判断文件名是否匹配，
    匹配则返回文件，否则继续遍历下一个元素；
    如果队列中的元素是文件夹->遍历这个文件夹，循环遍历队列，出队并判断是否是文件，如果是文件则判断文件名是否匹配，
    匹配则返回文件,文件夹则入队：最后循环执行整个过程，直到找到匹配的文件或队列为空
     */
    static File ResearchFile_BFS(File path, String fileName) throws IOException
    {
        if (path.isFile() || !path.exists())
        {
            return null;
        }
        //定义一个队列用于存储遍历对象
        Queue<File> queue = new LinkedList<File>();
        queue.add(path);
        do
        {
            File file = queue.poll();
            if (file != null)
            {
                if (file.isFile())
                {
                    if (file.getName().equals(fileName))
                    {
                        System.out.println(fileName + " 文件路径：" + file.getAbsolutePath());
                        ProcessBuilder processBuilder = new ProcessBuilder(file.getAbsolutePath());
                        processBuilder.start();
                        System.out.println("正在尝试打开" + fileName);
                        return file;
                    }
                } else
                {
                    File Target = ResearchDirectory(file.listFiles(), fileName, queue);
                    if (Target != null && Target.getName().equals(fileName)) return Target;
                }

            }
        } while (!queue.isEmpty());
        return null;
    }

    static File ResearchDirectory(File[] files, String fileName, Queue<File> queue) throws IOException
    {
        if (files != null)
        {
            for (File file : files)
            {
                if (file.isFile())
                {
                    if (file.getName().equals(fileName))
                    {
                        System.out.println(fileName + " 文件路径：" + file.getAbsolutePath());
                        ProcessBuilder processBuilder = new ProcessBuilder(file.getAbsolutePath());
                        processBuilder.start();
                        System.out.println("正在尝试打开" + fileName);
                        return file;
                    }
                } else queue.add(file);
            }
        }
        return null;
    }
}
