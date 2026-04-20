package com.itheima.test.Test.Annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)//指定注解的保留策略为运行时
@Target(ElementType.METHOD)//指定注解使用范围为方法
public @interface Annotation_1
{//注解本质是一个接口，其body中的元素是抽象方法

    String value();//在只有一个且名字为value时，可以不写元素名（其他字段有默认值时，也可以不写元素名）

    int age() default 18;
}
