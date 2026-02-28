package frontend;

import backend.dao.OrderDAO;
import backend.models.Laptop;
import backend.models.Order;
import backend.models.User;

import javax.swing.*;
import java.awt.*;

public class UpiPaymentFrame extends JFrame {
    private User user;
    private Laptop laptop;
    private String customerName, address, pincode, deliveryMode;
    private OrderDAO orderDAO = new OrderDAO();

    private JTextField tfTransactionId, tfUpiId;

    public UpiPaymentFrame(User user, Laptop laptop, String customerName, String address, String pincode,
            String deliveryMode) {
        this.user = user;
        this.laptop = laptop;
        this.customerName = customerName;
        this.address = address;
        this.pincode = pincode;
        this.deliveryMode = deliveryMode;

        setTitle("UPI Payment");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 500);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Scan QR & Pay ₹" + laptop.getPrice(), JLabel.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(lblTitle, gbc);

        // QR Placeholder
        JPanel qrPlaceholder = new JPanel();
        qrPlaceholder.setPreferredSize(new Dimension(150, 150));
        qrPlaceholder.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        qrPlaceholder.add(new JLabel("QR CODE PLACEHOLDER"));
        gbc.gridy = 1;
        mainPanel.add(qrPlaceholder, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Transaction ID:"), gbc);
        tfTransactionId = new JTextField();
        gbc.gridx = 1;
        mainPanel.add(tfTransactionId, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Your UPI ID:"), gbc);
        tfUpiId = new JTextField();
        gbc.gridx = 1;
        mainPanel.add(tfUpiId, gbc);

        JButton btnConfirm = new JButton("Confirm Payment");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(btnConfirm, gbc);

        add(mainPanel);

        btnConfirm.addActionListener(e -> confirmPayment());
    }

    private void confirmPayment() {
        String txnId = tfTransactionId.getText().trim();
        String upiId = tfUpiId.getText().trim();

        if (txnId.isEmpty() || upiId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter payment details.");
            return;
        }

        Order order = new Order();
        order.setUserId(user.getUserId());
        order.setLaptopId(laptop.getLaptopId());
        order.setCustomerName(customerName);
        order.setAddress(address);
        order.setPincode(pincode);
        order.setDeliveryMode(deliveryMode);
        order.setPaymentMode("ONLINE");
        order.setTransactionId(txnId);
        order.setUpiId(upiId);
        order.setOrderStatus("PENDING");

        if (orderDAO.placeOrder(order) != -1) {
            JOptionPane.showMessageDialog(this, "Payment Recorded! Order Pending Admin Approval.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Order failed.");
        }
    }
}
