package com.itheima.test.Test.project.ChatSystem.ui;

import com.itheima.test.Test.project.ChatSystem.ui.components.RoundPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;

/**
 * 用户登录对话框
 */
public class LoginDialog extends JDialog {

    private static final Color COLOR_PRIMARY = new Color(0x63, 0x66, 0xF1);
    private static final Font FONT_BOLD_16 = new Font("微软雅黑", Font.BOLD, 16);
    private static final Font FONT_PLAIN_14 = new Font("微软雅黑", Font.PLAIN, 14);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private Consumer<String> onLogin;

    public LoginDialog(JFrame parent, Consumer<String> onLogin) {
        super(parent, "用户登录", true);
        this.onLogin = onLogin;

        setSize(360, 280);
        setLocationRelativeTo(parent);
        setResizable(false);

        buildUI();
    }

    private void buildUI() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(24, 32, 24, 32));
        panel.setBackground(Color.WHITE);

        // 标题
        JLabel title = new JLabel("欢迎登录");
        title.setFont(FONT_BOLD_16);
        title.setForeground(new Color(0x11, 0x11, 0x11));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(24));

        // 用户名
        JLabel userLabel = new JLabel("用户名");
        userLabel.setFont(FONT_PLAIN_14);
        userLabel.setForeground(new Color(0x66, 0x66, 0x66));
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(userLabel);
        panel.add(Box.createVerticalStrut(8));

        usernameField = new JTextField(20);
        usernameField.setFont(FONT_PLAIN_14);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE0, 0xE0, 0xE0), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        panel.add(usernameField);
        panel.add(Box.createVerticalStrut(16));

        // 密码
        JLabel passLabel = new JLabel("密码");
        passLabel.setFont(FONT_PLAIN_14);
        passLabel.setForeground(new Color(0x66, 0x66, 0x66));
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(passLabel);
        panel.add(Box.createVerticalStrut(8));

        passwordField = new JPasswordField(20);
        passwordField.setFont(FONT_PLAIN_14);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE0, 0xE0, 0xE0), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(24));

        // 登录按钮
        JButton loginBtn = new JButton("登录") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? new Color(0x4F, 0x46, 0xE5)
                        : (getModel().isRollover() ? new Color(0x55, 0x58, 0xF5) : COLOR_PRIMARY));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        loginBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setPreferredSize(new Dimension(0, 44));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setBorderPainted(false);
        loginBtn.setContentAreaFilled(false);
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());
        panel.add(loginBtn);

        // 回车登录
        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> doLogin());

        add(panel);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入密码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 调用登录回调
        if (onLogin != null) {
            onLogin.accept(username);
        }

        dispose();
    }

    public static void show(JFrame parent, Consumer<String> onLogin) {
        LoginDialog dialog = new LoginDialog(parent, onLogin);
        dialog.setVisible(true);
    }
}
