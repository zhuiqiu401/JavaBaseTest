package com.itheima.test.Test.Reflection;

import lombok.Data;

public class Reflect_1_GetClass
{
    public static void main(String[] args)
    {
        try
        {
            Class<Person> clazz1 = Person.class;
            Class<?> clazz2 = Class.forName("com.itheima.test.Test.Reflection.Person");
            Person person = new Person();
            Class<?> clazz3 = person.getClass();
            System.out.println(clazz2 == clazz1);
            System.out.println(clazz3 == clazz1);
        } catch (ClassNotFoundException e)
        {
            System.out.println("类未找到");
        }
    }

}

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
}
