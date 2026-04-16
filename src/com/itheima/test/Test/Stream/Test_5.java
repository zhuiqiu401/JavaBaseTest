package com.itheima.test.Test.Stream;

import java.util.*;
import java.util.stream.Stream;

public class Test_5
{
    public static void main(String[] args)
    {
        //List获取stream
        List<String> list = new ArrayList<>();
        list.add("张无忌");
        Stream<String> stream = list.stream();
        stream.forEach(System.out::println);

        //数组获取stream
        String[] array = {"张无忌"};
        Stream<String> stream2 = Stream.of(array);//这种方式可以直接写具体元素
        Stream<String> stream3 = Arrays.stream(array);
        stream2.forEach(System.out::println);
        stream3.forEach(System.out::println);

        //map获取stream
        // 获取键值对流
        Map<String, Integer> map = new HashMap<>();
        map.put("张无忌", 25);
        Stream<Map.Entry<String, Integer>> stream4 = map.entrySet().stream();
        stream4.forEach(System.out::println);
        // 获取键流
        Stream<String> stream5 = map.keySet().stream();
        stream5.forEach(System.out::println);
        // 获取值流
        Stream<Integer> stream6 = map.values().stream();
        stream6.forEach(System.out::println);

        //这样获取的流使用一次后会被回收，再次使用会报错
    }
}
