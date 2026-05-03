package remote;

import entity.*;
import server.dao.IWatchDao;
import server.dao.impl.WatchDaoImpl;
import jakarta.persistence.Persistence;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class WatchServiceImpl extends UnicastRemoteObject implements IWatchService {
    private IWatchDao watchDao;

    public WatchServiceImpl() throws RemoteException {
        var em = Persistence.createEntityManagerFactory("WatchPU").createEntityManager();
        this.watchDao = new WatchDaoImpl(em);
    }

    // --- CHỨC NĂNG ĐĂNG NHẬP ---
    @Override
    public User login(String user, String pass) throws RemoteException {
        return watchDao.login(user, pass);
    }

    // --- QUẢN LÝ SẢN PHẨM (WATCH) ---
    @Override
    public List<Watch> findAllWatches() throws RemoteException {
        return watchDao.findAllWatches();
    }

    @Override
    public boolean addWatch(Watch watch) throws RemoteException {
        return watchDao.addWatch(watch);
    }

    @Override
    public boolean updateWatch(Watch w) throws RemoteException {
        return watchDao.updateWatch(w);
    }

    @Override
    public boolean deleteWatch(int id) throws RemoteException {
        return watchDao.deleteWatch(id);
    }

    @Override
    public List<Watch> filterWatches(String n, String t, double min, double max) throws RemoteException {
        return watchDao.filterWatches(n, t, min, max);
    }

    @Override
    public List<Watch> findActiveWatches() throws RemoteException {

        return watchDao.findAllWatches();
    }

    @Override
    public boolean updateWatchStatus(int id, String s) throws RemoteException {
        return watchDao.updateWatchStatus(id, s);
    }

    @Override
    public List<Watch> findWatchesByName(String n) throws RemoteException {
        return watchDao.filterWatches(n, "Tất cả loại", 0, Double.MAX_VALUE);
    }

    // --- QUẢN LÝ LOẠI (WATCH TYPE) ---
    @Override
    public List<WatchType> findAllWatchTypes() throws RemoteException {
        return watchDao.findAllWatchTypes();
    }

    @Override
    public boolean addWatchType(WatchType t) throws RemoteException {
        return watchDao.addWatchType(t);
    }

    @Override
    public boolean updateWatchType(WatchType t) throws RemoteException {
        return watchDao.updateWatchType(t);
    }

    @Override
    public boolean deleteWatchType(int id) throws RemoteException {
        return watchDao.deleteWatchType(id);
    }

    // --- QUẢN LÝ KHÁCH HÀNG (CUSTOMER) ---
    @Override
    public List<Customer> findAllCustomers() throws RemoteException {
        return watchDao.findAllCustomers();
    }

    @Override
    public Customer findCustomerByPhone(String phone) throws RemoteException {
        return watchDao.findCustomerByPhone(phone);
    }

    @Override
    public boolean addCustomer(Customer customer) throws RemoteException {
        return watchDao.addCustomer(customer);
    }

    @Override
    public boolean updateCustomer(Customer customer) throws RemoteException {
        return watchDao.updateCustomer(customer);
    }

    @Override
    public boolean deleteCustomer(int id) throws RemoteException {
        return watchDao.deleteCustomer(id);
    }
    @Override
    public List<Object[]> getPurchaseHistory(int customerId) throws RemoteException {
        return watchDao.getPurchaseHistory(customerId);
    }
    @Override
    public boolean createInvoice(Invoice invoice) throws RemoteException {
        return watchDao.createInvoice(invoice);
    }

    @Override
    public boolean addUser(User u) throws RemoteException {
        return watchDao.addUser(u);
    }

    @Override
    public List<User> findAllUsers() throws RemoteException {
        return watchDao.findAllUsers();
    }

    @Override
    public User findUserById(int id) throws RemoteException {
        return watchDao.findUserById(id);
    }

    @Override
    public boolean updateUser(User u) throws RemoteException {
        return watchDao.updateUser(u);
    }

    @Override
    public List<Object[]> getRevenueByMonth(int month, int year) {
        return watchDao.getRevenueByMonth(month, year);
    }

    @Override
    public List<Object[]> getTopSellingProducts(int m, int y) throws RemoteException {
        return watchDao.getTopSellingProducts(m, y);
    }

    @Override
    public long getTotalInvoicesByMonth(int m, int y) throws RemoteException {
        return watchDao.getTotalInvoicesByMonth(m, y);
    }
}