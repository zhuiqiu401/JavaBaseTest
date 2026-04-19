package com.itheima.test.Test.Reflection;

public class Reflect_2_Get
{
    static void main() throws ClassNotFoundException
    {
        Class<?> clazz = Class.forName("com.itheima.test.Test.Reflection.Person");
        System.out.println(clazz);
    }
}
