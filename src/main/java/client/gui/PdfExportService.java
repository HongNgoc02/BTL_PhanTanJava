package client.gui;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import entity.Invoice;
import entity.InvoiceDetail;

import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;

public class PdfExportService {

    public static void exportInvoice(Invoice invoice, String filePath) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        // --- Cấu hình Font tiếng Việt (Quan trọng) ---
        // Bạn cần chỉ đường dẫn đến font Arial hoặc Times New Roman trên máy bạn
        BaseFont bf = BaseFont.createFont("C:\\Windows\\Fonts\\Arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        Font fontTitle = new Font(bf, 18, Font.BOLD);
        Font fontBold = new Font(bf, 12, Font.BOLD);
        Font fontNormal = new Font(bf, 12, Font.NORMAL);

        // --- 1. Tiêu đề ---
        Paragraph title = new Paragraph("HÓA ĐƠN BÁN HÀNG", fontTitle);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph(" ")); // Dòng trống

        // --- 2. Thông tin khách hàng & Hóa đơn ---
        document.add(new Paragraph("Mã hóa đơn: " + invoice.getId(), fontNormal));
        document.add(new Paragraph("Khách hàng: " + invoice.getCustomer().getFull_name(), fontNormal));
        document.add(new Paragraph("Số điện thoại: " + invoice.getCustomer().getPhone(), fontNormal));
        document.add(new Paragraph("Ngày lập: " + invoice.getCreatedDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), fontNormal));
        document.add(new Paragraph("---------------------------------------------------------"));

        // --- 3. Bảng sản phẩm ---
        PdfPTable table = new PdfPTable(4); // 4 cột
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);

        // Header bảng
        String[] headers = {"Tên sản phẩm", "SL", "Đơn giá", "Thành tiền"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, fontBold));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            table.addCell(cell);
        }

        // Nội dung sản phẩm
        for (InvoiceDetail detail : invoice.getDetails()) {
            table.addCell(new Phrase(detail.getWatch().getName(), fontNormal));
            table.addCell(new Phrase(String.valueOf(detail.getQuantity()), fontNormal));
            table.addCell(new Phrase(String.format("%,.0f", detail.getUnit_price()), fontNormal));
            double subtotal = detail.getQuantity() * detail.getUnit_price();
            table.addCell(new Phrase(String.format("%,.0f", subtotal), fontNormal));
        }

        document.add(table);

        // --- 4. Tổng cộng ---
        Paragraph footer = new Paragraph("\nTỔNG CỘNG: " + String.format("%,.0f VNĐ", invoice.getTotal_amount()), fontTitle);
        footer.setAlignment(Element.ALIGN_RIGHT);
        document.add(footer);

        document.close();
    }
}