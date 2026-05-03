package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.Watch;
import entity.WatchType;
import remote.IWatchService;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class AddProductDialog extends JDialog {
    private JTextField txtName, txtPrice, txtQuantity;
    private JComboBox<WatchType> cbType;
    private JLabel lblImagePreview;

    // --- BIẾN QUAN TRỌNG: Ghi nhớ thư mục cuối cùng ---
    private static File lastDirectory = new File("src/main/resources/images/");
    private String selectedImageName = "default.png";
    private File sourceImageFile;

    private IWatchService watchService;
    private boolean success = false;

    public AddProductDialog(Frame parent, IWatchService service) {
        super(parent, "THÊM SẢN PHẨM MỚI", true);
        this.watchService = service;
        setSize(480, 750);
        setLocationRelativeTo(parent);

        // Bo góc giao diện Modern
        getRootPane().putClientProperty(FlatClientProperties.STYLE, "arc:20");

        initGUI();
    }

    private void initGUI() {
        setLayout(new BorderLayout());
        JPanel container = new JPanel(new BorderLayout(0, 15));
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        // --- 1. Tiêu đề ---
        JLabel lblTitle = new JLabel("THÔNG TIN SẢN PHẨM", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(0, 102, 204));
        container.add(lblTitle, BorderLayout.NORTH);

        // --- 2. Form Nhập liệu ---
        JPanel pnlForm = new JPanel();
        pnlForm.setLayout(new BoxLayout(pnlForm, BoxLayout.Y_AXIS));
        pnlForm.setOpaque(false);

        // Khu vực Ảnh với Kéo & Thả
        lblImagePreview = new JLabel("Kéo ảnh vào đây hoặc bấm nút chọn", SwingConstants.CENTER);
        lblImagePreview.setPreferredSize(new Dimension(220, 220));
        lblImagePreview.setMaximumSize(new Dimension(220, 220));
        lblImagePreview.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblImagePreview.setBorder(BorderFactory.createDashedBorder(Color.GRAY, 3, 3));
        lblImagePreview.setToolTipText("Bạn có thể kéo trực tiếp file ảnh từ thư mục máy tính vào đây");

        // CẤU HÌNH DRAG & DROP
        lblImagePreview.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }
            @Override
            public boolean importData(TransferSupport support) {
                try {
                    List<File> files = (List<File>) support.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (!files.isEmpty()) {
                        File file = files.get(0);
                        processSelectedImage(file);
                        return true;
                    }
                } catch (Exception e) { e.printStackTrace(); }
                return false;
            }
        });

        JButton btnBrowse = new JButton("Chọn hình ảnh từ máy...");
        btnBrowse.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBrowse.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBrowse.addActionListener(e -> chooseImage());

        // Các ô nhập liệu
        txtName = createInputField("Ví dụ: Casio G-Shock GA-2100");
        cbType = new JComboBox<>();
        cbType.setPreferredSize(new Dimension(0, 40));
        cbType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        txtPrice = createInputField("Nhập giá (Ví dụ: 2,500,000)");
        txtQuantity = createInputField("Số lượng nhập kho...");

        pnlForm.add(lblImagePreview);
        pnlForm.add(Box.createVerticalStrut(10));
        pnlForm.add(btnBrowse);
        pnlForm.add(Box.createVerticalStrut(15));
        pnlForm.add(new JLabel("Tên đồng hồ:")); pnlForm.add(txtName);
        pnlForm.add(Box.createVerticalStrut(10));
        pnlForm.add(new JLabel("Loại sản phẩm:")); pnlForm.add(cbType);
        pnlForm.add(Box.createVerticalStrut(10));
        pnlForm.add(new JLabel("Đơn giá (VNĐ):")); pnlForm.add(txtPrice);
        pnlForm.add(Box.createVerticalStrut(10));
        pnlForm.add(new JLabel("Số lượng tồn:")); pnlForm.add(txtQuantity);

        container.add(pnlForm, BorderLayout.CENTER);

        // --- 3. Nút bấm Action ---
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        pnlActions.setBackground(new Color(245, 245, 245));

        JButton btnCancel = new JButton("Hủy bỏ");
        JButton btnSave = new JButton("LƯU SẢN PHẨM");
        btnSave.setPreferredSize(new Dimension(150, 40));
        btnSave.setBackground(new Color(0, 102, 204));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> handleSave());

        pnlActions.add(btnCancel);
        pnlActions.add(btnSave);

        add(container, BorderLayout.CENTER);
        add(pnlActions, BorderLayout.SOUTH);

        // Mẹo: Nhấn Enter là Lưu luôn
        getRootPane().setDefaultButton(btnSave);

        loadTypes();
    }

    private JTextField createInputField(String hint) {
        JTextField tf = new JTextField();
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, hint);
        tf.setPreferredSize(new Dimension(0, 42));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return tf;
    }

    private void loadTypes() {
        try {
            List<WatchType> types = watchService.findAllWatchTypes();
            cbType.removeAllItems();
            for (WatchType t : types) cbType.addItem(t);
            // Renderer để hiện tên Loại
            cbType.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean hasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, hasFocus);
                    if (value instanceof WatchType) setText(((WatchType) value).getTypeName());
                    return this;
                }
            });
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void chooseImage() {
        // Mở tại thư mục ghi nhớ lastDirectory
        JFileChooser fc = new JFileChooser(lastDirectory);
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Hình ảnh (JPG, PNG)", "jpg", "png", "jpeg"));

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            processSelectedImage(fc.getSelectedFile());
        }
    }

    private void processSelectedImage(File file) {
        this.sourceImageFile = file;
        this.selectedImageName = file.getName();
        // CẬP NHẬT: Ghi nhớ thư mục này cho lần sau
        lastDirectory = file.getParentFile();

        // Hiển thị Preview
        ImageIcon icon = new ImageIcon(new ImageIcon(file.getAbsolutePath())
                .getImage().getScaledInstance(220, 220, Image.SCALE_SMOOTH));
        lblImagePreview.setIcon(icon);
        lblImagePreview.setText("");
        lblImagePreview.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 204), 2));
    }

    private void handleSave() {
        try {
            String name = txtName.getText().trim();
            String priceStr = txtPrice.getText().replaceAll("[^\\d]", ""); // Loại bỏ ký tự lạ
            String qtyStr = txtQuantity.getText().trim();

            if (name.isEmpty() || priceStr.isEmpty() || qtyStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 1. Lưu file ảnh vào resources của project
            if (sourceImageFile != null) {
                File destDir = new File("src/main/resources/images/");
                if (!destDir.exists()) destDir.mkdirs();
                File destFile = new File(destDir, selectedImageName);
                Files.copy(sourceImageFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            // 2. Tạo đối tượng và lưu qua RMI
            Watch w = new Watch();
            w.setName(name);
            w.setPrice(Double.parseDouble(priceStr));
            w.setQuantity(Integer.parseInt(qtyStr));
            w.setType((WatchType) cbType.getSelectedItem());
            w.setImage_path(selectedImageName);
            w.setStatus("Đang kinh doanh");

            if (watchService.addWatch(w)) {
                JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");
                success = true;
                dispose();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi dữ liệu: " + e.getMessage());
        }
    }

    public boolean isSuccess() { return success; }
}