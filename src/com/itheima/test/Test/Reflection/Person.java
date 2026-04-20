package com.itheima.test.Test.Reflection;

import lombok.Data;

@Data
class Person
{
    public String name;
    private int age;

    public Person()
    {
    }

    public Person(String name, int age)
    {
        this.name = name;
        this.age = age;
    }

    public void show()
    {
        System.out.println("show");
    }

    private void method()
    {
        System.out.println("method");
    }

    //打印信息
    public void printInfo()
    {
        System.out.println("name: " + name + ", age: " + age);
    }
}
