package frontend;

import backend.dao.CartDAO;
import backend.dao.LaptopDAO;
import backend.dao.WishlistDAO;
import backend.models.Laptop;
import backend.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerDashboard extends JFrame {
    private User user;
    private LaptopDAO laptopDAO = new LaptopDAO();
    private CartDAO cartDAO = new CartDAO();
    private WishlistDAO wishlistDAO = new WishlistDAO();

    private JTable laptopTable;
    private DefaultTableModel laptopModel;
    private JTextField tfSearch;

    public CustomerDashboard(User user) {
        this.user = user;
        setTitle("Customer Dashboard - Laptop Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Top Panel: Search and Logout
        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        tfSearch = new JTextField(20);
        searchPanel.add(tfSearch);
        JButton btnSearch = new JButton("Search");
        searchPanel.add(btnSearch);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCart = new JButton("Cart");
        JButton btnWishlist = new JButton("Wishlist");
        JButton btnMyOrders = new JButton("My Orders");
        JButton btnLogout = new JButton("Logout");
        navPanel.add(btnCart);
        navPanel.add(btnWishlist);
        navPanel.add(btnMyOrders);
        navPanel.add(btnLogout);

        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(navPanel, BorderLayout.EAST);

        // Table
        String[] cols = { "ID", "Laptop Name", "Price" };
        laptopModel = new DefaultTableModel(cols, 0);
        laptopTable = new JTable(laptopModel);
        JScrollPane scrollPane = new JScrollPane(laptopTable);

        // Bottom Panel: Actions
        JPanel bottomPanel = new JPanel();
        JButton btnAddToCart = new JButton("Add To Cart");
        JButton btnAddToWishlist = new JButton("Add To Wishlist");
        JButton btnBuyNow = new JButton("Buy Now");
        bottomPanel.add(btnAddToCart);
        bottomPanel.add(btnAddToWishlist);
        bottomPanel.add(btnBuyNow);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        btnSearch.addActionListener(e -> performSearch());
        btnAddToCart.addActionListener(e -> addToCart());
        btnAddToWishlist.addActionListener(e -> addToWishlist());
        btnBuyNow.addActionListener(e -> buyNow());
        btnCart.addActionListener(e -> new CartFrame(user).setVisible(true));
        btnWishlist.addActionListener(e -> new WishlistFrame(user).setVisible(true));
        btnMyOrders.addActionListener(e -> new MyOrdersFrame(user).setVisible(true));
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        refreshLaptopData();
    }

    private void refreshLaptopData() {
        laptopModel.setRowCount(0);
        List<Laptop> laptops = laptopDAO.getAllLaptops();
        for (Laptop l : laptops) {
            if ("AVAILABLE".equals(l.getStatus())) {
                laptopModel.addRow(new Object[] { l.getLaptopId(), l.getLaptopName(), l.getPrice() });
            }
        }
    }

    private void performSearch() {
        String query = tfSearch.getText().trim();
        laptopModel.setRowCount(0);
        List<Laptop> laptops = laptopDAO.searchLaptops(query);
        for (Laptop l : laptops) {
            if ("AVAILABLE".equals(l.getStatus())) {
                laptopModel.addRow(new Object[] { l.getLaptopId(), l.getLaptopName(), l.getPrice() });
            }
        }
    }

    private void addToCart() {
        int row = laptopTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a laptop.");
            return;
        }
        int id = (int) laptopModel.getValueAt(row, 0);
        String name = (String) laptopModel.getValueAt(row, 1);
        if (cartDAO.addToCart(user.getUserId(), id, name)) {
            JOptionPane.showMessageDialog(this, "Added to cart!");
        }
    }

    private void addToWishlist() {
        int row = laptopTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a laptop.");
            return;
        }
        int id = (int) laptopModel.getValueAt(row, 0);
        String name = (String) laptopModel.getValueAt(row, 1);
        if (wishlistDAO.addToWishlist(user.getUserId(), id, name)) {
            JOptionPane.showMessageDialog(this, "Added to wishlist!");
        }
    }

    private void buyNow() {
        int row = laptopTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a laptop.");
            return;
        }
        int id = (int) laptopModel.getValueAt(row, 0);
        String name = (String) laptopModel.getValueAt(row, 1);
        double price = (double) laptopModel.getValueAt(row, 2);
        Laptop l = new Laptop(id, name, price, "AVAILABLE");
        new BuyNowFrame(user, l).setVisible(true);
    }
}
