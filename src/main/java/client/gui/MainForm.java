package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.User;
import entity.Watch;
import entity.WatchType;
import remote.IWatchService;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;

public class MainForm extends JFrame {
    private IWatchService watchService;
    private User currentUser;

    private JTable tableWatch;
    private DefaultTableModel modelWatch;
    private JTextField txtSearch;
    private JComboBox<String> cbType, cbPriceRange;

    private JPanel pnlCards;
    private CardLayout cardLayout;
    private InvoicePanel pnlInvoice;
    private UserPanel pnlUser; // Panel quản lý User
    private StatisticPanel pnlStatistic;

    private final Color CLR_SIDEBAR = new Color(235, 245, 255);
    private final Color CLR_PRIMARY = new Color(0, 102, 204);
    private final Color CLR_SUCCESS = new Color(40, 167, 69);
    private final Color CLR_DANGER = new Color(220, 53, 69);

    public MainForm(IWatchService service, User user) {
        this.watchService = service;
        this.currentUser = user;

        setTitle("WATCH STORE MANAGEMENT - " + user.getFull_name().toUpperCase());
        setSize(1450, 850);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initGUI();
        loadWatchData();
    }

    private void initGUI() {
        JPanel root = new JPanel(new BorderLayout());

        // --- 1. SIDEBAR ---
        root.add(createSidebar(), BorderLayout.WEST);

        // --- 2. MAIN CONTENT (CARD LAYOUT) ---
        cardLayout = new CardLayout();
        pnlCards = new JPanel(cardLayout);

        // Khởi tạo các panel
        pnlInvoice = new InvoicePanel(watchService);

        pnlCards.add(createProductPanel(), "PRODUCT");
        pnlCards.add(new CustomerPanel(watchService), "CUSTOMER");
        pnlCards.add(pnlInvoice, "INVOICE");

        // Chỉ thêm tab Quản lý User nếu là Manager
        if (currentUser.getRole().equals("MANAGER")) {
            pnlUser = new UserPanel(watchService);
            pnlCards.add(pnlUser, "USER_MANAGEMENT");
        }

        pnlStatistic = new StatisticPanel(watchService);
        pnlCards.add(pnlStatistic, "STATISTIC");

        root.add(pnlCards, BorderLayout.CENTER);
        add(root);
    }

