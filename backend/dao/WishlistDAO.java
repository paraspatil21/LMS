package backend.dao;

import backend.DBConnection;
import backend.models.Laptop;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WishlistDAO {
    public boolean addToWishlist(int userId, int laptopId, String laptopName) {
        String sql = "INSERT INTO wishlist (user_id, laptop_id, laptop_name) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, laptopId);
            ps.setString(3, laptopName);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Laptop> getWishlistItems(int userId) {
        List<Laptop> list = new ArrayList<>();
        String sql = "SELECT l.* FROM laptops l JOIN wishlist w ON l.laptop_id = w.laptop_id WHERE w.user_id=?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Laptop(rs.getInt("laptop_id"), rs.getString("laptop_name"), rs.getDouble("price"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean removeFromWishlist(int userId, int laptopId) {
        String sql = "DELETE FROM wishlist WHERE user_id=? AND laptop_id=?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, laptopId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
