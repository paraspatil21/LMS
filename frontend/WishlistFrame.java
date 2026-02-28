package frontend;

import backend.dao.WishlistDAO;
import backend.models.Laptop;
import backend.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class WishlistFrame extends JFrame {
    private User user;
    private WishlistDAO wishlistDAO = new WishlistDAO();
    private JTable wishlistTable;
    private DefaultTableModel wishlistModel;

    public WishlistFrame(User user) {
        this.user = user;
        setTitle("My Wishlist");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JLabel lblTitle = new JLabel("Your Wishlist", JLabel.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 18));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        String[] cols = { "Laptop ID", "Laptop Name", "Price" };
        wishlistModel = new DefaultTableModel(cols, 0);
        wishlistTable = new JTable(wishlistModel);
        mainPanel.add(new JScrollPane(wishlistTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        JButton btnRemove = new JButton("Remove Item");
        JButton btnClose = new JButton("Close");

        bottomPanel.add(btnRemove);
        bottomPanel.add(btnClose);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        btnRemove.addActionListener(e -> removeItem());
        btnClose.addActionListener(e -> dispose());

        refreshWishlistData();
    }

    private void refreshWishlistData() {
        wishlistModel.setRowCount(0);
        List<Laptop> items = wishlistDAO.getWishlistItems(user.getUserId());
        for (Laptop l : items) {
            wishlistModel.addRow(new Object[] { l.getLaptopId(), l.getLaptopName(), l.getPrice() });
        }
    }

    private void removeItem() {
        int row = wishlistTable.getSelectedRow();
        if (row == -1)
            return;
        int id = (int) wishlistModel.getValueAt(row, 0);
        if (wishlistDAO.removeFromWishlist(user.getUserId(), id)) {
            refreshWishlistData();
        }
    }
}
