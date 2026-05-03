package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.User;
import remote.IWatchService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserPanel extends JPanel {
    private IWatchService watchService;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtUsername, txtFullName;
    private JPasswordField txtPassword;
    private JComboBox<String> cbRole;
    private JButton btnAdd, btnUpdate, btnToggleStatus; // Đổi tên btnClear thành btnToggleStatus

    public UserPanel(IWatchService service) {
        this.watchService = service;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);
        initGUI();
        loadUserData();
    }

    private void initGUI() {
        // --- Bảng danh sách User (Thêm cột ID và Trạng thái) ---
        String[] cols = {"ID", "Tên đăng nhập", "Họ tên", "Vai trò", "Trạng thái"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(35);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Form nhập liệu (Bên phải) ---
        JPanel pnlRight = new JPanel(new GridLayout(12, 1, 5, 5));
        pnlRight.setPreferredSize(new Dimension(300, 0));
        pnlRight.setOpaque(false);

        txtUsername = new JTextField();
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Username");

        txtFullName = new JTextField();
        txtFullName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Họ tên nhân viên");

        txtPassword = new JPasswordField();
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Để trống nếu giữ mật khẩu cũ");

        cbRole = new JComboBox<>(new String[]{"STAFF", "MANAGER"});

        btnAdd = new JButton("THÊM NHÂN VIÊN");
        btnAdd.setBackground(new Color(40, 167, 69));
        btnAdd.setForeground(Color.WHITE);

        btnUpdate = new JButton("CẬP NHẬT THÔNG TIN");
        btnUpdate.setBackground(new Color(0, 102, 204));
        btnUpdate.setForeground(Color.WHITE);

        btnToggleStatus = new JButton("KHÓA / MỞ KHÓA TÀI KHOẢN");
        btnToggleStatus.setBackground(new Color(220, 53, 69));
        btnToggleStatus.setForeground(Color.WHITE);

        pnlRight.add(new JLabel("Tên đăng nhập:")); pnlRight.add(txtUsername);
        pnlRight.add(new JLabel("Họ tên:")); pnlRight.add(txtFullName);
        pnlRight.add(new JLabel("Mật khẩu:")); pnlRight.add(txtPassword);
        pnlRight.add(new JLabel("Vai trò:")); pnlRight.add(cbRole);
        pnlRight.add(Box.createVerticalStrut(10));
        pnlRight.add(btnAdd);
        pnlRight.add(btnUpdate);
        pnlRight.add(btnToggleStatus);

        add(pnlRight, BorderLayout.EAST);


        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnToggleStatus.addActionListener(e -> handleToggleStatus());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });
    }

    private void loadUserData() {
        try {
            model.setRowCount(0);
            List<User> list = watchService.findAllUsers();
            for (User u : list) {
                String trangThai = "ACTIVE".equals(u.getStatus()) ? "Đang làm việc" : "Đã nghỉ/Khóa";
                model.addRow(new Object[]{ u.getId(), u.getUsername(), u.getFull_name(), u.getRole(), trangThai });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row != -1) {
            txtUsername.setText(model.getValueAt(row, 1).toString());
            txtUsername.setEditable(false);
            txtFullName.setText(model.getValueAt(row, 2).toString());
            txtPassword.setText("");
            cbRole.setSelectedItem(model.getValueAt(row, 3).toString());
        }
    }

    private void handleAdd() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if(user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username và Password không được để trống khi thêm mới!");
            return;
        }
        try {
            User u = User.builder().username(user).password(pass)
                    .full_name(txtFullName.getText().trim())
                    .role(cbRole.getSelectedItem().toString())
                    .status("ACTIVE").build();
            if (watchService.addUser(u)) {
                loadUserData();
                clearForm();
                JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleUpdate() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần cập nhật!");
            return;
        }
        try {
            User u = new User();
            u.setId((int) model.getValueAt(row, 0));
            u.setUsername(txtUsername.getText().trim());
            u.setFull_name(txtFullName.getText().trim());
            u.setRole(cbRole.getSelectedItem().toString());
            u.setPassword(new String(txtPassword.getPassword())); // Có thể trống để giữ pass cũ
            u.setStatus("ACTIVE");

            if (watchService.updateUser(u)) {
                loadUserData();
                JOptionPane.showMessageDialog(this, "Cập nhật thông tin thành công!");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleToggleStatus() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) model.getValueAt(row, 0);
        String currentStatusText = model.getValueAt(row, 4).toString();

        String msg = currentStatusText.equals("Đang làm việc") ? "Khóa tài khoản này?" : "Mở khóa tài khoản này?";
        int conf = JOptionPane.showConfirmDialog(this, msg, "Xác nhận", JOptionPane.YES_NO_OPTION);

        if (conf == JOptionPane.YES_OPTION) {
            try {
                User u = watchService.findUserById(id);
                u.setStatus(u.getStatus().equals("ACTIVE") ? "INACTIVE" : "ACTIVE");
                u.setPassword(""); // Không đổi pass
                if (watchService.updateUser(u)) {
                    loadUserData();
                    JOptionPane.showMessageDialog(this, "Đã thay đổi trạng thái nhân viên!");
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private void clearForm() {
        txtUsername.setText("");
        txtUsername.setEditable(true);
        txtFullName.setText("");
        txtPassword.setText("");
        cbRole.setSelectedIndex(0);
        table.clearSelection();
    }
}