package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.User;
import remote.IWatchService;
import javax.swing.*;
import java.awt.*;
import java.rmi.Naming;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private IWatchService watchService;

    // --- CONSTRUCTOR 1: Dùng khi bắt đầu chạy ứng dụng (hàm main gọi) ---
    public LoginForm() {
        try {
            // Kết nối tới Server RMI
            watchService = (IWatchService) Naming.lookup("rmi://localhost:1099/WatchService");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Không thể kết nối Server RMI: " + e.getMessage(), "Lỗi Kết Nối", JOptionPane.ERROR_MESSAGE);
        }
        setupFrame();
        initGUI();
    }

    // --- CONSTRUCTOR 2: Dùng khi từ MainForm nhấn "Đăng xuất" quay lại ---
    // Giúp tránh lỗi "Expected no arguments" và không cần kết nối lại RMI
    public LoginForm(IWatchService service) {
        this.watchService = service;
        setupFrame();
        initGUI();
    }

    private void setupFrame() {
        setTitle("HỆ THỐNG QUẢN LÝ CỬA HÀNG ĐỒNG HỒ - ĐĂNG NHẬP");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(450, 380);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void initGUI() {
        // Sử dụng GridBagLayout để căn giữa các thành phần cho đẹp
        JPanel rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBackground(Color.WHITE);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridx = 0;

        // Tiêu đề App
        JLabel lblTitle = new JLabel("QUẢN LÝ CỬA HÀNG", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(0, 102, 204));
        gbc.gridy = 0;
        rootPanel.add(lblTitle, gbc);

        JLabel lblSubTitle = new JLabel("Vui lòng đăng nhập để tiếp tục", SwingConstants.CENTER);
        lblSubTitle.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        gbc.gridy = 1;
        rootPanel.add(lblSubTitle, gbc);

        // Ô nhập Username
        txtUsername = new JTextField();
        txtUsername.setPreferredSize(new Dimension(0, 40));
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tên đăng nhập...");
        txtUsername.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        gbc.gridy = 2;
        gbc.insets = new Insets(20, 0, 5, 0);
        rootPanel.add(txtUsername, gbc);

        // Ô nhập Password
        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(0, 40));
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mật khẩu...");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true");
        gbc.gridy = 3;
        gbc.insets = new Insets(10, 0, 10, 0);
        rootPanel.add(txtPassword, gbc);

        // Nút Đăng nhập
        btnLogin = new JButton("ĐĂNG NHẬP HỆ THỐNG");
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setBackground(new Color(0, 102, 204));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(0, 45));
        gbc.gridy = 4;
        gbc.insets = new Insets(20, 0, 0, 0);
        rootPanel.add(btnLogin, gbc);

        add(rootPanel);

        // Phím Enter cũng sẽ kích hoạt nút Đăng nhập
        getRootPane().setDefaultButton(btnLogin);

        // Sự kiện nút bấm
        btnLogin.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng không để trống tài khoản hoặc mật khẩu!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Vô hiệu hóa nút để tránh bấm nhiều lần khi đang đợi Server
        btnLogin.setEnabled(false);
        btnLogin.setText("Đang xác thực...");

        // Dùng SwingWorker để giao diện không bị treo (Lag) khi gọi RMI qua mạng
        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                // Gọi hàm login từ Server
                return watchService.login(user, pass);
            }

            @Override
            protected void done() {
                try {
                    User authenticatedUser = get();
                    if (authenticatedUser != null) {
                        // Thành công: Mở MainForm và đóng màn hình Login
                        MainForm main = new MainForm(watchService, authenticatedUser);
                        main.setVisible(true);
                        dispose();
                    } else {
                        // Thất bại
                        JOptionPane.showMessageDialog(null, "Sai tài khoản hoặc mật khẩu!", "Lỗi Đăng Nhập", JOptionPane.ERROR_MESSAGE);
                        btnLogin.setEnabled(true);
                        btnLogin.setText("ĐĂNG NHẬP HỆ THỐNG");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Lỗi Server: " + ex.getMessage());
                    btnLogin.setEnabled(true);
                    btnLogin.setText("ĐĂNG NHẬP HỆ THỐNG");
                }
            }
        };
        worker.execute();
    }

    public static void main(String[] args) {
        // Thiết lập giao diện hiện đại FlatLaf
        com.formdev.flatlaf.FlatLightLaf.setup();

        // Bo góc cho các thành phần (nút, ô nhập)
        UIManager.put("Button.arc", 15);
        UIManager.put("Component.arc", 15);
        UIManager.put("TextComponent.arc", 15);

        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}

/*
package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.User;
import remote.IWatchService;
import javax.swing.*;
import java.awt.*;
import java.rmi.Naming;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private IWatchService watchService;

    public LoginForm() {
        // 1. Kết nối RMI Server
        try {
            watchService = (IWatchService) Naming.lookup("rmi://localhost:1099/WatchService");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Lỗi kết nối Server: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }

        // 2. Cấu hình JFrame
        setTitle("WATCH STORE LOG-IN");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(450, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        // 3. Khởi tạo Giao diện (initGUI)
        initGUI();
    }

    private void initGUI() {
        JPanel rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridx = 0;

        // Tiêu đề
        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        gbc.gridy = 0;
        rootPanel.add(lblTitle, gbc);

        // Username
        txtUsername = new JTextField();
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập tên đăng nhập...");
        txtUsername.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        gbc.gridy = 1;
        rootPanel.add(txtUsername, gbc);

        // Password
        txtPassword = new JPasswordField();
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập mật khẩu...");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true");
        gbc.gridy = 2;
        rootPanel.add(txtPassword, gbc);

        // Button Login
        btnLogin = new JButton("ĐĂNG NHẬP");
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setBackground(new Color(0, 122, 255));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        gbc.gridy = 3;
        gbc.insets = new Insets(20, 0, 0, 0);
        rootPanel.add(btnLogin, gbc);

        add(rootPanel);

        // Event: Enter để đăng nhập
        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        // Áp dụng Slide 01: Dùng SwingWorker để không làm treo giao diện khi gọi RMI
        btnLogin.setEnabled(false);
        btnLogin.setText("Đang xác thực...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return watchService.login(user, pass);
            }

            @Override
            protected void done() {
                try {
                    User authenticatedUser = get();
                    if (authenticatedUser != null) {
                        JOptionPane.showMessageDialog(null, "Chào mừng " + authenticatedUser.getFull_name());
                        MainForm main = new MainForm(watchService, authenticatedUser);
                        main.setVisible(true);

                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(null, "Sai tài khoản hoặc mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                        btnLogin.setEnabled(true);
                        btnLogin.setText("ĐĂNG NHẬP");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Lỗi Server: " + ex.getMessage());
                    btnLogin.setEnabled(true);
                    btnLogin.setText("ĐĂNG NHẬP");
                }
            }
        };
        worker.execute();
    }

    public static void main(String[] args) {
        com.formdev.flatlaf.FlatLightLaf.setup();

        // Cải tiến bo góc cho modern (tùy chọn)
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);

        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}*/
