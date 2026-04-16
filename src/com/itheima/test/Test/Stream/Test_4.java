package com.itheima.test.Test.Stream;

import java.util.ArrayList;
import java.util.List;

public class Test_4
{
    public static void main(String[] args)
    {
        List<String> list = new ArrayList<>();
        list.add("张无忌");
        list.add("周芷若");
        list.add("赵敏");
        list.add("张三丰");
        list.add("张翠山");

        //先用传统方法，新建一个list存储姓张并且长度为三的人姓名
        List<String> listZhang = new ArrayList<>();
//        for (String name : list) {
//            if (name.startsWith("张") && name.length() == 3) {
//                listZhang.add(name);
//            }
//        }

        //再用stream流解决,用空格代替换行输出，再用list接收
        listZhang = list.stream()//lambda左侧参数，右边代码块，单行return a+b，可直接写为(a,b)->a+b
                .filter(name -> name.startsWith("张") && name.length() == 3)
                .toList();
        System.out.println(listZhang);
    }
}
