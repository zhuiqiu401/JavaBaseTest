package com.itheima.test.Test.project.ChatSystem2.Server;

import com.itheima.test.Test.project.ChatSystem2.UI.ChatEntryFrame;
import com.itheima.test.Test.project.ChatSystem2.UI.ClientChatFrame;

import java.net.Socket;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 客户端常量类 - 统一管理客户端相关的常量、线程池、Socket等资源
 */
public class ClientConstant {
    // ==================== 网络配置 ====================
    public static final String HOST = "127.0.0.1";
    public static final int PORT = 8080;

    // ==================== 线程池配置 ====================
    public static final int CORE_POOL_SIZE = 10;
    public static final int MAX_POOL_SIZE = 100;
    public static final long KEEP_ALIVE_TIME = 1000;
    public static final int BLOCKING_QUEUE_CAPACITY = 1000;

    // ==================== 客户端线程池 ====================
    public static final ThreadPoolExecutor THREAD_POOL = new ThreadPoolExecutor(
            CORE_POOL_SIZE,
            MAX_POOL_SIZE,
            KEEP_ALIVE_TIME,
            TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<Runnable>(BLOCKING_QUEUE_CAPACITY),
            new ThreadPoolExecutor.AbortPolicy()
    );

    // ==================== 客户端实例变量 ====================
    public static Socket socket = null;
    public static ChatEntryFrame chatEntryFrame = null;
    public static ClientChatFrame clientChatFrame = null;
    public static volatile boolean isRunning = true;
    public static ClientWriter clientWriter = null;
    public static String nickname = null;
}
