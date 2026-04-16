package com.itheima.test.Test.project.ChatSystem2.Tool;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class ColorPrint {
    // ANSI 颜色常量
    public static final String RESET = "\u001B[0m";   // 重置颜色
    /**
     * 彩色输出消息
     * @param color 颜色
     * @param user 用户名
     * @param msg 消息内容
     */
    public static String printMsg(ColorPrintType color, String user, String msg) {
        String time = GetCurrentTime();
        String formatMsg = String.format("[%s %s] %s", time, user, msg);
        System.out.println(color.getColor() + formatMsg + RESET);
        return formatMsg;
    }

    public static void main(String[] args) {
        printMsg(ColorPrintType.GREEN, "张三", "大家好！");
        printMsg(ColorPrintType.RED, "系统", "欢迎进入聊天室");
        printMsg(ColorPrintType.BLUE, "李四", "收到消息");
    }
    //获得当前时间
    public static String GetCurrentTime()
    {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return now.format(formatter);
    }
    //定义颜色枚举对应颜色
    public enum ColorPrintType {
        // 红色
        RED("\u001B[31m"),
        // 绿色
        GREEN("\u001B[32m"),
        // 蓝色
        BLUE("\u001B[34m"),
        // 黄色
        YELLOW("\u001B[33m"),
        // 白色
        WHITE("\u001B[37m");
        private final String color;

        ColorPrintType(String color) {
            this.color = color;
        }
        public String getColor() {
            return color;
        }
    }
}