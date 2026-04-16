package com.itheima.test.Test.File;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class IO_5_Order
{
    public static void main(String[] args)
    {
        OrderCopy("src\\com\\itheima\\test\\Test\\txt_1.txt", "src\\com\\itheima\\test\\Test\\txt_2.txt");
        OrderCopy2("src\\com\\itheima\\test\\Test\\txt_1.txt", "src\\com\\itheima\\test\\Test\\txt_3.txt");

    }

    public static void OrderCopy(String src, String dest)
    {
        try (BufferedReader br = new BufferedReader(new FileReader(src));
             BufferedWriter bw = new BufferedWriter(new FileWriter(dest)))
        {
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null)
            {
                lines.add(line);
            }
            //把lines按照第一个数字大小升序排序
            lines.sort((line1, line2) -> {
                int num1 = Integer.parseInt(line1.split("\\.")[0]);
                int num2 = Integer.parseInt(line2.split("\\.")[0]);
                return num1 - num2;
            });
            //排序后写入缓存
            for (String line2 : lines)
            {
                bw.write(line2);
                bw.newLine();
            }
            //写入文件
            bw.flush();
            System.out.println("复制完成");
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    //再把这个改进一下，再读取放入容器前检查开头数字大小，然后放入容器对应数字位置
    public static void OrderCopy2(String src, String dest)
    {
        try (BufferedReader br = new BufferedReader(new FileReader(src));
             BufferedWriter bw = new BufferedWriter(new FileWriter(dest)))
        {
            TreeSet<String> set = new TreeSet<>((line1, line2) -> {
                int num1 = Integer.parseInt(line1.split("\\.")[0]);
                int num2 = Integer.parseInt(line2.split("\\.")[0]);
                return num1 - num2;
            });
            String line;
            while ((line = br.readLine()) != null)
            {
                set.add(line);
            }
            for (String line2 : set)
            {
                bw.write(line2);
                bw.newLine();
            }
            bw.flush();
            System.out.println("复制完成");
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }
}
