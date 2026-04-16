package com.itheima.test.Test.File;

import lombok.SneakyThrows;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class IO_1_Unicode
{
    @SneakyThrows
    public static void main(String[] args)
    {
        String a = "黄振震是猪八戒";
        byte[] b = a.getBytes(StandardCharsets.UTF_8);
        System.out.println(b.length);// 输出：21 （7个汉字 × UTF-8每个中文占3字节 = 21）
        System.out.println(Arrays.toString(b));//输出：一串数字（就是那21个字节的数值）

        String c = new String(b, StandardCharsets.UTF_8);
        System.out.println(c);//输出：黄振振是猪八戒
    }
}
