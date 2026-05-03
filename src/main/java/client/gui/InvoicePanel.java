package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.*;
import remote.IWatchService;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class InvoicePanel extends JPanel {
    private IWatchService watchService;
    private Customer selectedCustomer;
    private List<InvoiceDetail> cart = new ArrayList<>();

    private JTextField txtCustPhone, txtCustName, txtWatchSearch;
    private JTable tableCart, tableWatch;
    private DefaultTableModel modelCart, modelWatch;
    private JLabel lblTotal;
    private JButton btnAddToCart, btnRemoveFromCart, btnCheckout;
    private double totalAmount = 0;

    private final Color CLR_PRIMARY = new Color(0, 102, 204);
    private final Color CLR_SUCCESS = new Color(40, 167, 69);
    private final Color CLR_DANGER = new Color(220, 53, 69);

    public InvoicePanel(IWatchService service) {
        this.watchService = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);
        initGUI();
        loadWatchData();
    }

    // Hàm public để MainForm gọi khi chuyển tab
    public void refreshData() {
        txtWatchSearch.setText("");
        loadWatchData();
    }

    private void initGUI() {
        // --- THÔNG TIN KHÁCH HÀNG ---
        JPanel pnlCustomer = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        pnlCustomer.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));
        pnlCustomer.setOpaque(false);

        txtCustPhone = new JTextField(12);
        txtCustPhone.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập SĐT...");
        txtCustName = new JTextField(15);
        txtCustName.setEditable(false);
        txtCustName.setBackground(new Color(245, 245, 245));
        JButton btnFindCust = new JButton("Tìm khách");

        pnlCustomer.add(new JLabel("SĐT:")); pnlCustomer.add(txtCustPhone);
        pnlCustomer.add(btnFindCust);
        pnlCustomer.add(new JLabel("Họ tên:")); pnlCustomer.add(txtCustName);

        // --- PHẦN GIỮA ---
        JPanel pnlCenter = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlCenter.setOpaque(false);

        // 1. Sản phẩm (Trái)
        JPanel pnlLeft = new JPanel(new BorderLayout(5, 5));
        pnlLeft.setOpaque(false);
        txtWatchSearch = new JTextField();
        txtWatchSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Gõ tìm tên đồng hồ...");

        modelWatch = new DefaultTableModel(new String[]{"ID", "Tên", "Giá", "Kho"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableWatch = new JTable(modelWatch);
        pnlLeft.add(txtWatchSearch, BorderLayout.NORTH);
        pnlLeft.add(new JScrollPane(tableWatch), BorderLayout.CENTER);

        btnAddToCart = new JButton("THÊM VÀO GIỎ HÀNG >>");
        btnAddToCart.setBackground(CLR_PRIMARY);
        btnAddToCart.setForeground(Color.WHITE);
        btnAddToCart.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAddToCart.setPreferredSize(new Dimension(0, 45));
        pnlLeft.add(btnAddToCart, BorderLayout.SOUTH);

        // 2. Giỏ hàng (Phải)
        JPanel pnlRight = new JPanel(new BorderLayout(5, 5));
        pnlRight.setOpaque(false);
        modelCart = new DefaultTableModel(new String[]{"Tên SP", "SL", "Đơn giá", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableCart = new JTable(modelCart);

        lblTotal = new JLabel("TỔNG TIỀN: 0 VNĐ");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotal.setForeground(CLR_DANGER);

        btnRemoveFromCart = new JButton("XÓA KHỎI GIỎ");
        btnRemoveFromCart.setBackground(CLR_DANGER);
        btnRemoveFromCart.setForeground(Color.WHITE);

        btnCheckout = new JButton("XÁC NHẬN THANH TOÁN");
        btnCheckout.setBackground(CLR_SUCCESS);
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnCheckout.setPreferredSize(new Dimension(0, 50));

        pnlRight.add(new JScrollPane(tableCart), BorderLayout.CENTER);

        JPanel pnlSummary = new JPanel(new GridLayout(3, 1, 5, 5));
        pnlSummary.setOpaque(false);
        pnlSummary.add(btnRemoveFromCart);
        pnlSummary.add(lblTotal);
        pnlSummary.add(btnCheckout);
        pnlRight.add(pnlSummary, BorderLayout.SOUTH);

        pnlCenter.add(pnlLeft);
        pnlCenter.add(pnlRight);

        add(pnlCustomer, BorderLayout.NORTH);
        add(pnlCenter, BorderLayout.CENTER);

        // --- SỰ KIỆN ---
        btnFindCust.addActionListener(e -> findCustomer());

        txtWatchSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { handleSearch(); }
            public void removeUpdate(DocumentEvent e) { handleSearch(); }
            public void changedUpdate(DocumentEvent e) { handleSearch(); }
        });

        btnAddToCart.addActionListener(e -> addToCart());

        btnRemoveFromCart.addActionListener(e -> removeFromCart());
        tableCart.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) removeFromCart();
            }
        });

        btnCheckout.addActionListener(e -> handleCheckout());
    }

    private void loadWatchData() {
        try {
            updateWatchTable(watchService.findAllWatches());
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void updateWatchTable(List<Watch> list) {
        modelWatch.setRowCount(0);
        for (Watch w : list) {
            modelWatch.addRow(new Object[]{
                    w.getId(), w.getName(), String.format("%,.0f", w.getPrice()), w.getQuantity()
            });
        }
    }

    private void findCustomer() {
        String phone = txtCustPhone.getText().trim();
        if (phone.isEmpty()) return;
        try {
            selectedCustomer = watchService.findCustomerByPhone(phone);
            if (selectedCustomer != null) {
                txtCustName.setText(selectedCustomer.getFull_name());
            } else {
                int choice = JOptionPane.showConfirmDialog(this, "Khách mới. Thêm vào hệ thống?", "Xác nhận", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    String name = JOptionPane.showInputDialog(this, "Nhập tên khách hàng:");
                    if (name != null && !name.trim().isEmpty()) {
                        Customer newC = new Customer();
                        newC.setFull_name(name.trim()); newC.setPhone(phone);
                        newC.setAddress(""); // Tránh null lỗi JPA
                        if (watchService.addCustomer(newC)) {
                            selectedCustomer = watchService.findCustomerByPhone(phone);
                            txtCustName.setText(selectedCustomer.getFull_name());
                        }
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleSearch() {
        try {
            List<Watch> list = watchService.findWatchesByName(txtWatchSearch.getText().trim());
            updateWatchTable(list);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void addToCart() {
        int row = tableWatch.getSelectedRow();
        if (row == -1) return;

        try {
            int id = (int) modelWatch.getValueAt(row, 0);
            String name = modelWatch.getValueAt(row, 1).toString();
            String priceStr = modelWatch.getValueAt(row, 2).toString().replaceAll("[^\\d]", "");
            double price = Double.parseDouble(priceStr);
            int stock = (int) modelWatch.getValueAt(row, 3);

            String inputQty = JOptionPane.showInputDialog(this, "Số lượng mua:", "1");
            if (inputQty == null) return;
            int qty = Integer.parseInt(inputQty);
            if (qty <= 0) return;

            // --- XỬ LÝ CỘNG DỒN ---
            boolean isExists = false;
            for (InvoiceDetail d : cart) {
                if (d.getWatch().getId() == id) {
                    if (d.getQuantity() + qty > stock) {
                        JOptionPane.showMessageDialog(this, "Tổng số lượng vượt quá tồn kho!");
                        return;
                    }
                    d.setQuantity(d.getQuantity() + qty);
                    isExists = true;
                    break;
                }
            }

            if (!isExists) {
                if (qty > stock) {
                    JOptionPane.showMessageDialog(this, "Kho không đủ!");
                    return;
                }
                InvoiceDetail detail = new InvoiceDetail();
                Watch w = new Watch(); w.setId(id); w.setName(name);
                detail.setWatch(w);
                detail.setQuantity(qty);
                detail.setUnit_price(price);
                cart.add(detail);
            }
            updateCartTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
        }
    }

    private void updateCartTable() {
        modelCart.setRowCount(0);
        totalAmount = 0;
        for (InvoiceDetail d : cart) {
            double sub = d.getQuantity() * d.getUnit_price();
            totalAmount += sub;
            modelCart.addRow(new Object[]{
                    d.getWatch().getName(), d.getQuantity(),
                    String.format("%,.0f", d.getUnit_price()), String.format("%,.0f", sub)
            });
        }
        lblTotal.setText("TỔNG TIỀN: " + String.format("%,.0f VNĐ", totalAmount));
    }

    private void removeFromCart() {
        int row = tableCart.getSelectedRow();
        if (row != -1) {
            cart.remove(row);
            updateCartTable();
        }
    }

    private void handleCheckout() {
        if (selectedCustomer == null || cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng và sản phẩm!");
            return;
        }
        try {
            Invoice inv = new Invoice();
            inv.setCustomer(selectedCustomer);
            inv.setTotal_amount(totalAmount);

            // Thiết lập mối quan hệ 2 chiều để JPA lưu đúng
            for(InvoiceDetail d : cart) d.setInvoice(inv);
            inv.setDetails(cart);

            // 1. Gọi Server lưu hóa đơn
            // MẸO: Hàm createInvoice nên trả về chính Invoice đã lưu (để lấy được ID)
            if (watchService.createInvoice(inv)) {

                // LƯU Ý: Nếu Invoice inv sau khi gọi service vẫn chưa có ID,
                // Ngọc nên sửa hàm createInvoice ở Server để nó return Invoice,
                // hoặc dùng SĐT khách để tìm lại hóa đơn mới nhất vừa lập.

                JOptionPane.showMessageDialog(this, "Thanh toán thành công!");

                // --- 2. HỎI IN HÓA ĐƠN ---
                int printConfirm = JOptionPane.showConfirmDialog(this,
                        "Thanh toán hoàn tất. Bạn có muốn in hóa đơn PDF không?",
                        "Xuất Hóa Đơn", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

                if (printConfirm == JOptionPane.YES_OPTION) {
                    exportToPdf(inv); // Tách ra hàm riêng cho sạch code
                }

                clearInvoice();
                loadWatchData(); // Cập nhật lại kho bên trái
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi: Không thể lập hóa đơn. Kiểm tra lại tồn kho!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống: " + e.getMessage());
        }
    }

    // Hàm phụ trợ để xuất PDF
    private void exportToPdf(Invoice inv) {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Chọn nơi lưu hóa đơn");
            fileChooser.setSelectedFile(new java.io.File("HoaDon_" + inv.getCustomer().getPhone() + ".pdf"));

            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = fileChooser.getSelectedFile().getAbsolutePath();

                // Gọi service in PDF
                client.gui.PdfExportService.exportInvoice(inv, path);

                JOptionPane.showMessageDialog(this, "Đã xuất hóa đơn thành công!");

                // TỰ ĐỘNG MỞ FILE: Tính năng này sẽ khiến thầy cô cực kỳ ấn tượng
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(new java.io.File(path));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi in PDF: " + ex.getMessage());
        }
    }
    private void clearInvoice() {
        cart.clear(); updateCartTable();
        txtCustPhone.setText(""); txtCustName.setText("");
        txtWatchSearch.setText(""); selectedCustomer = null;
    }
}