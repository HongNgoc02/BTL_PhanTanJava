package client;

import entity.Watch;
import remote.IWatchService;
import java.rmi.Naming;
import java.util.List;

public class ClientApp {
    public static void main(String[] args) {
        try {
            // 1. Tìm kiếm service trên Server qua địa chỉ RMI
            // Chú ý: Địa chỉ phải khớp với Naming.rebind ở ServerApp
            IWatchService watchService = (IWatchService) Naming.lookup("rmi://localhost:1099/WatchService");

            System.out.println(">>> Đã kết nối tới RMI Server thành công!");
            System.out.println("------------------------------------------");

            // 2. Gọi hàm thử nghiệm: Lấy danh sách đồng hồ
            List<Watch> list = watchService.findAllWatches();

            if (list.isEmpty()) {
                System.out.println("Server hiện chưa có dữ liệu đồng hồ.");
            } else {
                System.out.println("DANH SÁCH ĐỒNG HỒ TỪ SERVER:");
                for (Watch w : list) {
                    System.out.println("- " + w.getName() + " | Giá: " + w.getPrice());
                }
            }

        } catch (Exception e) {
            System.err.println("Lỗi khi kết nối Client: " + e.getMessage());
            e.printStackTrace();
        }
    }
}