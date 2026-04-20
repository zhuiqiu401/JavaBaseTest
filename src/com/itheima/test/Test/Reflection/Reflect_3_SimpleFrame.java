package com.itheima.test.Test.Reflection;

import com.itheima.test.Test.Annotation.Annotation_1;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

public class Reflect_3_SimpleFrame
{
    public static void main(String[] args)
    {
        Person person = new Person("小明", 18, "男", "吃屎", 250);
        try
        {
            Reflect_3_SimpleFrame reflect_3_simpleFrame = new Reflect_3_SimpleFrame();
            reflect_3_simpleFrame.SaveClassData(person);
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    //保存对象数据到文件中
    @Annotation_1("保存对象数据到文件中")
    public void SaveClassData(Object obj) throws FileNotFoundException, IllegalAccessException
    {
        Class<?> clazz = obj.getClass();
        PrintStream ps = new PrintStream(new FileOutputStream("src/com/itheima/test/Test/Reflection/txt1.txt", true));
        //获取所有字段
        Field[] fields = clazz.getDeclaredFields();
        ps.println("-----" + clazz.getSimpleName() + "-----");
        for (Field field : fields)
        {
            field.setAccessible(true);//设置字段可访问
            ps.println(field.getName() + ":" + field.get(obj).toString());
        }
        ps.close();
        System.out.println(fields.length + "项数据已保存到文件");
    }
}
