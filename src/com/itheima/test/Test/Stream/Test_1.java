package com.itheima.test.Test.Stream;

import java.util.Scanner;

public class Test_1
{
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);

        try
        {
            int info = scanner.nextInt();
            test(info);
        } catch (Exception e)
        {
            System.out.println(e.getMessage());
        }
    }

    public static void test(int age) throws Exception
    {
        if (age < 0)
        {
            throw new Exception("年龄不能为负数");
        }

        System.out.println(age);
    }
}
