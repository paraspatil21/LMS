package frontend;

import backend.dao.LaptopDAO;
import backend.dao.OrderDAO;
import backend.models.Laptop;
import backend.models.Order;
import backend.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private User admin;
    private LaptopDAO laptopDAO = new LaptopDAO();
    private OrderDAO orderDAO = new OrderDAO();

    private JTable laptopTable, orderTable;
    private DefaultTableModel laptopModel, orderModel;
    private JTextField tfName, tfPrice;
    private JComboBox<String> cbStatus;

    public AdminDashboard(User admin) {
        this.admin = admin;
        setTitle("Admin Dashboard - Laptop Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Laptops", buildLaptopPanel());
        tabs.addTab("Pending Orders", buildOrderPanel());

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblWelcome = new JLabel(" Welcome, Admin", JLabel.LEFT);
        lblWelcome.setFont(new Font("Serif", Font.BOLD, 16));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        topPanel.add(lblWelcome, BorderLayout.WEST);
        topPanel.add(btnLogout, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        refreshLaptopData();
        refreshOrderData();
    }

    private JPanel buildLaptopPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Form
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Laptop Management"));
        form.add(new JLabel("Laptop Name:"));
        tfName = new JTextField();
        form.add(tfName);
        form.add(new JLabel("Price:"));
        tfPrice = new JTextField();
        form.add(tfPrice);
        form.add(new JLabel("Status:"));
        cbStatus = new JComboBox<>(new String[] { "AVAILABLE", "SOLD" });
        form.add(cbStatus);

        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Add Laptop");
        JButton btnUpdate = new JButton("Update Laptop");
        JButton btnDelete = new JButton("Delete Laptop");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(form, BorderLayout.NORTH);
        leftPanel.add(btnPanel, BorderLayout.CENTER);

        // Table
        String[] cols = { "ID", "Name", "Price", "Status" };
        laptopModel = new DefaultTableModel(cols, 0);
        laptopTable = new JTable(laptopModel);
        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(new JScrollPane(laptopTable), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            String name = tfName.getText().trim();
            String priceStr = tfPrice.getText().trim();
            if (name.isEmpty() || priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields.");
                return;
            }
            Laptop l = new Laptop(0, name, Double.parseDouble(priceStr), "AVAILABLE");
            if (laptopDAO.insertLaptop(l)) {
                refreshLaptopData();
                clearLaptopFields();
            }
        });

        btnUpdate.addActionListener(e -> {
            int row = laptopTable.getSelectedRow();
            if (row == -1)
                return;
            int id = (int) laptopModel.getValueAt(row, 0);
            String name = tfName.getText().trim();
            double price = Double.parseDouble(tfPrice.getText().trim());
            String status = (String) cbStatus.getSelectedItem();
            Laptop l = new Laptop(id, name, price, status);
            if (laptopDAO.update(l)) {
                refreshLaptopData();
                clearLaptopFields();
            }
        });

        btnDelete.addActionListener(e -> {
            int row = laptopTable.getSelectedRow();
            if (row == -1)
                return;
            int id = (int) laptopModel.getValueAt(row, 0);
            if (laptopDAO.delete(id)) {
                refreshLaptopData();
                clearLaptopFields();
            }
        });

        laptopTable.getSelectionModel().addListSelectionListener(e -> {
            int row = laptopTable.getSelectedRow();
            if (row != -1) {
                tfName.setText(laptopModel.getValueAt(row, 1).toString());
                tfPrice.setText(laptopModel.getValueAt(row, 2).toString());
                cbStatus.setSelectedItem(laptopModel.getValueAt(row, 3).toString());
            }
        });

        return panel;
    }

    private JPanel buildOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = { "Order ID", "Customer", "Laptop ID", "Payment", "Status" };
        orderModel = new DefaultTableModel(cols, 0);
        orderTable = new JTable(orderModel);
        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);

        JButton btnConfirm = new JButton("Confirm Order");
        btnConfirm.addActionListener(e -> {
            int row = orderTable.getSelectedRow();
            if (row == -1)
                return;
            int orderId = (int) orderModel.getValueAt(row, 0);
            int laptopId = (int) orderModel.getValueAt(row, 2);
            if (orderDAO.confirmOrder(orderId, laptopId)) {
                refreshOrderData();
                refreshLaptopData();
            }
        });
        panel.add(btnConfirm, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshLaptopData() {
        laptopModel.setRowCount(0);
        List<Laptop> laptops = laptopDAO.getAllLaptops();
        for (Laptop l : laptops) {
            laptopModel.addRow(new Object[] { l.getLaptopId(), l.getLaptopName(), l.getPrice(), l.getStatus() });
        }
    }

    private void refreshOrderData() {
        orderModel.setRowCount(0);
        List<Order> orders = orderDAO.getPendingOrders();
        for (Order o : orders) {
            orderModel.addRow(new Object[] { o.getOrderId(), o.getCustomerName(), o.getLaptopId(), o.getPaymentMode(),
                    o.getOrderStatus() });
        }
    }

    private void clearLaptopFields() {
        tfName.setText("");
        tfPrice.setText("");
        cbStatus.setSelectedIndex(0);
    }
}
