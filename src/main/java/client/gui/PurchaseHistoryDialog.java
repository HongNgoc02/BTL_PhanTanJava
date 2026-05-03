package client.gui;

import remote.IWatchService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PurchaseHistoryDialog extends JDialog {
    private JTable table;
    private DefaultTableModel model;
    private IWatchService watchService;

    public PurchaseHistoryDialog(Frame parent, IWatchService service, int customerId, String customerName) {
        super(parent, "LỊCH SỬ MUA HÀNG - KHÁCH HÀNG: " + customerName.toUpperCase(), true);
        this.watchService = service;

        setSize(900, 500);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Color.WHITE);

        initGUI();
        loadHistory(customerId);
    }

    private void initGUI() {
        setLayout(new BorderLayout(15, 15));

        // --- 1. Tiêu đề ---
        JLabel lblHeader = new JLabel("CHI TIẾT CÁC SẢN PHẨM ĐÃ MUA", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(new Color(0, 102, 204));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(lblHeader, BorderLayout.NORTH);

        // --- 2. Bảng hiển thị ---
        String[] columns = {"Ngày mua", "Tên sản phẩm", "Số lượng", "Đơn giá lúc mua", "Thành tiền"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Style Header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        add(scrollPane, BorderLayout.CENTER);

        // --- 3. Nút đóng ---
        JButton btnClose = new JButton("ĐÓNG");
        btnClose.setPreferredSize(new Dimension(100, 40));
        btnClose.addActionListener(e -> dispose());

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 20));
        pnlBottom.setOpaque(false);
        pnlBottom.add(btnClose);
        add(pnlBottom, BorderLayout.SOUTH);
    }

    private void loadHistory(int customerId) {
        try {
            // Định dạng ngày giờ và tiền tệ
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            List<Object[]> data = watchService.getPurchaseHistory(customerId);

            if (data.isEmpty()) {
                // Nếu chưa mua gì, có thể hiện thông báo hoặc dòng trống
                model.addRow(new Object[]{"Chưa có giao dịch", "-", "-", "-", "-"});
                return;
            }

            for (Object[] row : data) {
                LocalDateTime date = (LocalDateTime) row[0];
                String name = (String) row[1];
                int qty = (int) row[2];
                double price = (double) row[3];
                double subTotal = qty * price;

                model.addRow(new Object[]{
                        date.format(dtf),
                        name,
                        qty,
                        String.format("%,.0f VNĐ", price),
                        String.format("%,.0f VNĐ", subTotal)
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải lịch sử: " + e.getMessage());
        }
    }
}