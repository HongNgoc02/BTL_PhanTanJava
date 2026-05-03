package app;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class TestConnection {
    public static void main(String[] args) {
        try {
            // Tên "WatchPU" phải giống hệt trong persistence.xml
            EntityManagerFactory emf = Persistence.createEntityManagerFactory("WatchPU");
            EntityManager em = emf.createEntityManager();

            if (em.isOpen()) {
                System.out.println(">>> KẾT NỐI JPA THÀNH CÔNG!");
            }
            em.close();
            emf.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}