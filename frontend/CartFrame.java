package frontend;

import backend.dao.CartDAO;
import backend.models.Laptop;
import backend.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CartFrame extends JFrame {
    private User user;
    private CartDAO cartDAO = new CartDAO();
    private JTable cartTable;
    private DefaultTableModel cartModel;

    public CartFrame(User user) {
        this.user = user;
        setTitle("Shopping Cart");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JLabel lblTitle = new JLabel("Your Shopping Cart", JLabel.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 18));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        String[] cols = { "Laptop ID", "Laptop Name", "Price" };
        cartModel = new DefaultTableModel(cols, 0);
        cartTable = new JTable(cartModel);
        mainPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        JButton btnRemove = new JButton("Remove Item");
        JButton btnCheckout = new JButton("Checkout Selected");
        JButton btnClose = new JButton("Close");

        bottomPanel.add(btnRemove);
        bottomPanel.add(btnCheckout);
        bottomPanel.add(btnClose);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        btnRemove.addActionListener(e -> removeItem());
        btnCheckout.addActionListener(e -> checkout());
        btnClose.addActionListener(e -> dispose());

        refreshCartData();
    }

    private void refreshCartData() {
        cartModel.setRowCount(0);
        List<Laptop> items = cartDAO.getCartItems(user.getUserId());
        for (Laptop l : items) {
            cartModel.addRow(new Object[] { l.getLaptopId(), l.getLaptopName(), l.getPrice() });
        }
    }

    private void removeItem() {
        int row = cartTable.getSelectedRow();
        if (row == -1)
            return;
        int id = (int) cartModel.getValueAt(row, 0);
        if (cartDAO.removeFromCart(user.getUserId(), id)) {
            refreshCartData();
        }
    }

    private void checkout() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a laptop to checkout.");
            return;
        }
        int id = (int) cartModel.getValueAt(row, 0);
        String name = (String) cartModel.getValueAt(row, 1);
        double price = (double) cartModel.getValueAt(row, 2);
        Laptop l = new Laptop(id, name, price, "AVAILABLE");
        new BuyNowFrame(user, l).setVisible(true);
        dispose();
    }
}
