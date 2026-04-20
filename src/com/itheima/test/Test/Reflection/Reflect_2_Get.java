package com.itheima.test.Test.Reflection;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class Reflect_2_Get
{
    static void main() throws ClassNotFoundException, NoSuchMethodException, InstantiationException, IllegalAccessException, InvocationTargetException, NoSuchFieldException
    {
        Class<?> clazz = Class.forName("com.itheima.test.Test.Reflection.Person");
        System.out.println(clazz.getSimpleName());
        Field[] fields = clazz.getDeclaredFields();
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();

        //获取指定方法
        Method method = clazz.getDeclaredMethod("printInfo");
        Object person = clazz.getDeclaredConstructor().newInstance();
        method.invoke(person);

        Field fieldName = clazz.getDeclaredField("name");
        Field fieldAge = clazz.getDeclaredField("age");
        //设置可访问再赋值
        fieldName.setAccessible(true);
        fieldAge.setAccessible(true);
        fieldName.set(person, "张三");
        fieldAge.set(person, 18);
        method.invoke(person);
    }
}
