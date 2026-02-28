package frontend;

import backend.dao.OrderDAO;
import backend.models.Order;
import backend.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MyOrdersFrame extends JFrame {
    private User user;
    private OrderDAO orderDAO = new OrderDAO();
    private JTable orderTable;
    private DefaultTableModel orderModel;

    public MyOrdersFrame(User user) {
        this.user = user;
        setTitle("My Orders");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 450);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JLabel lblTitle = new JLabel("Order History", JLabel.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 18));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        String[] cols = { "Order ID", "Laptop", "Payment", "Status", "Transaction ID" };
        orderModel = new DefaultTableModel(cols, 0);
        orderTable = new JTable(orderModel);
        mainPanel.add(new JScrollPane(orderTable), BorderLayout.CENTER);

        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dispose());
        mainPanel.add(btnClose, BorderLayout.SOUTH);

        add(mainPanel);

        refreshOrderData();
    }

    private void refreshOrderData() {
        orderModel.setRowCount(0);
        List<Order> orders = orderDAO.getOrdersByUser(user.getUserId());
        for (Order o : orders) {
            orderModel.addRow(new Object[] {
                    o.getOrderId(),
                    o.getLaptopName(),
                    o.getPaymentMode(),
                    o.getOrderStatus(),
                    o.getTransactionId() != null ? o.getTransactionId() : "N/A"
            });
        }
    }
}
