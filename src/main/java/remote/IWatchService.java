package remote;

import entity.*;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IWatchService extends Remote {
    List<Watch> findAllWatches() throws RemoteException;
    List<WatchType> findAllWatchTypes() throws RemoteException;
    boolean addWatch(Watch watch) throws RemoteException;
    List<Watch> findWatchesByName(String name) throws RemoteException;
    boolean updateWatch(Watch watch) throws RemoteException;
    boolean deleteWatch(int id) throws RemoteException;
    boolean updateWatchStatus(int id, String newStatus) throws RemoteException;
    // Hàm lọcTheo tên, theo loại, và theo khoảng giá
    List<Watch> filterWatches(String name, String typeName, double minPrice, double maxPrice) throws RemoteException;
    User login(String username, String password) throws RemoteException;


    // Hàm CHỈ lấy hàng đang bán cho Nhân viên (StaffForm gọi hàm này)
    List<Watch> findActiveWatches() throws RemoteException;

    boolean addWatchType(WatchType type) throws RemoteException;
    boolean updateWatchType(WatchType type) throws RemoteException;
    boolean deleteWatchType(int typeId) throws RemoteException;
    // Customer Management
    List<Customer> findAllCustomers() throws RemoteException;
    Customer findCustomerByPhone(String phone)throws RemoteException;
    boolean addCustomer(Customer customer)throws RemoteException;
    boolean updateCustomer(Customer customer)throws RemoteException;
    boolean deleteCustomer(int id)throws RemoteException;

    List<Object[]> getPurchaseHistory(int customerId) throws RemoteException;

    boolean createInvoice(Invoice invoice) throws RemoteException;

    boolean addUser(User u)throws RemoteException;

    List<User> findAllUsers()throws RemoteException;

    User findUserById(int id)throws RemoteException;

    boolean updateUser(User u)throws RemoteException;

    List<Object[]> getRevenueByMonth(int month, int year)throws RemoteException;

    List<Object[]> getTopSellingProducts(int m, int y)throws RemoteException;

    long getTotalInvoicesByMonth(int m, int y)throws RemoteException;
}