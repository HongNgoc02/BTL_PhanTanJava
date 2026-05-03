package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.Customer;
import remote.IWatchService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CustomerPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtName, txtPhone, txtAddress, txtSearch;
    private JLabel lblIdValue;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnHistory;

    private IWatchService watchService;

    // Màu sắc đồng bộ
    private final Color CLR_PRIMARY = new Color(0, 102, 204);
    private final Color CLR_SUCCESS = new Color(40, 167, 69);
    private final Color CLR_DANGER = new Color(220, 53, 69);
    private final Color CLR_HISTORY = new Color(102, 51, 153); // Màu tím cho lịch sử

    public CustomerPanel(IWatchService service) {
        this.watchService = service;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);
        putClientProperty(FlatClientProperties.STYLE, "arc:20");

        initGUI();
        loadData();
    }

    private void initGUI() {
        // --- 1. Thanh công cụ (North) ---
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setOpaque(false);

        JLabel lblTitle = new JLabel("QUẢN LÝ THÔNG TIN KHÁCH HÀNG");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(CLR_PRIMARY);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlSearch.setOpaque(false);

        txtSearch = new JTextField(15);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập SĐT tìm nhanh...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc:15");

        btnSearch = new JButton("TÌM");
        btnSearch.setBackground(CLR_PRIMARY);
        btnSearch.setForeground(Color.WHITE);

        JButton btnReset = new JButton("LÀM MỚI");

        pnlSearch.add(new JLabel("Tìm kiếm:"));
        pnlSearch.add(txtSearch);
        pnlSearch.add(btnSearch);
        pnlSearch.add(btnReset);

        pnlTop.add(lblTitle, BorderLayout.WEST);
        pnlTop.add(pnlSearch, BorderLayout.EAST);
        add(pnlTop, BorderLayout.NORTH);

        // --- 2. Bảng danh sách (Center) ---
        String[] cols = {"ID", "Họ Tên Khách Hàng", "Số Điện Thoại", "Địa Chỉ"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(240, 245, 250));

        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- 3. Form và Nút bấm (East) ---
        JPanel pnlRight = new JPanel();
        pnlRight.setLayout(new BoxLayout(pnlRight, BoxLayout.Y_AXIS));
        pnlRight.setPreferredSize(new Dimension(320, 0));
        pnlRight.setOpaque(false);
        pnlRight.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(0, 20, 0, 0)
        ));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);
        gbc.gridx = 0; gbc.gridy = 0;

        pnlForm.add(createFormLabel("Mã KH:"), gbc);
        gbc.gridx = 1;
        lblIdValue = new JLabel("Tự sinh");
        lblIdValue.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlForm.add(lblIdValue, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        pnlForm.add(createFormLabel("Họ tên khách hàng (*):"), gbc);
        gbc.gridy++;
        txtName = new JTextField();
        setupTextField(txtName, "Ví dụ: Nguyễn Văn A");
        pnlForm.add(txtName, gbc);

        gbc.gridy++;
        pnlForm.add(createFormLabel("Số điện thoại (*):"), gbc);
        gbc.gridy++;
        txtPhone = new JTextField();
        setupTextField(txtPhone, "Ví dụ: 0909123456");
        pnlForm.add(txtPhone, gbc);

        gbc.gridy++;
        pnlForm.add(createFormLabel("Địa chỉ:"), gbc);
        gbc.gridy++;
        txtAddress = new JTextField();
        setupTextField(txtAddress, "Số nhà, tên đường...");
        pnlForm.add(txtAddress, gbc);

        // NÂNG CẤP: Panel nút bấm (3 hàng x 2 cột)
        JPanel pnlButtons = new JPanel(new GridLayout(3, 2, 10, 10));
        pnlButtons.setOpaque(false);
        pnlButtons.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        btnAdd = createAdminBtn("THÊM MỚI", CLR_SUCCESS);
        btnUpdate = createAdminBtn("SỬA", CLR_PRIMARY);
        btnDelete = createAdminBtn("XÓA", CLR_DANGER);
        btnClear = createAdminBtn("XÓA TRẮNG", new Color(108, 117, 125));
        btnHistory = createAdminBtn("XEM LỊCH SỬ", CLR_HISTORY); // Nút mới

        pnlButtons.add(btnAdd); pnlButtons.add(btnUpdate);
        pnlButtons.add(btnDelete); pnlButtons.add(btnClear);
        pnlButtons.add(btnHistory);
        pnlButtons.add(new JLabel("")); // Ô trống cho đẹp layout

        pnlRight.add(pnlForm);
        pnlRight.add(Box.createVerticalGlue());
        pnlRight.add(pnlButtons);

        add(pnlRight, BorderLayout.EAST);

        // --- Gán sự kiện ---
        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> handleSearch());
        btnReset.addActionListener(e -> { txtSearch.setText(""); loadData(); });
        btnHistory.addActionListener(e -> handleViewHistory());

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { fillForm(); }
        });
    }

    // --- Helper Methods ---
    private JLabel createFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return lbl;
    }

    private void setupTextField(JTextField txt, String placeholder) {
        txt.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        txt.putClientProperty(FlatClientProperties.STYLE, "arc:10");
        txt.setPreferredSize(new Dimension(0, 35));
    }

    private JButton createAdminBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 40));
        return btn;
    }

    // --- Logic ---
    private void loadData() {
        try {
            List<Customer> list = watchService.findAllCustomers();
            updateTable(list);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void updateTable(List<Customer> list) {
        model.setRowCount(0);
        for (Customer c : list) {
            model.addRow(new Object[]{c.getId(), c.getFull_name(), c.getPhone(), c.getAddress()});
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row != -1) {
            lblIdValue.setText(model.getValueAt(row, 0).toString());
            txtName.setText(model.getValueAt(row, 1).toString());
            txtPhone.setText(model.getValueAt(row, 2).toString());
            txtAddress.setText(model.getValueAt(row, 3).toString());
            btnAdd.setEnabled(false);
        }
    }

    private void clearForm() {
        table.clearSelection();
        lblIdValue.setText("Tự sinh");
        txtName.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        txtName.requestFocus();
        btnAdd.setEnabled(true);
    }

    private boolean validateInput() {
        if (txtName.getText().trim().isEmpty() || txtPhone.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Tên và Số điện thoại!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void handleAdd() {
        if (!validateInput()) return;
        String phone = txtPhone.getText().trim();
        try {
            if (watchService.findCustomerByPhone(phone) != null) {
                JOptionPane.showMessageDialog(this, "Số điện thoại này đã tồn tại!");
                return;
            }
            Customer c = new Customer();
            c.setFull_name(txtName.getText().trim());
            c.setPhone(phone);
            c.setAddress(txtAddress.getText().trim());
            if (watchService.addCustomer(c)) {
                loadData(); clearForm();
                JOptionPane.showMessageDialog(this, "Thành công!");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleUpdate() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        if (!validateInput()) return;
        try {
            Customer c = new Customer();
            c.setId(Integer.parseInt(lblIdValue.getText()));
            c.setFull_name(txtName.getText().trim());
            c.setPhone(txtPhone.getText().trim());
            c.setAddress(txtAddress.getText().trim());
            if (watchService.updateCustomer(c)) {
                loadData();
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) model.getValueAt(row, 0);
        int conf = JOptionPane.showConfirmDialog(this, "Xác nhận xóa?", "Xóa", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                if (watchService.deleteCustomer(id)) {
                    loadData(); clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Không thể xóa khách hàng đã mua hàng!");
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private void handleSearch() {
        String phone = txtSearch.getText().trim();
        if (phone.isEmpty()) { loadData(); return; }
        try {
            Customer c = watchService.findCustomerByPhone(phone);
            if (c != null) updateTable(List.of(c));
            else { JOptionPane.showMessageDialog(this, "Không tìm thấy!"); model.setRowCount(0); }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleViewHistory() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng để xem lịch sử!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String name = model.getValueAt(row, 1).toString();

        // Gọi Dialog hiển thị lịch sử
        PurchaseHistoryDialog diag = new PurchaseHistoryDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                watchService, id, name
        );
        diag.setVisible(true);
    }
}