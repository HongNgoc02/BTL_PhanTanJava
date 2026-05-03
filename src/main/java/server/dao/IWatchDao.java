package server.dao;

import entity.*;

import java.util.List;

public interface IWatchDao {
    User login(String username, String password);

    // Watch
    List<Watch> findAllWatches();
    List<Watch> findActiveWatches();
    List<Watch> filterWatches(String name, String typeName, double min, double max);
    boolean addWatch(Watch watch);
    boolean updateWatch(Watch watch);
    boolean deleteWatch(int id);
    boolean updateWatchStatus(int id, String newStatus);

    // WatchType
    List<WatchType> findAllWatchTypes();
    boolean addWatchType(WatchType type);
    boolean updateWatchType(WatchType type);
    boolean deleteWatchType(int typeId);
    // Customer Management
    List<Customer> findAllCustomers();
    Customer findCustomerByPhone(String phone);
    boolean addCustomer(Customer customer);
    boolean updateCustomer(Customer customer);
    boolean deleteCustomer(int id);

    List<Object[]> getPurchaseHistory(int customerId);

    boolean createInvoice(Invoice invoice);

    List<User> findAllUsers();
    boolean addUser(User user);
    boolean updateUser(User user);
    User findUserById(int id);

    List<Object[]> getRevenueByMonth(int month, int year);

    List<Object[]> getTopSellingProducts(int month, int year);

    long getTotalInvoicesByMonth(int month, int year);
}