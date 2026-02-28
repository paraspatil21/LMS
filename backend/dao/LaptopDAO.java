package backend.dao;

import backend.DBConnection;
import backend.models.Laptop;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LaptopDAO {
    public List<Laptop> getAllLaptops() {
        List<Laptop> list = new ArrayList<>();
        String sql = "SELECT * FROM laptops";
        try (Connection con = DBConnection.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Laptop(rs.getInt("laptop_id"), rs.getString("laptop_name"), rs.getDouble("price"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Laptop> searchLaptops(String query) {
        List<Laptop> list = new ArrayList<>();
        String sql = "SELECT * FROM laptops WHERE laptop_id=? OR laptop_name LIKE ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            int id = -1;
            try {
                id = Integer.parseInt(query);
            } catch (NumberFormatException ignored) {
            }
            ps.setInt(1, id);
            ps.setString(2, "%" + query + "%");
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

    public boolean insertLaptop(Laptop l) {
        String sql = "INSERT INTO laptops (laptop_name, price, status) VALUES (?, ?, 'AVAILABLE')";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, l.getLaptopName());
            ps.setDouble(2, l.getPrice());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Laptop l) {
        String sql = "UPDATE laptops SET laptop_name=?, price=?, status=? WHERE laptop_id=?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, l.getLaptopName());
            ps.setDouble(2, l.getPrice());
            ps.setString(3, l.getStatus());
            ps.setInt(4, l.getLaptopId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM laptops WHERE laptop_id=?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
