package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.Watch;
import entity.WatchType;
import remote.IWatchService;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class EditProductDialog extends JDialog {
    private JTextField txtName, txtPrice, txtQuantity;
    private JComboBox<WatchType> cbType;
    private JLabel lblImagePreview;
    private String selectedImageName;
    private File sourceImageFile;
    private IWatchService watchService;
    private Watch currentWatch;
    private boolean success = false;

    public EditProductDialog(Frame parent, IWatchService service, Watch watch) {
        super(parent, "CHỈNH SỬA SẢN PHẨM", true);
        this.watchService = service;
        this.currentWatch = watch;
        this.selectedImageName = watch.getImage_path();

        setSize(480, 720);
        setLocationRelativeTo(parent);
        initGUI();
        // Cần load danh sách Loại trước khi đổ dữ liệu vào fields
        loadTypes();
        fillData();
    }

    private void initGUI() {
        setLayout(new BorderLayout());
        JPanel container = new JPanel(new BorderLayout(0, 20));
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel lblTitle = new JLabel("CHỈNH SỬA THÔNG TIN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0, 102, 204));
        container.add(lblTitle, BorderLayout.NORTH);

        JPanel pnlForm = new JPanel();
        pnlForm.setLayout(new BoxLayout(pnlForm, BoxLayout.Y_AXIS));
        pnlForm.setOpaque(false);

        // 1. Ảnh
        lblImagePreview = new JLabel("", SwingConstants.CENTER);
        lblImagePreview.setPreferredSize(new Dimension(200, 200));
        lblImagePreview.setMaximumSize(new Dimension(200, 200));
        lblImagePreview.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblImagePreview.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JButton btnBrowse = new JButton("Đổi hình ảnh...");
        btnBrowse.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBrowse.addActionListener(e -> chooseImage());

        // 2. Nhập liệu
        txtName = createInputField("Tên đồng hồ...");
        cbType = new JComboBox<>();
        cbType.setPreferredSize(new Dimension(0, 40));
        cbType.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean hasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, hasFocus);
                if (value instanceof WatchType) setText(((WatchType) value).getTypeName());
                return this;
            }
        });

        txtPrice = createInputField("Giá bán...");
        txtQuantity = createInputField("Số lượng...");

        pnlForm.add(lblImagePreview);
        pnlForm.add(Box.createVerticalStrut(10));
        pnlForm.add(btnBrowse);
        pnlForm.add(Box.createVerticalStrut(20));
        pnlForm.add(new JLabel("Tên đồng hồ:")); pnlForm.add(txtName);
        pnlForm.add(Box.createVerticalStrut(10));
        pnlForm.add(new JLabel("Loại sản phẩm:")); pnlForm.add(cbType);
        pnlForm.add(Box.createVerticalStrut(10));
        pnlForm.add(new JLabel("Đơn giá:")); pnlForm.add(txtPrice);
        pnlForm.add(Box.createVerticalStrut(10));
        pnlForm.add(new JLabel("Số lượng kho:")); pnlForm.add(txtQuantity);

        container.add(pnlForm, BorderLayout.CENTER);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        pnlActions.setOpaque(false);
        JButton btnCancel = new JButton("Hủy bỏ");
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = new JButton("LƯU THAY ĐỔI");
        btnSave.setPreferredSize(new Dimension(140, 40));
        btnSave.setBackground(new Color(0, 102, 204));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSave.addActionListener(e -> handleUpdate());

        pnlActions.add(btnCancel);
        pnlActions.add(btnSave);

        add(container, BorderLayout.CENTER);
        add(pnlActions, BorderLayout.SOUTH);
    }

    private void fillData() {
        txtName.setText(currentWatch.getName());
        txtPrice.setText(String.valueOf(currentWatch.getPrice()));
        txtQuantity.setText(String.valueOf(currentWatch.getQuantity()));
        lblImagePreview.setIcon(getIcon(currentWatch.getImage_path(), 200, 200));

        // Chọn đúng loại trong ComboBox dựa trên ID
        for (int i = 0; i < cbType.getItemCount(); i++) {
            if (cbType.getItemAt(i).getId() == currentWatch.getType().getId()) {
                cbType.setSelectedIndex(i);
                break;
            }
        }
    }

    private void handleUpdate() {
        try {
            if (sourceImageFile != null) {
                File dest = new File("src/main/resources/images/" + selectedImageName);
                Files.copy(sourceImageFile.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            currentWatch.setName(txtName.getText().trim());
            currentWatch.setPrice(Double.parseDouble(txtPrice.getText()));
            currentWatch.setQuantity(Integer.parseInt(txtQuantity.getText()));
            currentWatch.setType((WatchType) cbType.getSelectedItem());
            currentWatch.setImage_path(selectedImageName);

            if (watchService.updateWatch(currentWatch)) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                success = true;
                dispose();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private void loadTypes() {
        try {
            List<WatchType> types = watchService.findAllWatchTypes();
            for (WatchType t : types) cbType.addItem(t);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void chooseImage() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            sourceImageFile = fc.getSelectedFile();
            selectedImageName = sourceImageFile.getName();
            lblImagePreview.setIcon(new ImageIcon(new ImageIcon(sourceImageFile.getAbsolutePath()).getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH)));
        }
    }

    private JTextField createInputField(String hint) {
        JTextField tf = new JTextField();
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, hint);
        tf.setPreferredSize(new Dimension(0, 40));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return tf;
    }

    private ImageIcon getIcon(String path, int w, int h) {
        try {
            java.net.URL url = getClass().getResource("/images/" + path);
            if (url != null) return new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
            File file = new File("src/main/resources/images/" + path);
            if (file.exists()) return new ImageIcon(new ImageIcon(file.getAbsolutePath()).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) {}
        return null;
    }

    public boolean isSuccess() { return success; }
}