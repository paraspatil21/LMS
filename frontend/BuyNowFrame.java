package frontend;

import backend.dao.OrderDAO;
import backend.models.Laptop;
import backend.models.Order;
import backend.models.User;

import javax.swing.*;
import java.awt.*;

public class BuyNowFrame extends JFrame {
    private User user;
    private Laptop laptop;
    private OrderDAO orderDAO = new OrderDAO();

    private JTextField tfName, tfPincode;
    private JTextArea taAddress;
    private JComboBox<String> cbDeliveryMode;
    private JRadioButton rbOnline, rbCod;

    public BuyNowFrame(User user, Laptop laptop) {
        this.user = user;
        this.laptop = laptop;

        setTitle("Buy Now");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Checkout", JLabel.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Customer Name:"), gbc);
        tfName = new JTextField();
        gbc.gridx = 1;
        mainPanel.add(tfName, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Address:"), gbc);
        taAddress = new JTextArea(3, 20);
        gbc.gridx = 1;
        mainPanel.add(new JScrollPane(taAddress), gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Pincode:"), gbc);
        tfPincode = new JTextField();
        gbc.gridx = 1;
        mainPanel.add(tfPincode, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        mainPanel.add(new JLabel("Delivery Mode:"), gbc);
        cbDeliveryMode = new JComboBox<>(new String[] { "STANDARD", "EXPRESS" });
        gbc.gridx = 1;
        mainPanel.add(cbDeliveryMode, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        mainPanel.add(new JLabel("Payment Mode:"), gbc);
        JPanel payPanel = new JPanel();
        rbOnline = new JRadioButton("ONLINE");
        rbCod = new JRadioButton("COD", true);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbOnline);
        bg.add(rbCod);
        payPanel.add(rbOnline);
        payPanel.add(rbCod);
        gbc.gridx = 1;
        mainPanel.add(payPanel, gbc);

        JButton btnPlaceOrder = new JButton("Place Order");
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        mainPanel.add(btnPlaceOrder, gbc);

        add(mainPanel);

        btnPlaceOrder.addActionListener(e -> placeOrder());
    }

    private void placeOrder() {
        String name = tfName.getText().trim();
        String address = taAddress.getText().trim();
        String pincode = tfPincode.getText().trim();
        String dMode = (String) cbDeliveryMode.getSelectedItem();
        String pMode = rbOnline.isSelected() ? "ONLINE" : "COD";

        if (name.isEmpty() || address.isEmpty() || pincode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        if ("ONLINE".equals(pMode)) {
            new UpiPaymentFrame(user, laptop, name, address, pincode, dMode).setVisible(true);
            dispose();
        } else {
            Order order = new Order();
            order.setUserId(user.getUserId());
            order.setLaptopId(laptop.getLaptopId());
            order.setCustomerName(name);
            order.setAddress(address);
            order.setPincode(pincode);
            order.setDeliveryMode(dMode);
            order.setPaymentMode("COD");
            order.setOrderStatus("PENDING");

            if (orderDAO.placeOrder(order) != -1) {
                JOptionPane.showMessageDialog(this, "Order Placed Successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Order failed.");
            }
        }
    }
}
