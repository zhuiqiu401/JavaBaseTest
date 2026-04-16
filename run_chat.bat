@echo off
chcp 65001 > nul
cd /d C:\resource\IDEA\java\Project\project_1

echo 正在编译...
"C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot\bin\javac.exe" -encoding UTF-8 -d out src\com\itheima\chat\model\Contact.java src\com\itheima\chat\model\Message.java src\com\itheima\chat\ChatApp.java src\com\itheima\chat\ContactListPanel.java src\com\itheima\chat\ChatPanel.java

if %errorlevel% neq 0 (
    echo 编译失败！
    pause
    exit /b %errorlevel%
)

echo 编译成功！正在运行...
"C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot\bin\java.exe" -cp out com.itheima.chat.ChatApp

pause
