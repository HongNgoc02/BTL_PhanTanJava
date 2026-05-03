package app;

import remote.IWatchService;
import remote.WatchServiceImpl;
import java.rmi.registry.LocateRegistry;
import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.InitialContext;

public class ServerApp {
    public static void main(String[] args) {
        try {
            // 1. Khởi tạo Registry tại cổng 1099 (mặc định RMI)
            LocateRegistry.createRegistry(1099);

            // 2. Khởi tạo đối tượng Service
            IWatchService service = new WatchServiceImpl();

            // 3. Đăng ký Service vào JNDI/Registry
            Context ctx = new InitialContext();
            ctx.bind("rmi://localhost:1099/WatchService", service);

            System.out.println("======================================");
            System.out.println("RMI SERVER ĐÃ SẴN SÀNG HOẠT ĐỘNG!");
            System.out.println("Đang chờ Client kết nối...");
            System.out.println("======================================");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}