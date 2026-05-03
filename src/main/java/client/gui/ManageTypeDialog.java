package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.WatchType;
import remote.IWatchService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageTypeDialog extends JDialog {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtName;
    private IWatchService watchService;

    private final Color CLR_PRIMARY = new Color(0, 102, 204);
    private final Color CLR_DANGER = new Color(220, 53, 69);
    private final Color CLR_SUCCESS = new Color(40, 167, 69);

    public ManageTypeDialog(Frame parent, IWatchService service) {
        super(parent, "QUẢN LÝ LOẠI SẢN PHẨM", true);
        this.watchService = service;
        setSize(750, 500);
        setLocationRelativeTo(parent);
        initGUI();
        loadData();
    }

    private void initGUI() {
        setLayout(new BorderLayout(15, 15));
        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        root.setBackground(Color.WHITE);

        // --- Bảng danh sách ---
        model = new DefaultTableModel(new String[]{"Mã Loại", "Tên Loại Sản Phẩm"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(35);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) txtName.setText(model.getValueAt(row, 1).toString());
        });

        // --- Form nhập liệu bên phải ---
        JPanel pnlRight = new JPanel();
        pnlRight.setLayout(new BoxLayout(pnlRight, BoxLayout.Y_AXIS));
        pnlRight.setPreferredSize(new Dimension(280, 0));
        pnlRight.setOpaque(false);

        txtName = new JTextField();
        txtName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập tên loại...");
        txtName.setPreferredSize(new Dimension(0, 45));
        txtName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        // ĐỔI TÊN NÚT: CẬP NHẬT -> SỬA
        JButton btnAdd = createStyledBtn("THÊM MỚI", CLR_SUCCESS);
        JButton btnUpdate = createStyledBtn("SỬA", CLR_PRIMARY);
        JButton btnDelete = createStyledBtn("XÓA LOẠI", CLR_DANGER);

        pnlRight.add(new JLabel("Tên loại sản phẩm:"));
        pnlRight.add(Box.createVerticalStrut(10));
        pnlRight.add(txtName);
        pnlRight.add(Box.createVerticalStrut(25));
        pnlRight.add(btnAdd);
        pnlRight.add(Box.createVerticalStrut(10));
        pnlRight.add(btnUpdate);
        pnlRight.add(Box.createVerticalStrut(10));
        pnlRight.add(btnDelete);

        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(pnlRight, BorderLayout.EAST);
        add(root);

        btnAdd.addActionListener(e -> handleAction("ADD"));
        btnUpdate.addActionListener(e -> handleAction("UPDATE"));
        btnDelete.addActionListener(e -> handleAction("DELETE"));
    }

    private JButton createStyledBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadData() {
        try {
            List<WatchType> list = watchService.findAllWatchTypes();
            model.setRowCount(0);
            for (WatchType t : list) model.addRow(new Object[]{t.getId(), t.getTypeName()});
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleAction(String action) {
        try {
            String name = txtName.getText().trim();
            int row = table.getSelectedRow();
            boolean res = false;

            if (action.equals("ADD")) {
                if (name.isEmpty()) return;
                WatchType t = new WatchType(); t.setTypeName(name);
                res = watchService.addWatchType(t);
            } else if (action.equals("UPDATE") && row != -1) {
                if (name.isEmpty()) return;
                WatchType t = new WatchType();
                t.setId((int) model.getValueAt(row, 0)); t.setTypeName(name);
                res = watchService.updateWatchType(t);
            } else if (action.equals("DELETE") && row != -1) {
                int id = (int) model.getValueAt(row, 0);

                // SỬA LỖI: Chỉ hiện Yes/No, bỏ nút Cancel
                int conf = JOptionPane.showConfirmDialog(
                        this,
                        "Bạn có chắc muốn xóa loại này?",
                        "Xác nhận xóa",
                        JOptionPane.YES_NO_OPTION, // CHỈ YES VÀ NO
                        JOptionPane.QUESTION_MESSAGE
                );

                if (conf == JOptionPane.YES_OPTION) {
                    if (watchService.deleteWatchType(id)) {
                        JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
                        loadData(); txtName.setText("");
                    } else {
                        JOptionPane.showMessageDialog(this, "KHÔNG THỂ XÓA: Loại này đang có sản phẩm!", "Ràng buộc dữ liệu", JOptionPane.ERROR_MESSAGE);
                    }
                }
                return;
            }

            if (res) {
                loadData(); txtName.setText("");
                JOptionPane.showMessageDialog(this, "Thao tác thành công!");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}