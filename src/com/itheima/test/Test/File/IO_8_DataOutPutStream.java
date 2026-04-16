package com.itheima.test.Test.File;

import java.io.*;

public class IO_8_DataOutPutStream
{
    //带类型的写入数据--要按照写入顺序来读取，少读一个就会乱码
    public static void main(String[] args)
    {
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream("src/com/itheima/test/Test/txt_4.txt")))
        {
            dos.writeInt(1);
            dos.writeUTF("abc");
            dos.writeBoolean(true);
            dos.writeDouble(1.2);
            dos.flush();
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
        System.out.println("写入完成");
        //读取数据
        try (DataInputStream dis = new DataInputStream(new FileInputStream("src/com/itheima/test/Test/txt_4.txt")))
        {
            int i = dis.readInt();
            String s = dis.readUTF();
            boolean b = dis.readBoolean();
            double d = dis.readDouble();
            System.out.println(i + " " + s + " " + b + " " + d);
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }
}
