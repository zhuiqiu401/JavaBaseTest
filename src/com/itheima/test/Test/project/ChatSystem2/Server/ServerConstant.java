package com.itheima.test.Test.project.ChatSystem2.Server;

import com.itheima.test.Test.project.ChatSystem2.Tool.ColorPrint;
import com.itheima.test.Test.project.ChatSystem2.UI.ServerCommandFrame;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 服务器常量类 - 统一管理服务器相关的常量、线程池、Socket等资源
 */
public class ServerConstant {
    // ==================== 网络配置 ====================
    public static final String HOST = "127.0.0.1";
    public static final int PORT = 8080;

    // ==================== 线程池配置 ====================
    public static final int CORE_POOL_SIZE = 10;
    public static final int MAX_POOL_SIZE = 100;
    public static final long KEEP_ALIVE_TIME = 1000;
    public static final int BLOCKING_QUEUE_CAPACITY = 1000;

    // ==================== 服务器线程池 ====================
    public static final ThreadPoolExecutor THREAD_POOL = new ThreadPoolExecutor(
            CORE_POOL_SIZE,
            MAX_POOL_SIZE,
            KEEP_ALIVE_TIME,
            TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<Runnable>(BLOCKING_QUEUE_CAPACITY),
            new ThreadPoolExecutor.AbortPolicy()
    );

    // ==================== 在线用户管理 ====================
    public static final Map<Socket, String> ONLINE_USER_MAP = new ConcurrentHashMap<>();

    // ==================== 服务器实例变量 ====================
    public static ServerSocket serverSocket = null;
    public static ServerCommandFrame serverCommandFrame = null;
    public static volatile boolean isRunning = true;
    public static ServerCommandThread serverCommandThread = null;

    public static Socket findSocketByRemoteAddress(String targetAddress) {
        // 遍历 Map 中的所有 Socket 键，匹配远程地址
        for (Socket socket : ONLINE_USER_MAP.keySet()) {
            // 严格匹配：getRemoteSocketAddress().toString()
            if (socket.getRemoteSocketAddress().toString().equals(targetAddress)) {
                return socket; // 找到直接返回
            }
        }
        ColorPrint.printMsg(ColorPrint.ColorPrintType.RED, "Server", "Target address not found: " + targetAddress);
        return null; // 未找到返回 null
    }
}
