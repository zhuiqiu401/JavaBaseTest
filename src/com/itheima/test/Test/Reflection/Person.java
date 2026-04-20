package com.itheima.test.Test.Reflection;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
class Person
{
    private String name;
    private int age;
    private String sex;
    private String hobby;
    private int salary;

    public Person(String name, int age)
    {
        this.name = name;
        this.age = age;
    }

    //打印信息
    public void printInfo()
    {
        System.out.println("name: " + name + ", age: " + age + ", sex: " + sex + ", hobby: " + hobby + ", salary: " + salary);
    }
}
