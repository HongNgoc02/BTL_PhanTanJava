package server.dao.impl;

import entity.*;
import jakarta.persistence.EntityManager;
import server.dao.IWatchDao;
import java.util.List;

public class WatchDaoImpl implements IWatchDao {
    private EntityManager em;

    public WatchDaoImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public User login(String user, String pass) {
        try {
            // Thêm điều kiện: u.status = 'ACTIVE'
            String jpql = "SELECT u FROM User u WHERE u.username = :u AND u.password = :p AND u.status = 'ACTIVE'";

            return em.createQuery(jpql, User.class)
                    .setParameter("u", user)
                    .setParameter("p", pass)
                    .getSingleResult();
        } catch (Exception e) {
            // Nếu sai mật khẩu HOẶC tài khoản bị khóa, nó sẽ văng Exception và trả về null
            return null;
        }
    }

    @Override
    public List<Watch> findAllWatches() {
        return em.createQuery("SELECT w FROM Watch w", Watch.class).getResultList();
    }

    @Override
    public List<Watch> findActiveWatches() {
        return List.of();
    }

    @Override
    public List<Watch> filterWatches(String name, String type, double min, double max) {
        String jpql = "SELECT w FROM Watch w WHERE w.price BETWEEN :min AND :max ";
        if (name != null && !name.isEmpty()) jpql += "AND w.name LIKE :n ";
        if (type != null && !type.equals("Tất cả loại")) jpql += "AND w.type.typeName = :t ";

        var q = em.createQuery(jpql, Watch.class).setParameter("min", min).setParameter("max", max);
        if (name != null && !name.isEmpty()) q.setParameter("n", "%" + name + "%");
        if (type != null && !type.equals("Tất cả loại")) q.setParameter("t", type);
        return q.getResultList();
    }

    @Override
    public boolean addWatch(Watch w) {
        try {
            em.getTransaction().begin();
            em.persist(w);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) { em.getTransaction().rollback(); return false; }
    }

    @Override
    public boolean updateWatch(Watch w) {
        try {
            em.getTransaction().begin();
            em.merge(w);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) { em.getTransaction().rollback(); return false; }
    }

    @Override
    public boolean deleteWatch(int id) {
        try {
            em.getTransaction().begin();
            Watch w = em.find(Watch.class, id);
            if (w != null) { em.remove(w); em.getTransaction().commit(); return true; }
            return false;
        } catch (Exception e) { em.getTransaction().rollback(); return false; }
    }

    @Override
    public boolean updateWatchStatus(int id, String newStatus) {
        return false;
    }

    @Override
    public List<WatchType> findAllWatchTypes() {
        List<WatchType> list = em.createQuery("SELECT t FROM WatchType t", WatchType.class).getResultList();
        for (WatchType t : list) t.setWatches(null); // Tránh lỗi Lazy RMI
        return list;
    }

    @Override
    public boolean addWatchType(WatchType type) {
        try {
            em.getTransaction().begin();
            em.persist(type);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            return false;
        }
    }

    @Override
    public boolean deleteWatchType(int typeId) {
        try {
            em.getTransaction().begin();
            WatchType t = em.find(WatchType.class, typeId);
            if (t != null) {
                // Kiểm tra: Nếu loại này đang được dùng bởi ít nhất 1 cái đồng hồ thì KHÔNG cho xóa
                long count = (long) em.createQuery("SELECT COUNT(w) FROM Watch w WHERE w.type.id = :id")
                        .setParameter("id", typeId)
                        .getSingleResult();
                if (count > 0) {
                    em.getTransaction().rollback();
                    return false; // Trả về false để báo lỗi "Vi phạm ràng buộc"
                }
                em.remove(t);
                em.getTransaction().commit();
                return true;
            }
            return false;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            return false;
        }
    }

    @Override
    public boolean updateWatchType(WatchType type) {
        try {
            em.getTransaction().begin();
            em.merge(type);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            return false;
        }
    }
    @Override
    public List<Customer> findAllCustomers() {
        return em.createQuery("SELECT c FROM Customer c", Customer.class).getResultList();
    }

    @Override
    public Customer findCustomerByPhone(String phone) {
        try {
            return em.createQuery("SELECT c FROM Customer c WHERE c.phone = :p", Customer.class)
                    .setParameter("p", phone)
                    .getSingleResult();
        } catch (Exception e) {
            return null; // Không tìm thấy khách hàng với SĐT này
        }
    }

