package client.gui;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import remote.IWatchService;

import javax.swing.*;
import java.awt.*;
import java.util.Calendar;
import java.util.List;

public class StatisticPanel extends JPanel {
    private IWatchService watchService;

    private JComboBox<Integer> cbMonth, cbYear;
    private JPanel pnlRevenueChart, pnlProductChart;
    private JLabel lblTotalRevenue, lblTotalInvoices;

    private final Color CLR_PRIMARY = new Color(0, 102, 204);
    private final Color CLR_SUCCESS = new Color(40, 167, 69);

    public StatisticPanel(IWatchService service) {
        this.watchService = service;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        initFilter();
        initSummaryCards();
        initChartsArea();

        // Tự động load dữ liệu tháng hiện tại khi mở
        Calendar cal = Calendar.getInstance();
        updateAllStatistics(cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR));
    }

    private void initFilter() {
        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlTop.setOpaque(false);
        pnlTop.setBorder(BorderFactory.createTitledBorder("Bộ lọc thời gian"));

        cbMonth = new JComboBox<>();
        for (int i = 1; i <= 12; i++) cbMonth.addItem(i);

        cbYear = new JComboBox<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear - 2; i <= currentYear; i++) cbYear.addItem(i);

        // Set mặc định tháng hiện tại
        cbMonth.setSelectedItem(Calendar.getInstance().get(Calendar.MONTH) + 1);
        cbYear.setSelectedItem(currentYear);

        JButton btnView = new JButton("XEM BÁO CÁO");
        btnView.setBackground(CLR_PRIMARY);
        btnView.setForeground(Color.WHITE);
        btnView.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnView.addActionListener(e -> {
            int m = (int) cbMonth.getSelectedItem();
            int y = (int) cbYear.getSelectedItem();
            updateAllStatistics(m, y);
        });

        pnlTop.add(new JLabel("Tháng:")); pnlTop.add(cbMonth);
        pnlTop.add(new JLabel("Năm:")); pnlTop.add(cbYear);
        pnlTop.add(btnView);

        add(pnlTop, BorderLayout.NORTH);
    }

    private void initSummaryCards() {
        JPanel pnlCenterBase = new JPanel(new BorderLayout(10, 10));
        pnlCenterBase.setOpaque(false);

        JPanel pnlCards = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlCards.setOpaque(false);

        lblTotalRevenue = createStatCard("TỔNG DOANH THU", "0 VNĐ", CLR_SUCCESS);
        lblTotalInvoices = createStatCard("SỐ HÓA ĐƠN ĐÃ LẬP", "0", CLR_PRIMARY);

        pnlCards.add(lblTotalRevenue);
        pnlCards.add(lblTotalInvoices);

        pnlCenterBase.add(pnlCards, BorderLayout.NORTH);
        add(pnlCenterBase, BorderLayout.CENTER);
    }

    private void initChartsArea() {
        JPanel pnlCharts = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlCharts.setOpaque(false);

        pnlRevenueChart = new JPanel(new BorderLayout());
        pnlRevenueChart.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        pnlProductChart = new JPanel(new BorderLayout());
        pnlProductChart.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        pnlCharts.add(pnlRevenueChart);
        pnlCharts.add(pnlProductChart);

        // Lấy vùng center của BorderLayout chính để chứa biểu đồ
        ((JPanel)getComponent(1)).add(pnlCharts, BorderLayout.CENTER);
    }

    private JLabel createStatCard(String title, String value, Color color) {
        JLabel label = new JLabel("<html><center>" + title + "<br><b style='font-size: 18px;'>" + value + "</b></center></html>", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(color);
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        return label;
    }

    public void updateAllStatistics(int m, int y) {
        try {
            // 1. Lấy dữ liệu doanh thu
            List<Object[]> revenueData = watchService.getRevenueByMonth(m, y);
            drawRevenueChart(revenueData, m, y);

            // 2. Lấy dữ liệu top sản phẩm
            List<Object[]> topProductData = watchService.getTopSellingProducts(m, y);
            drawProductPieChart(topProductData, m);

            // 3. Cập nhật con số tổng
            double totalRevenue = 0; // Đặt tên là totalRevenue cho đồng bộ
            for (Object[] row : revenueData) {
                totalRevenue += (double) row[1];
            }

            // Gọi hàm đếm hóa đơn chuẩn từ Server
            long totalInvoices = watchService.getTotalInvoicesByMonth(m, y);

            // Cập nhật nhãn doanh thu (Sửa biến total thành totalRevenue ở đây)
            lblTotalRevenue.setText("<html><center>TỔNG DOANH THU THÁNG " + m +
                    "<br><b style='font-size: 18px;'>" + String.format("%,.0f VNĐ", totalRevenue) + "</b></center></html>");

            // Cập nhật nhãn số hóa đơn
            lblTotalInvoices.setText("<html><center>SỐ HÓA ĐƠN THÁNG " + m +
                    "<br><b style='font-size: 18px;'>" + totalInvoices + " Hóa đơn</b></center></html>");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void drawRevenueChart(List<Object[]> data, int m, int y) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Object[] row : data) {
            dataset.addValue((double) row[1], "Doanh thu", "N." + row[0]);
        }

        JFreeChart barChart = ChartFactory.createBarChart(
                "Doanh thu theo ngày (Tháng " + m + "/" + y + ")",
                "Ngày", "Số tiền (VNĐ)",
                dataset, PlotOrientation.VERTICAL, false, true, false);

        pnlRevenueChart.removeAll();
        pnlRevenueChart.add(new ChartPanel(barChart));
        pnlRevenueChart.validate();
    }

    private void drawProductPieChart(List<Object[]> data, int m) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        if (data != null && !data.isEmpty()) {
            for (Object[] row : data) {
                dataset.setValue(row[0].toString() + " (" + row[1] + ")", (Number) row[1]);
            }
        }

        JFreeChart pieChart = ChartFactory.createPieChart(
                "Tỷ lệ sản phẩm bán chạy - Tháng " + m,
                dataset, true, true, false);

        pnlProductChart.removeAll();
        pnlProductChart.add(new ChartPanel(pieChart));
        pnlProductChart.validate();
    }


}