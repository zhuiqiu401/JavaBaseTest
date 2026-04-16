package com.itheima.test.Test.Stream;

import java.util.*;
import java.util.stream.Stream;

public class Test_6
{
    public static void main(String[] args)
    {
        //定义一个小数集合，一个字符串集合，导入对应包头
        ArrayList<Float> floatList = new ArrayList<Float>();
        ArrayList<String> stringList = new ArrayList<String>();

        //各添加五个元素
        floatList.add(1.1f);
        floatList.add(2.2f);
        floatList.add(3.3f);
        floatList.add(4.4f);
        floatList.add(5.5f);

        stringList.add("张无忌");
        stringList.add("张无忌");
        stringList.add("周芷若");
        stringList.add("赵敏");
        stringList.add("张三丰");
        stringList.add("张翠山");

        //分别调用流方法
        //排序
        floatList.stream().sorted((f1, f2) -> Float.compare(f2, f1)).forEach(f -> System.out.print(f + " "));
        System.out.println(" ");
        //跳过前两名
        floatList.stream().skip(2).forEach(f -> System.out.print(f + " "));
        System.out.println(" ");
        //限制输出前两名
        floatList.stream().limit(2).forEach(f -> System.out.print(f + " "));
        System.out.println(" ");
        //过滤出以"张"开头的元素
        stringList.stream().filter(name -> name.startsWith("张")).forEach(name -> System.out.print(name + " "));
        System.out.println(" ");
        //map加工floatList分数加10
        floatList.stream().map(f -> f + 10).forEach(f -> System.out.print(f + " "));
        System.out.println(" ");
        //去重，姓张且长度为三的stringList(重写Hashcode和Equals方法实现)
        stringList.stream().distinct().filter(name -> name.startsWith("张") && name.length() == 3).forEach(name -> System.out.print(name + " "));
        System.out.println(" ");

        //实例化两个流，一个字符串，一个小数，接收上面的两个集合的流，然后用object接收
        Stream<String> stringStream = stringList.stream();
        Stream<Float> floatStream = floatList.stream();
        Stream<Object> objectStream = Stream.concat(stringStream, floatStream);
        objectStream.forEach(obj -> System.out.print(obj + " "));
        System.out.println(" ");

        //定义一个map
        Map<String, Float> map = new HashMap<String, Float>();
        map.put("张无忌", 99.5f);
        map.put("张三丰", 98.0f);
        map.put("周芷若", 92.5f);
        map.put("赵敏", 95.0f);
        map.put("张翠山", 91.0f);
        //求出最大值，最小值，平均值
        Optional<Float> max = map.values().stream().max(Float::compare);
        Optional<Float> min = map.values().stream().min(Float::compare);
        System.out.println("最大值：" + max.get());
        System.out.println("最小值：" + min.get());
        System.out.println(" ");
        //打印分隔符
        System.out.println("-------------------------------------");
        //collections批量添加名字到stringList
        Collections.addAll(stringList, "张无忌", "张三丰", "周芷若", "赵敏", "张翠山");
        System.out.println(stringList);
        //打乱顺序
        Collections.shuffle(stringList);
        System.out.println(stringList);
        //按照姓名首字母排序
        Collections.sort(stringList);
        System.out.println(stringList);
        //字符串集合接收去重结果打印
        Set<String> stringSet = new HashSet<String>(stringList);
        stringSet.stream().sorted().forEach(name -> System.out.print(name + " "));
    }
}
