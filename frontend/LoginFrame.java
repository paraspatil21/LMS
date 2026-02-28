package frontend;

import backend.dao.UserDAO;
import backend.models.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    private JTextField tfUsername;
    private JPasswordField pfPassword;
    private JComboBox<String> cbRole;
    private JButton btnLogin, btnRegister;
    private UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("Laptop Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Laptop Management System", JLabel.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Username:"), gbc);
        tfUsername = new JTextField(15);
        gbc.gridx = 1;
        mainPanel.add(tfUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Password:"), gbc);
        pfPassword = new JPasswordField(15);
        gbc.gridx = 1;
        mainPanel.add(pfPassword, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Role:"), gbc);
        cbRole = new JComboBox<>(new String[] { "ADMIN", "CUSTOMER" });
        gbc.gridx = 1;
        mainPanel.add(cbRole, gbc);

        JPanel btnPanel = new JPanel();
        btnLogin = new JButton("Login");
        btnRegister = new JButton("Register");
        btnPanel.add(btnLogin);
        btnPanel.add(btnRegister);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(btnPanel, gbc);

        add(mainPanel);

        btnLogin.addActionListener(this::handleLogin);
        btnRegister.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });
    }

    private void handleLogin(ActionEvent e) {
        String username = tfUsername.getText().trim();
        String password = new String(pfPassword.getPassword()).trim();
        String role = (String) cbRole.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = userDAO.login(username, password, role);
        if (user != null) {
            if ("ADMIN".equals(user.getRole())) {
                new AdminDashboard(user).setVisible(true);
            } else {
                new CustomerDashboard(user).setVisible(true);
            }
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials or role.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