    private JPanel createSidebar() {
        JPanel pnlSidebar = new JPanel(new BorderLayout());
        pnlSidebar.setBackground(CLR_SIDEBAR);
        pnlSidebar.setPreferredSize(new Dimension(250, 0));
        pnlSidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(200, 220, 240)));

        JPanel pnlUserInfo = new JPanel();
        pnlUserInfo.setLayout(new BoxLayout(pnlUserInfo, BoxLayout.Y_AXIS));
        pnlUserInfo.setOpaque(false);
        pnlUserInfo.setBorder(BorderFactory.createEmptyBorder(30, 25, 30, 10));

        JLabel lblName = new JLabel(currentUser.getFull_name().toUpperCase());
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblName.setForeground(CLR_PRIMARY);
        JLabel lblRole = new JLabel("Vai Trò: " + (currentUser.getRole().equals("MANAGER") ? "Quản Lý" : "Nhân viên"));

        pnlUserInfo.add(lblName);
        pnlUserInfo.add(Box.createVerticalStrut(5));
        pnlUserInfo.add(lblRole);

        JPanel pnlMenu = new JPanel();
        pnlMenu.setLayout(new BoxLayout(pnlMenu, BoxLayout.Y_AXIS));
        pnlMenu.setOpaque(false);

        String[] menus = {"Sản phẩm", "Loại sản phẩm", "Khách hàng", "Hóa đơn", "Quản lý User", "Thống kê", "Đăng xuất"};
        for (String m : menus) {
            if ((m.equals("Quản lý User") || m.equals("Loại sản phẩm") || m.equals("Thống kê"))
                    && !currentUser.getRole().equals("MANAGER")) continue;
            pnlMenu.add(createSidebarBtn(m));
            pnlMenu.add(Box.createVerticalStrut(5));
        }

        pnlSidebar.add(pnlUserInfo, BorderLayout.NORTH);
        pnlSidebar.add(pnlMenu, BorderLayout.CENTER);
        return pnlSidebar;
    }

    private JButton createSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(250, 45));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setContentAreaFilled(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            switch (text) {
                case "Sản phẩm":
                    loadWatchData();
                    cardLayout.show(pnlCards, "PRODUCT");
                    break;
                case "Hóa đơn":
                    pnlInvoice.refreshData();
                    cardLayout.show(pnlCards, "INVOICE");
                    break;
                case "Khách hàng":
                    cardLayout.show(pnlCards, "CUSTOMER");
                    break;
                case "Quản lý User":
                    cardLayout.show(pnlCards, "USER_MANAGEMENT");
                    break;
                case "Thống kê":
                    pnlStatistic.updateAllStatistics(4, 2026); // Load dữ liệu mới nhất khi bấm vào
                    cardLayout.show(pnlCards, "STATISTIC");
                    break;
                case "Loại sản phẩm":
                    showManageTypeDialog();
                    break;
                case "Đăng xuất":
                    dispose();
                    new LoginForm(watchService).setVisible(true);
                    break;
            }
        });
        return btn;
    }

    private JPanel createProductPanel() {
        JPanel pnl = new JPanel(new BorderLayout(15, 15));
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlFilter.setOpaque(false);

        txtSearch = new JTextField(15);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tìm tên...");

        // Tìm kiếm real-time
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { handleWatchFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { handleWatchFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { handleWatchFilter(); }
        });

        cbType = new JComboBox<>();
        updateTypeComboBox();
        cbPriceRange = new JComboBox<>(new String[]{"Tất cả giá", "Dưới 3tr", "3-7tr", "7-20tr", "Trên 20tr"});

        JButton btnFilter = new JButton("LỌC");
        btnFilter.setBackground(CLR_PRIMARY); btnFilter.setForeground(Color.WHITE);
        btnFilter.addActionListener(e -> handleWatchFilter());

        pnlFilter.add(new JLabel("Tìm:")); pnlFilter.add(txtSearch);
        pnlFilter.add(new JLabel("Loại:")); pnlFilter.add(cbType);
        pnlFilter.add(new JLabel("Giá:")); pnlFilter.add(cbPriceRange);
        pnlFilter.add(btnFilter);

        if (currentUser.getRole().equals("MANAGER")) {
            JButton btnAdd = new JButton("+ THÊM SẢN PHẨM");
            btnAdd.setBackground(CLR_SUCCESS); btnAdd.setForeground(Color.WHITE);
            btnAdd.addActionListener(e -> showAddWatchDialog());
            pnlFilter.add(btnAdd);
        }

        String[] cols = {"Ảnh", "ID", "Tên sản phẩm", "Loại", "Đơn giá", "Kho", "Thao tác"};
        modelWatch = new DefaultTableModel(cols, 0) {
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Icon.class : Object.class; }
            @Override public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        tableWatch = new JTable(modelWatch);
        tableWatch.setRowHeight(110);

        TableColumnModel tcm = tableWatch.getColumnModel();
        tcm.getColumn(1).setPreferredWidth(40);
        tcm.getColumn(2).setPreferredWidth(300);

        if (currentUser.getRole().equals("MANAGER")) {
            tcm.getColumn(6).setPreferredWidth(180);
            tcm.getColumn(6).setCellRenderer(new ActionButtonRenderer());
            tcm.getColumn(6).setCellEditor(new ActionButtonEditor(new JCheckBox()));
        } else {
            tcm.removeColumn(tcm.getColumn(6));
        }

        pnl.add(pnlFilter, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tableWatch), BorderLayout.CENTER);
        return pnl;
    }

    // --- LOGIC FUNCTIONS ---
    public void loadWatchData() {
        try {
            List<Watch> list = watchService.findAllWatches();
            updateWatchTable(list);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void updateWatchTable(List<Watch> list) {
        modelWatch.setRowCount(0);
        for (Watch w : list) {
            modelWatch.addRow(new Object[]{
                    getIcon(w.getImage_path(), 90, 90), w.getId(), w.getName(),
                    w.getType() != null ? w.getType().getTypeName() : "N/A",
                    String.format("%,.0f VNĐ", w.getPrice()), w.getQuantity(), ""
            });
        }
    }

    private void handleWatchFilter() {
        try {
            String name = txtSearch.getText().trim();
            String type = cbType.getSelectedItem() != null ? cbType.getSelectedItem().toString() : "Tất cả loại";
            double min = 0, max = Double.MAX_VALUE;
            int pIdx = cbPriceRange.getSelectedIndex();
            if(pIdx == 1) max = 3000000;
            else if(pIdx == 2) { min = 3000000; max = 7000000; }
            else if(pIdx == 3) { min = 7000000; max = 20000000; }
            else if(pIdx == 4) min = 20000000;

            List<Watch> result = watchService.filterWatches(name, type, min, max);
            updateWatchTable(result);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleWatchEdit(int id) {
        try {
            List<Watch> list = watchService.findAllWatches();
            Watch selected = list.stream().filter(w -> w.getId() == id).findFirst().orElse(null);
            if (selected != null) {
                EditProductDialog diag = new EditProductDialog(this, watchService, selected);
                diag.setVisible(true);
                if (diag.isSuccess()) loadWatchData();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleWatchDelete(int id) {
        int confirm = JOptionPane.showConfirmDialog(this, "Xóa sản phẩm ID: " + id + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (watchService.deleteWatch(id)) {
                    loadWatchData();
                    JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
                }
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Lỗi: Sản phẩm đã có trong hóa đơn!"); }
        }
    }

    public void updateTypeComboBox() {
        try {
            cbType.removeAllItems();
            cbType.addItem("Tất cả loại");
            List<WatchType> types = watchService.findAllWatchTypes();
            for (WatchType t : types) cbType.addItem(t.getTypeName());
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showManageTypeDialog() {
        ManageTypeDialog diag = new ManageTypeDialog(this, watchService);
        diag.setVisible(true);
        updateTypeComboBox();
        loadWatchData();
    }

    private void showAddWatchDialog() {
        AddProductDialog diag = new AddProductDialog(this, watchService);
        diag.setVisible(true);
        if (diag.isSuccess()) loadWatchData();
    }

    private ImageIcon getIcon(String path, int w, int h) {
        try {
            File f = new File("src/main/resources/images/" + path);
            if (f.exists()) return new ImageIcon(new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) {}
        return null;
    }

    private JPanel createPlaceholderPanel(String text) {
        JPanel p = new JPanel(new GridBagLayout());
        p.add(new JLabel(text + " - ĐANG PHÁT TRIỂN"));
        return p;
    }

    // --- Inner Classes ---
    class ActionButtonRenderer extends JPanel implements TableCellRenderer {
        public ActionButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 8, 35));
            setOpaque(true);
            add(createBtn("SỬA", CLR_PRIMARY));
            add(createBtn("XÓA", CLR_DANGER));
        }
        private JButton createBtn(String t, Color c) {
            JButton b = new JButton(t);
            b.setBackground(c); b.setForeground(Color.WHITE);
            b.setFont(new Font("Segoe UI", Font.BOLD, 10));
            return b;
        }
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isS, boolean hasF, int r, int c) {
            setBackground(isS ? table.getSelectionBackground() : Color.WHITE);
            return this;
        }
    }

    class ActionButtonEditor extends DefaultCellEditor {
        private JPanel panel;
        private int currentRow;
        public ActionButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 35));
            JButton btnEdit = new JButton("SỬA");
            JButton btnDelete = new JButton("XÓA");
            btnEdit.setBackground(CLR_PRIMARY); btnEdit.setForeground(Color.WHITE);
            btnDelete.setBackground(CLR_DANGER); btnDelete.setForeground(Color.WHITE);

            btnEdit.addActionListener(e -> {
                int id = (int) tableWatch.getValueAt(currentRow, 1);
                fireEditingStopped();
                handleWatchEdit(id);
            });
            btnDelete.addActionListener(e -> {
                int id = (int) tableWatch.getValueAt(currentRow, 1);
                fireEditingStopped();
                handleWatchDelete(id);
            });
            panel.add(btnEdit); panel.add(btnDelete);
        }
        @Override public Component getTableCellEditorComponent(JTable t, Object v, boolean isS, int r, int c) {
            this.currentRow = r;
            panel.setBackground(t.getSelectionBackground());
            return panel;
        }
        @Override public Object getCellEditorValue() { return ""; }
    }
}

/*
package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.User;
import entity.Watch;
import entity.WatchType;
import remote.IWatchService;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;

public class MainForm extends JFrame {
    private IWatchService watchService;
    private User currentUser;

    private JTable tableWatch;
    private DefaultTableModel modelWatch;
    private JTextField txtSearch;
    private JComboBox<String> cbType, cbPriceRange;

    private JPanel pnlCards;
    private CardLayout cardLayout;
    private InvoicePanel pnlInvoice; // Biến để gọi refreshData

    private final Color CLR_SIDEBAR = new Color(235, 245, 255);
    private final Color CLR_PRIMARY = new Color(0, 102, 204);
    private final Color CLR_SUCCESS = new Color(40, 167, 69);
    private final Color CLR_DANGER = new Color(220, 53, 69);

    public MainForm(IWatchService service, User user) {
        this.watchService = service;
        this.currentUser = user;

        setTitle("WATCH STORE MANAGEMENT - " + user.getFull_name().toUpperCase());
        setSize(1450, 850);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initGUI();
        loadWatchData();
    }

    private void initGUI() {
        JPanel root = new JPanel(new BorderLayout());

        // --- 1. SIDEBAR ---
        root.add(createSidebar(), BorderLayout.WEST);

        // --- 2. MAIN CONTENT (CARD LAYOUT) ---
        cardLayout = new CardLayout();
        pnlCards = new JPanel(cardLayout);

        // Khởi tạo các panel
        pnlInvoice = new InvoicePanel(watchService);

        pnlCards.add(createProductPanel(), "PRODUCT");
        pnlCards.add(new CustomerPanel(watchService), "CUSTOMER");
        pnlCards.add(pnlInvoice, "INVOICE");
        if (currentUser.getRole().equals("MANAGER")) {
            pnlCards.add(new UserPanel(watchService), "USER_MANAGEMENT");
        }
        pnlCards.add(createPlaceholderPanel("THỐNG KÊ DOANH THU"), "STATISTIC");

        root.add(pnlCards, BorderLayout.CENTER);
        add(root);
    }

    private JPanel createSidebar() {
        JPanel pnlSidebar = new JPanel(new BorderLayout());
        pnlSidebar.setBackground(CLR_SIDEBAR);
        pnlSidebar.setPreferredSize(new Dimension(250, 0));
        pnlSidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(200, 220, 240)));

        JPanel pnlUser = new JPanel();
        pnlUser.setLayout(new BoxLayout(pnlUser, BoxLayout.Y_AXIS));
        pnlUser.setOpaque(false);
        pnlUser.setBorder(BorderFactory.createEmptyBorder(30, 25, 30, 10));

        JLabel lblName = new JLabel(currentUser.getFull_name().toUpperCase());
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblName.setForeground(CLR_PRIMARY);
        JLabel lblRole = new JLabel("Vai Trò: " + (currentUser.getRole().equals("MANAGER") ? "Quản Lý" : "Nhân viên"));

        pnlUser.add(lblName);
        pnlUser.add(Box.createVerticalStrut(5));
        pnlUser.add(lblRole);

        JPanel pnlMenu = new JPanel();
        pnlMenu.setLayout(new BoxLayout(pnlMenu, BoxLayout.Y_AXIS));
        pnlMenu.setOpaque(false);

        String[] menus = {"Sản phẩm", "Loại sản phẩm", "Khách hàng", "Hóa đơn", "Thống kê", "Đăng xuất"};
        for (String m : menus) {
            if ((m.equals("Loại sản phẩm") || m.equals("Thống kê")) && !currentUser.getRole().equals("MANAGER")) continue;
            pnlMenu.add(createSidebarBtn(m));
            pnlMenu.add(Box.createVerticalStrut(5));
        }

        pnlSidebar.add(pnlUser, BorderLayout.NORTH);
        pnlSidebar.add(pnlMenu, BorderLayout.CENTER);
        return pnlSidebar;
    }

    private JButton createSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(250, 45));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setContentAreaFilled(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            switch (text) {
                case "Sản phẩm":
                    loadWatchData();
                    cardLayout.show(pnlCards, "PRODUCT");
                    break;
                case "Hóa đơn":
                    pnlInvoice.refreshData(); // Cập nhật kho trước khi hiện
                    cardLayout.show(pnlCards, "INVOICE");
                    break;
                case "Khách hàng":
                    cardLayout.show(pnlCards, "CUSTOMER");
                    break;
                case "Loại sản phẩm":
                    showManageTypeDialog();
                    break;
                case "Quản lý User":
                    cardLayout.show(pnlCards, "USER_MANAGEMENT");
                    break;
                case "Đăng xuất":
                    dispose();
                    new LoginForm(watchService).setVisible(true);
                    break;
            }
        });
        return btn;
    }

    private JPanel createProductPanel() {
        JPanel pnl = new JPanel(new BorderLayout(15, 15));
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Toolbar
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlFilter.setOpaque(false);

        txtSearch = new JTextField(15);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tìm tên...");
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { handleWatchFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { handleWatchFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { handleWatchFilter(); }
        });

        cbType = new JComboBox<>();
        updateTypeComboBox();

        cbPriceRange = new JComboBox<>(new String[]{"Tất cả giá", "Dưới 3tr", "3-7tr", "7-20tr", "Trên 20tr"});

        JButton btnFilter = new JButton("LỌC");
        btnFilter.setBackground(CLR_PRIMARY); btnFilter.setForeground(Color.WHITE);
        btnFilter.addActionListener(e -> handleWatchFilter());

        pnlFilter.add(new JLabel("Tìm:")); pnlFilter.add(txtSearch);
        pnlFilter.add(new JLabel("Loại:")); pnlFilter.add(cbType);
        pnlFilter.add(new JLabel("Giá:")); pnlFilter.add(cbPriceRange);
        pnlFilter.add(btnFilter);

        if (currentUser.getRole().equals("MANAGER")) {
            JButton btnAdd = new JButton("+ THÊM SẢN PHẨM");
            btnAdd.setBackground(CLR_SUCCESS); btnAdd.setForeground(Color.WHITE);
            btnAdd.addActionListener(e -> showAddWatchDialog());
            pnlFilter.add(btnAdd);
        }

        // Bảng
        String[] cols = {"Ảnh", "ID", "Tên sản phẩm", "Loại", "Đơn giá", "Kho", "Thao tác"};
        modelWatch = new DefaultTableModel(cols, 0) {
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Icon.class : Object.class; }
            @Override public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        tableWatch = new JTable(modelWatch);
        tableWatch.setRowHeight(110);

        TableColumnModel tcm = tableWatch.getColumnModel();
        tcm.getColumn(1).setPreferredWidth(40);
        tcm.getColumn(2).setPreferredWidth(300);

        // Khôi phục cột THAO TÁC cho Manager
        if (currentUser.getRole().equals("MANAGER")) {
            tcm.getColumn(6).setPreferredWidth(180);
            tcm.getColumn(6).setCellRenderer(new ActionButtonRenderer());
            tcm.getColumn(6).setCellEditor(new ActionButtonEditor(new JCheckBox()));
        } else {
            tcm.removeColumn(tcm.getColumn(6));
        }

        pnl.add(pnlFilter, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tableWatch), BorderLayout.CENTER);
        return pnl;
    }

    // --- LOGIC FUNCTIONS ---
    public void loadWatchData() {
        try {
            List<Watch> list = watchService.findAllWatches();
            updateWatchTable(list);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void updateWatchTable(List<Watch> list) {
        modelWatch.setRowCount(0);
        for (Watch w : list) {
            modelWatch.addRow(new Object[]{
                    getIcon(w.getImage_path(), 90, 90), w.getId(), w.getName(),
                    w.getType() != null ? w.getType().getTypeName() : "N/A",
                    String.format("%,.0f VNĐ", w.getPrice()), w.getQuantity(), ""
            });
        }
    }

    private void handleWatchFilter() {
        try {
            String name = txtSearch.getText().trim();
            String type = cbType.getSelectedItem() != null ? cbType.getSelectedItem().toString() : "Tất cả loại";
            double min = 0, max = Double.MAX_VALUE;
            int pIdx = cbPriceRange.getSelectedIndex();
            if(pIdx == 1) max = 3000000;
            else if(pIdx == 2) { min = 3000000; max = 7000000; }
            else if(pIdx == 3) { min = 7000000; max = 20000000; }
            else if(pIdx == 4) min = 20000000;

            List<Watch> result = watchService.filterWatches(name, type, min, max);
            updateWatchTable(result);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleWatchEdit(int id) {
        try {
            List<Watch> list = watchService.findAllWatches();
            Watch selected = list.stream().filter(w -> w.getId() == id).findFirst().orElse(null);
            if (selected != null) {
                EditProductDialog diag = new EditProductDialog(this, watchService, selected);
                diag.setVisible(true);
                if (diag.isSuccess()) loadWatchData();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleWatchDelete(int id) {
        int confirm = JOptionPane.showConfirmDialog(this, "Xóa vĩnh viễn sản phẩm ID: " + id + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (watchService.deleteWatch(id)) {
                    loadWatchData();
                    JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
                }
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Lỗi: Sản phẩm đã có trong hóa đơn!"); }
        }
    }

    public void updateTypeComboBox() {
        try {
            cbType.removeAllItems();
            cbType.addItem("Tất cả loại");
            List<WatchType> types = watchService.findAllWatchTypes();
            for (WatchType t : types) cbType.addItem(t.getTypeName());
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showManageTypeDialog() {
        ManageTypeDialog diag = new ManageTypeDialog(this, watchService);
        diag.setVisible(true);
        updateTypeComboBox();
        loadWatchData();
    }

    private void showAddWatchDialog() {
        AddProductDialog diag = new AddProductDialog(this, watchService);
        diag.setVisible(true);
        if (diag.isSuccess()) loadWatchData();
    }

    private ImageIcon getIcon(String path, int w, int h) {
        try {
            File f = new File("src/main/resources/images/" + path);
            if (f.exists()) return new ImageIcon(new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) {}
        return null;
    }

    private JPanel createPlaceholderPanel(String text) {
        JPanel p = new JPanel(new GridBagLayout());
        p.add(new JLabel(text + " - ĐANG PHÁT TRIỂN"));
        return p;
    }


    class ActionButtonRenderer extends JPanel implements TableCellRenderer {
        public ActionButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 8, 35));
            setOpaque(true);
            add(createBtn("SỬA", CLR_PRIMARY));
            add(createBtn("XÓA", CLR_DANGER));
        }
        private JButton createBtn(String t, Color c) {
            JButton b = new JButton(t);
            b.setBackground(c); b.setForeground(Color.WHITE);
            b.setFont(new Font("Segoe UI", Font.BOLD, 10));
            return b;
        }
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isS, boolean hasF, int r, int c) {
            setBackground(isS ? table.getSelectionBackground() : Color.WHITE);
            return this;
        }
    }

    class ActionButtonEditor extends DefaultCellEditor {
        private JPanel panel;
        private int currentRow;
        public ActionButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 35));
            JButton btnEdit = new JButton("SỬA");
            JButton btnDelete = new JButton("XÓA");
            btnEdit.setBackground(CLR_PRIMARY); btnEdit.setForeground(Color.WHITE);
            btnDelete.setBackground(CLR_DANGER); btnDelete.setForeground(Color.WHITE);

            btnEdit.addActionListener(e -> {
                int id = (int) tableWatch.getValueAt(currentRow, 1);
                fireEditingStopped();
                handleWatchEdit(id);
            });
            btnDelete.addActionListener(e -> {
                int id = (int) tableWatch.getValueAt(currentRow, 1);
                fireEditingStopped();
                handleWatchDelete(id);
            });
            panel.add(btnEdit); panel.add(btnDelete);
        }
        @Override public Component getTableCellEditorComponent(JTable t, Object v, boolean isS, int r, int c) {
            this.currentRow = r;
            panel.setBackground(t.getSelectionBackground());
            return panel;
        }
        @Override public Object getCellEditorValue() { return ""; }
    }
}
*/

/*
package client.gui;

import com.formdev.flatlaf.FlatClientProperties;
import entity.User;
import entity.Watch;
import entity.WatchType;
import remote.IWatchService;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;

public class MainForm extends JFrame {
    private IWatchService watchService;
    private User currentUser;

    // Các Panel chính
    private JPanel pnlCards;
    private CardLayout cardLayout;
    private InvoicePanel pnlInvoice;
    private CustomerPanel pnlCustomer;

    // Components cho tab Sản phẩm
    private JTable tableWatch;
    private DefaultTableModel modelWatch;
    private JTextField txtSearch;
    private JComboBox<String> cbType, cbPriceRange;

    private final Color CLR_SIDEBAR = new Color(235, 245, 255);
    private final Color CLR_PRIMARY = new Color(0, 102, 204);

    public MainForm(IWatchService service, User user) {
        this.watchService = service;
        this.currentUser = user;

        setTitle("WATCH STORE MANAGEMENT - " + user.getFull_name().toUpperCase());
        setSize(1450, 850);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initGUI();
        loadWatchData();
    }

    private void initGUI() {
        JPanel root = new JPanel(new BorderLayout());

        // --- 1. SIDEBAR ---
        root.add(createSidebar(), BorderLayout.WEST);

        // --- 2. VÙNG NỘI DUNG CHÍNH (CARD LAYOUT) ---
        cardLayout = new CardLayout();
        pnlCards = new JPanel(cardLayout);

        // Khởi tạo các Panel con
        pnlInvoice = new InvoicePanel(watchService);
        pnlCustomer = new CustomerPanel(watchService);

        pnlCards.add(createProductPanel(), "PRODUCT");
        pnlCards.add(pnlCustomer, "CUSTOMER");
        pnlCards.add(pnlInvoice, "INVOICE");
        pnlCards.add(createPlaceholderPanel("MÀN HÌNH THỐNG KÊ"), "STATISTIC");

        root.add(pnlCards, BorderLayout.CENTER);
        add(root);
    }

    private JPanel createSidebar() {
        JPanel pnlSidebar = new JPanel(new BorderLayout());
        pnlSidebar.setBackground(CLR_SIDEBAR);
        pnlSidebar.setPreferredSize(new Dimension(250, 0));
        pnlSidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(200, 220, 240)));

        // Thông tin User
        JPanel pnlUser = new JPanel();
        pnlUser.setLayout(new BoxLayout(pnlUser, BoxLayout.Y_AXIS));
        pnlUser.setOpaque(false);
        pnlUser.setBorder(BorderFactory.createEmptyBorder(30, 25, 30, 10));

        JLabel lblName = new JLabel(currentUser.getFull_name().toUpperCase());
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblName.setForeground(CLR_PRIMARY);
        JLabel lblRole = new JLabel("Vai Trò: " + (currentUser.getRole().equals("MANAGER") ? "Quản Lý" : "Nhân viên"));

        pnlUser.add(lblName);
        pnlUser.add(Box.createVerticalStrut(5));
        pnlUser.add(lblRole);

        // Menu
        JPanel pnlMenu = new JPanel();
        pnlMenu.setLayout(new BoxLayout(pnlMenu, BoxLayout.Y_AXIS));
        pnlMenu.setOpaque(false);

        String[] menus = {"Sản phẩm", "Loại sản phẩm", "Khách hàng", "Hóa đơn", "Thống kê", "Đăng xuất"};
        for (String m : menus) {
            if ((m.equals("Loại sản phẩm") || m.equals("Thống kê")) && !currentUser.getRole().equals("MANAGER")) continue;
            pnlMenu.add(createSidebarBtn(m));
            pnlMenu.add(Box.createVerticalStrut(5));
        }

        pnlSidebar.add(pnlUser, BorderLayout.NORTH);
        pnlSidebar.add(pnlMenu, BorderLayout.CENTER);
        return pnlSidebar;
    }

    private JButton createSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(250, 45));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setContentAreaFilled(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            switch (text) {
                case "Sản phẩm":
                    loadWatchData();
                    cardLayout.show(pnlCards, "PRODUCT");
                    break;
                case "Hóa đơn":
                    pnlInvoice.refreshData(); // Cập nhật kho trước khi hiện
                    cardLayout.show(pnlCards, "INVOICE");
                    break;
                case "Khách hàng":
                    cardLayout.show(pnlCards, "CUSTOMER");
                    break;
                case "Loại sản phẩm":
                    showManageTypeDialog();
                    break;
                case "Thống kê":
                    cardLayout.show(pnlCards, "STATISTIC");
                    break;
                case "Đăng xuất":
                    dispose();
                    new LoginForm(watchService).setVisible(true); // Constructor nhận service
                    break;
            }
        });
        return btn;
    }

    private JPanel createProductPanel() {
        JPanel pnl = new JPanel(new BorderLayout(15, 15));
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Bộ lọc
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlFilter.setOpaque(false);

        txtSearch = new JTextField(15);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tìm tên...");

        cbType = new JComboBox<>();
        updateTypeComboBox();

        cbPriceRange = new JComboBox<>(new String[]{"Tất cả giá", "Dưới 3tr", "3-7tr", "7-20tr", "Trên 20tr"});

        JButton btnFilter = new JButton("LỌC");
        btnFilter.setBackground(CLR_PRIMARY); btnFilter.setForeground(Color.WHITE);
        btnFilter.addActionListener(e -> handleWatchFilter());

        pnlFilter.add(new JLabel("Tìm:")); pnlFilter.add(txtSearch);
        pnlFilter.add(new JLabel("Loại:")); pnlFilter.add(cbType);
        pnlFilter.add(new JLabel("Giá:")); pnlFilter.add(cbPriceRange);
        pnlFilter.add(btnFilter);

        // Bảng
        String[] cols = {"Ảnh", "ID", "Tên sản phẩm", "Loại", "Đơn giá", "Kho", "Thao tác"};
        modelWatch = new DefaultTableModel(cols, 0) {
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Icon.class : Object.class; }
            @Override public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        tableWatch = new JTable(modelWatch);
        tableWatch.setRowHeight(110);

        pnl.add(pnlFilter, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tableWatch), BorderLayout.CENTER);
        return pnl;
    }

    // --- LOGIC FUNCTIONS ---
    public void loadWatchData() {
        try {
            List<Watch> list = watchService.findAllWatches();
            modelWatch.setRowCount(0);
            for (Watch w : list) {
                modelWatch.addRow(new Object[]{
                        getIcon(w.getImage_path(), 90, 90), w.getId(), w.getName(),
                        w.getType() != null ? w.getType().getTypeName() : "N/A",
                        String.format("%,.0f VNĐ", w.getPrice()), w.getQuantity(), ""
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void updateTypeComboBox() {
        try {
            cbType.removeAllItems();
            cbType.addItem("Tất cả loại");
            List<WatchType> types = watchService.findAllWatchTypes();
            for (WatchType t : types) cbType.addItem(t.getTypeName());
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleWatchFilter() {
        // ... Logic lọc đã viết ở các câu trước ...
    }

    private void showManageTypeDialog() {
        ManageTypeDialog diag = new ManageTypeDialog(this, watchService);
        diag.setVisible(true);
        updateTypeComboBox();
        loadWatchData();
    }

    private ImageIcon getIcon(String path, int w, int h) {
        try {
            File f = new File("src/main/resources/images/" + path);
            if (f.exists()) return new ImageIcon(new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) {}
        return null;
    }

    private JPanel createPlaceholderPanel(String text) {
        JPanel p = new JPanel(new GridBagLayout());
        p.add(new JLabel(text + " - ĐANG PHÁT TRIỂN"));
        return p;
    }
}
*/

//package client.gui;
//
//import com.formdev.flatlaf.FlatClientProperties;
//import entity.User;
//import entity.Watch;
//import entity.WatchType;
//import remote.IWatchService;
//
//import javax.swing.*;
//import javax.swing.table.*;
//import java.awt.*;
//import java.awt.event.*;
//import java.io.File;
//import java.util.List;
//
//public class MainForm extends JFrame {
//    private IWatchService watchService;
//    private User currentUser;
//
//    // Components cho phần Sản phẩm (để có thể gọi từ các hàm logic)
//    private JTable tableWatch;
//    private DefaultTableModel modelWatch;
//    private JTextField txtSearch;
//    private JComboBox<String> cbType, cbPriceRange;
//
//    // Điều hướng nội dung chính
//    private JPanel pnlCards;
//    private CardLayout cardLayout;
//
//    private final Color CLR_SIDEBAR = new Color(235, 245, 255);
//    private final Color CLR_PRIMARY = new Color(0, 102, 204);
//    private final Color CLR_SUCCESS = new Color(40, 167, 69);
//    private final Color CLR_DANGER = new Color(220, 53, 69);
//
//    public MainForm(IWatchService service, User user) {
//        this.watchService = service;
//        this.currentUser = user;
//
//        setTitle("WATCH STORE MANAGEMENT - " + user.getFull_name().toUpperCase());
//        setSize(1450, 850);
//        setDefaultCloseOperation(EXIT_ON_CLOSE);
//        setLocationRelativeTo(null);
//
//        initGUI();
//        loadWatchData(); // Load dữ liệu ban đầu
//    }
//
//    private void initGUI() {
//        JPanel root = new JPanel(new BorderLayout());
//
//        // --- 1. SIDEBAR (Bên trái) ---
//        JPanel pnlSidebar = createSidebar();
//        root.add(pnlSidebar, BorderLayout.WEST);
//
//        // --- 2. MAIN CONTENT (Bên phải - CardLayout) ---
//        cardLayout = new CardLayout();
//        pnlCards = new JPanel(cardLayout);
//
//        // Thêm các Panel vào "kho" CardLayout
//        pnlCards.add(createProductPanel(), "PRODUCT");
//        pnlCards.add(new CustomerPanel(watchService), "CUSTOMER"); // Dùng Panel bạn đã hoàn thiện
//        pnlCards.add(createPlaceholderPanel("MÀN HÌNH HÓA ĐƠN"), "INVOICE");
//        pnlCards.add(createPlaceholderPanel("MÀN HÌNH THỐNG KÊ"), "STATISTIC");
//        pnlCards.add(new InvoicePanel(watchService), "INVOICE");
//
//        root.add(pnlCards, BorderLayout.CENTER);
//        add(root);
//    }
//
//    private JPanel createSidebar() {
//        JPanel pnlSidebar = new JPanel(new BorderLayout());
//        pnlSidebar.setBackground(CLR_SIDEBAR);
//        pnlSidebar.setPreferredSize(new Dimension(250, 0));
//        pnlSidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(200, 220, 240)));
//
//        // Thông tin User
//        JPanel pnlUser = new JPanel();
//        pnlUser.setLayout(new BoxLayout(pnlUser, BoxLayout.Y_AXIS));
//        pnlUser.setOpaque(false);
//        pnlUser.setBorder(BorderFactory.createEmptyBorder(30, 25, 30, 10));
//
//        JLabel lblName = new JLabel(currentUser.getFull_name().toUpperCase());
//        lblName.setFont(new Font("Segoe UI", Font.BOLD, 16));
//        lblName.setForeground(CLR_PRIMARY);
//        JLabel lblRole = new JLabel("Vai Trò: " + (currentUser.getRole().equals("MANAGER") ? "Quản Lý" : "Nhân viên"));
//        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//
//        pnlUser.add(lblName);
//        pnlUser.add(Box.createVerticalStrut(5));
//        pnlUser.add(lblRole);
//
//        // Menu điều hướng
//        JPanel pnlMenu = new JPanel();
//        pnlMenu.setLayout(new BoxLayout(pnlMenu, BoxLayout.Y_AXIS));
//        pnlMenu.setOpaque(false);
//
//        String[] menus = {"Sản phẩm", "Loại sản phẩm", "Khách hàng", "Hóa đơn", "Quản lý User", "Thống kê", "Đăng xuất"};
//        for (String m : menus) {
//            // Phân quyền hiển thị
//            if ((m.equals("Quản lý User") || m.equals("Loại sản phẩm") || m.equals("Thống kê"))
//                    && !currentUser.getRole().equals("MANAGER")) continue;
//
//            pnlMenu.add(createSidebarBtn(m));
//            pnlMenu.add(Box.createVerticalStrut(5));
//        }
//
//        pnlSidebar.add(pnlUser, BorderLayout.NORTH);
//        pnlSidebar.add(pnlMenu, BorderLayout.CENTER);
//        return pnlSidebar;
//    }
//
//    private JButton createSidebarBtn(String text) {
//        JButton btn = new JButton(text);
//        btn.setMaximumSize(new Dimension(250, 45));
//        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
//        btn.setForeground(new Color(60, 80, 100));
//        btn.setContentAreaFilled(false);
//        btn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 10));
//        btn.setHorizontalAlignment(SwingConstants.LEFT);
//        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
//
//        btn.addActionListener(e -> {
//            switch (text) {
//                case "Sản phẩm":
//                    cardLayout.show(pnlCards, "PRODUCT");
//                    loadWatchData();
//                    break;
//                case "Loại sản phẩm":
//                    showManageTypeDialog();
//                    break;
//                case "Khách hàng":
//                    cardLayout.show(pnlCards, "CUSTOMER");
//                    break;
//                case "Hóa đơn":
//                    cardLayout.show(pnlCards, "INVOICE");
//                    break;
//                case "Thống kê":
//                    cardLayout.show(pnlCards, "STATISTIC");
//                    break;
//                case "Đăng xuất":
//                    dispose();
//                    new LoginForm(watchService).setVisible(true); // Truyền service cho login
//                    break;
//            }
//        });
//
//        btn.addMouseListener(new MouseAdapter() {
//            public void mouseEntered(MouseEvent e) { btn.setOpaque(true); btn.setBackground(Color.WHITE); }
//            public void mouseExited(MouseEvent e) { btn.setOpaque(false); }
//        });
//        return btn;
//    }
//
//    private JPanel createProductPanel() {
//        JPanel pnlContent = new JPanel(new BorderLayout(15, 15));
//        pnlContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
//        pnlContent.setBackground(Color.WHITE);
//
//        // Thanh Lọc
//        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
//        pnlFilter.setOpaque(false);
//
//        txtSearch = new JTextField(15);
//        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tìm theo tên...");
//
//        cbType = new JComboBox<>();
//        updateTypeComboBox();
//
//        cbPriceRange = new JComboBox<>(new String[]{
//                "Tất cả mức giá", "Dưới 3 triệu", "Từ 3 - 7 triệu", "Từ 7 - 20 triệu", "Trên 20 triệu"
//        });
//
//        JButton btnFilter = new JButton("LỌC");
//        btnFilter.setBackground(CLR_PRIMARY); btnFilter.setForeground(Color.WHITE);
//        btnFilter.addActionListener(e -> handleWatchFilter());
//
//        pnlFilter.add(new JLabel("Tìm:")); pnlFilter.add(txtSearch);
//        pnlFilter.add(new JLabel("Loại:")); pnlFilter.add(cbType);
//        pnlFilter.add(new JLabel("Giá:")); pnlFilter.add(cbPriceRange);
//        pnlFilter.add(btnFilter);
//
//        if (currentUser.getRole().equals("MANAGER")) {
//            JButton btnAdd = new JButton("+ THÊM SẢN PHẨM");
//            btnAdd.setBackground(CLR_SUCCESS); btnAdd.setForeground(Color.WHITE);
//            btnAdd.addActionListener(e -> showAddWatchDialog());
//            pnlFilter.add(btnAdd);
//        }
//
//        // Bảng 7 cột
//        String[] cols = {"Ảnh", "ID", "Tên sản phẩm", "Loại", "Đơn giá", "Kho", "Thao tác"};
//        modelWatch = new DefaultTableModel(cols, 0) {
//            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Icon.class : Object.class; }
//            @Override public boolean isCellEditable(int r, int c) { return c == 6; }
//        };
//        tableWatch = new JTable(modelWatch);
//        tableWatch.setRowHeight(110);
//
//        TableColumnModel tcm = tableWatch.getColumnModel();
//        tcm.getColumn(1).setPreferredWidth(40);
//        tcm.getColumn(2).setPreferredWidth(300);
//
//        if (currentUser.getRole().equals("MANAGER")) {
//            tcm.getColumn(6).setPreferredWidth(180);
//            tcm.getColumn(6).setCellRenderer(new ActionButtonRenderer());
//            tcm.getColumn(6).setCellEditor(new ActionButtonEditor(new JCheckBox()));
//        } else {
//            tcm.removeColumn(tcm.getColumn(6));
//        }
//
//        pnlContent.add(pnlFilter, BorderLayout.NORTH);
//        pnlContent.add(new JScrollPane(tableWatch), BorderLayout.CENTER);
//        return pnlContent;
//    }
//
//    private JPanel createPlaceholderPanel(String text) {
//        JPanel p = new JPanel(new GridBagLayout());
//        p.add(new JLabel(text + " - ĐANG PHÁT TRIỂN"));
//        return p;
//    }
//
//    // --- Logic cho Sản phẩm ---
//
//    private void loadWatchData() {
//        try {
//            List<Watch> list = watchService.findAllWatches();
//            updateWatchTable(list);
//        } catch (Exception e) { e.printStackTrace(); }
//    }
//
//    private void updateWatchTable(List<Watch> list) {
//        modelWatch.setRowCount(0);
//        for (Watch w : list) {
//            modelWatch.addRow(new Object[]{
//                    getIcon(w.getImage_path(), 90, 90),
//                    w.getId(), w.getName(),
//                    w.getType() != null ? w.getType().getTypeName() : "N/A",
//                    String.format("%,.0f VNĐ", w.getPrice()),
//                    w.getQuantity(), ""
//            });
//        }
//    }
//
//    private void handleWatchFilter() {
//        try {
//            String name = txtSearch.getText().trim();
//            String type = cbType.getSelectedItem().toString();
//            double min = 0, max = Double.MAX_VALUE;
//
//            int priceIdx = cbPriceRange.getSelectedIndex();
//            switch (priceIdx) {
//                case 1: max = 3000000; break;
//                case 2: min = 3000000; max = 7000000; break;
//                case 3: min = 7000000; max = 20000000; break;
//                case 4: min = 20000000; break;
//            }
//
//            List<Watch> result = watchService.filterWatches(name, type, min, max);
//            updateWatchTable(result);
//        } catch (Exception e) { e.printStackTrace(); }
//    }
//
//    public void updateTypeComboBox() {
//        try {
//            cbType.removeAllItems();
//            cbType.addItem("Tất cả loại");
//            List<WatchType> types = watchService.findAllWatchTypes();
//            for (WatchType t : types) cbType.addItem(t.getTypeName());
//        } catch (Exception e) { e.printStackTrace(); }
//    }
//
//    private ImageIcon getIcon(String path, int w, int h) {
//        try {
//            File file = new File("src/main/resources/images/" + path);
//            if (file.exists()) return new ImageIcon(new ImageIcon(file.getAbsolutePath()).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
//        } catch (Exception e) {}
//        return null;
//    }
//
//    private void showAddWatchDialog() {
//        AddProductDialog diag = new AddProductDialog(this, watchService);
//        diag.setVisible(true);
//        if (diag.isSuccess()) loadWatchData();
//    }
//
//    private void handleWatchEdit(int id) {
//        try {
//            List<Watch> list = watchService.findAllWatches();
//            Watch selected = list.stream().filter(w -> w.getId() == id).findFirst().orElse(null);
//            if (selected != null) {
//                EditProductDialog diag = new EditProductDialog(this, watchService, selected);
//                diag.setVisible(true);
//                if (diag.isSuccess()) loadWatchData();
//            }
//        } catch (Exception e) { e.printStackTrace(); }
//    }
//
//    private void handleWatchDelete(int id) {
//        int confirm = JOptionPane.showConfirmDialog(this, "Xóa vĩnh viễn sản phẩm ID: " + id + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
//        if (confirm == JOptionPane.YES_OPTION) {
//            try {
//                if (watchService.deleteWatch(id)) {
//                    loadWatchData();
//                    JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
//                }
//            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Lỗi: Sản phẩm đã có trong hóa đơn!"); }
//        }
//    }
//
//    private void showManageTypeDialog() {
//        ManageTypeDialog diag = new ManageTypeDialog(this, watchService);
//        diag.setVisible(true);
//        updateTypeComboBox();
//        loadWatchData();
//    }
//
//    // --- Inner Classes cho Table ---
//
//    class ActionButtonRenderer extends JPanel implements TableCellRenderer {
//        public ActionButtonRenderer() {
//            setLayout(new FlowLayout(FlowLayout.CENTER, 8, 35));
//            setOpaque(true);
//            add(createBtn("SỬA", CLR_PRIMARY));
//            add(createBtn("XÓA", CLR_DANGER));
//        }
//        private JButton createBtn(String t, Color c) {
//            JButton b = new JButton(t);
//            b.setBackground(c); b.setForeground(Color.WHITE);
//            b.setFont(new Font("Segoe UI", Font.BOLD, 10));
//            return b;
//        }
//        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isS, boolean hasF, int r, int c) {
//            setBackground(isS ? table.getSelectionBackground() : Color.WHITE);
//            return this;
//        }
//    }
//
//    class ActionButtonEditor extends DefaultCellEditor {
//        private JPanel panel;
//        private int currentRow;
//        public ActionButtonEditor(JCheckBox checkBox) {
//            super(checkBox);
//            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 35));
//            JButton btnEdit = new JButton("SỬA");
//            JButton btnDelete = new JButton("XÓA");
//            btnEdit.setBackground(CLR_PRIMARY); btnEdit.setForeground(Color.WHITE);
//            btnDelete.setBackground(CLR_DANGER); btnDelete.setForeground(Color.WHITE);
//
//            btnEdit.addActionListener(e -> {
//                int id = (int) tableWatch.getValueAt(currentRow, 1);
//                fireEditingStopped();
//                handleWatchEdit(id);
//            });
//            btnDelete.addActionListener(e -> {
//                int id = (int) tableWatch.getValueAt(currentRow, 1);
//                fireEditingStopped();
//                handleWatchDelete(id);
//            });
//            panel.add(btnEdit); panel.add(btnDelete);
//        }
//        @Override public Component getTableCellEditorComponent(JTable t, Object v, boolean isS, int r, int c) {
//            this.currentRow = r;
//            panel.setBackground(t.getSelectionBackground());
//            return panel;
//        }
//        @Override public Object getCellEditorValue() { return ""; }
//    }
//}