    @Override
    public boolean addCustomer(Customer c) {
        try {
            em.getTransaction().begin();
            em.persist(c);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateCustomer(Customer c) {
        try {
            em.getTransaction().begin();
            em.merge(c); // Cập nhật thông tin khách hàng dựa trên ID
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteCustomer(int id) {
        try {
            em.getTransaction().begin();
            Customer c = em.find(Customer.class, id);
            if (c != null) {
                // Kiểm tra ràng buộc: Nếu khách này đã mua hàng (có Invoice) thì không cho xóa
                long count = (long) em.createQuery("SELECT COUNT(i) FROM Invoice i WHERE i.customer.id = :cid")
                        .setParameter("cid", id)
                        .getSingleResult();

                if (count > 0) {
                    em.getTransaction().rollback();
                    System.out.println("Không thể xóa khách hàng đã có lịch sử hóa đơn!");
                    return false;
                }

                em.remove(c);
                em.getTransaction().commit();
                return true;
            }
            return false;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Object[]> getPurchaseHistory(int customerId) {
        String jpql = "SELECT i.createdDate, d.watch.name, d.quantity, d.unit_price " +
                "FROM InvoiceDetail d JOIN d.invoice i " +
                "WHERE i.customer.id = :cid ORDER BY i.createdDate DESC";

        return em.createQuery(jpql)
                .setParameter("cid", customerId)
                .getResultList();
    }

    @Override
    public boolean createInvoice(Invoice invoice) {
        try {
            em.getTransaction().begin();

            // 1. Lưu hóa đơn chính (Master)
            em.persist(invoice);

            // 2. Lưu chi tiết hóa đơn và cập nhật kho
            for (InvoiceDetail detail : invoice.getDetails()) {
                // Lưu chi tiết
                detail.setInvoice(invoice);
                em.persist(detail);

                // CẬP NHẬT KHO: Lấy đồng hồ ra và trừ số lượng
                Watch watch = em.find(Watch.class, detail.getWatch().getId());
                if (watch.getQuantity() < detail.getQuantity()) {
                    throw new Exception("Hàng trong kho không đủ cho sản phẩm: " + watch.getName());
                }
                watch.setQuantity(watch.getQuantity() - detail.getQuantity());
                em.merge(watch);
            }

            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<User> findAllUsers() {
        return em.createQuery("FROM User", User.class).getResultList();
    }

    @Override
    public boolean addUser(User user) {
        try {
            em.getTransaction().begin();
            user.setStatus("ACTIVE");
            em.persist(user);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            return false;
        }
    }

    @Override
    public boolean updateUser(User user) {
        try {
            em.getTransaction().begin();
            // Tìm user gốc trong DB dựa vào ID hoặc Username
            User existingUser = em.find(User.class, user.getId());

            if (existingUser != null) {
                existingUser.setFull_name(user.getFull_name());
                existingUser.setRole(user.getRole());
                existingUser.setStatus(user.getStatus()); // Cập nhật ACTIVE/INACTIVE

                if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
                    existingUser.setPassword(user.getPassword());
                }
                em.merge(existingUser);
            }
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            return false;
        }
    }
    @Override
    public User findUserById(int id) {
        try {
            return em.find(User.class, id);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public List<Object[]> getRevenueByMonth(int month, int year) {
        // Trả về danh sách gồm: [Ngày, Tổng tiền]
        String jpql = "SELECT DAY(i.createdDate), SUM(i.total_amount) " +
                "FROM Invoice i " +
                "WHERE MONTH(i.createdDate) = :m AND YEAR(i.createdDate) = :y " +
                "GROUP BY DAY(i.createdDate) " +
                "ORDER BY DAY(i.createdDate) ASC";

        return em.createQuery(jpql)
                .setParameter("m", month)
                .setParameter("y", year)
                .getResultList();
    }
    @Override
    public List<Object[]> getTopSellingProducts(int month, int year) {
        // Trả về: [Tên sản phẩm, Tổng số lượng bán]
        String jpql = "SELECT d.watch.name, SUM(d.quantity) " +
                "FROM InvoiceDetail d JOIN d.invoice i " +
                "WHERE MONTH(i.createdDate) = :m AND YEAR(i.createdDate) = :y " +
                "GROUP BY d.watch.name " +
                "ORDER BY SUM(d.quantity) DESC";

        return em.createQuery(jpql)
                .setParameter("m", month)
                .setParameter("y", year)
                .setMaxResults(5) // Lấy top 5
                .getResultList();
    }
    @Override
    public long getTotalInvoicesByMonth(int month, int year) {
        String jpql = "SELECT COUNT(i) FROM Invoice i WHERE MONTH(i.createdDate) = :m AND YEAR(i.createdDate) = :y";
        return em.createQuery(jpql, Long.class)
                .setParameter("m", month)
                .setParameter("y", year)
                .getSingleResult();
    }
}