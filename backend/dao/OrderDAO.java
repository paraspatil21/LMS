package backend.dao;

import backend.DBConnection;
import backend.models.Order;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    public int placeOrder(Order order) {
        String sql = "INSERT INTO orders (user_id, laptop_id, customer_name, address, pincode, delivery_mode, payment_mode, transaction_id, upi_id, order_status) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId());
            ps.setInt(2, order.getLaptopId());
            ps.setString(3, order.getCustomerName());
            ps.setString(4, order.getAddress());
            ps.setString(5, order.getPincode());
            ps.setString(6, order.getDeliveryMode());
            ps.setString(7, order.getPaymentMode());
            ps.setString(8, order.getTransactionId());
            ps.setString(9, order.getUpiId());

            if (ps.executeUpdate() > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next())
                    return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public List<Order> getPendingOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, l.laptop_name FROM orders o JOIN laptops l ON o.laptop_id = l.laptop_id WHERE o.order_status='PENDING'";
        try (Connection con = DBConnection.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Order> getOrdersByUser(int userId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, l.laptop_name FROM orders o JOIN laptops l ON o.laptop_id = l.laptop_id WHERE o.user_id=?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean confirmOrder(int orderId, int laptopId) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Step 1: Confirm Order
            String sql1 = "UPDATE orders SET order_status='CONFIRMED' WHERE order_id=?";
            try (PreparedStatement ps1 = con.prepareStatement(sql1)) {
                ps1.setInt(1, orderId);
                ps1.executeUpdate();
            }

            // Step 2: Update Laptop Status
            String sql2 = "UPDATE laptops SET status='SOLD' WHERE laptop_id=?";
            try (PreparedStatement ps2 = con.prepareStatement(sql2)) {
                ps2.setInt(1, laptopId);
                ps2.executeUpdate();
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setUserId(rs.getInt("user_id"));
        o.setLaptopId(rs.getInt("laptop_id"));
        o.setCustomerName(rs.getString("customer_name"));
        o.setAddress(rs.getString("address"));
        o.setPincode(rs.getString("pincode"));
        o.setDeliveryMode(rs.getString("delivery_mode"));
        o.setPaymentMode(rs.getString("payment_mode"));
        o.setTransactionId(rs.getString("transaction_id"));
        o.setUpiId(rs.getString("upi_id"));
        o.setOrderStatus(rs.getString("order_status"));
        o.setLaptopName(rs.getString("laptop_name"));
        return o;
    }
}
