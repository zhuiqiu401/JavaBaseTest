package com.itheima.test.Test.File;

import lombok.SneakyThrows;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public class File_1
{
    @SneakyThrows// 咳咳，异常处理
    public static void main(String[] args)
    {
        File file1 = new File("src\\com\\itheima\\test\\Test\\file.txt");
        System.out.println(file1.getName());

//        File file2=new File("src\\com\\itheima\\test\\Test\\file1.txt");
//        System.out.println(file2.exists());
//        System.out.println(file2.createNewFile());
//        System.out.println(file2.delete());//只能删除空文件，不进回收站
//
//        File pack1=new File("src\\com\\itheima\\test\\Test\\pack1\\pack2");
//        System.out.println(pack1.mkdirs()); // 创建多级目录
//        System.out.println(pack1.delete());
//        File pack2 = pack1.getParentFile(); // 获取父目录
//        System.out.println(pack2.delete()); // 删除父目录

        System.out.println("-------------");
        /*
        不包含文件夹
        包含隐藏文件
        当主调是文件/路径不存在/没有权限访问时返回null
        当主调是文件夹下面没有文件时返回空数组
         */
        //获取一级文件名字，
        File file3 = file1.getParentFile();
        List<String> list = Arrays.asList(file3.list());
        System.out.println(list);
        //获取一级文件对象
        List<File> listFile = Arrays.asList(file3.listFiles());
        System.out.println(listFile);
    }
}
