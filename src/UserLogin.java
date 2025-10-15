import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class UserLogin extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    
    public UserLogin() {
        setTitle("User Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel titleLabel = new JLabel("User Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);
        
        JLabel emailLabel = new JLabel("Email:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(emailLabel, gbc);
        
        emailField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(emailField, gbc);
        
        JLabel passwordLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(passwordLabel, gbc);
        
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(passwordField, gbc);
        
        JButton loginBtn = new JButton("Login");
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(loginBtn, gbc);
        
        JButton registerBtn = new JButton("Register");
        gbc.gridx = 1;
        gbc.gridy = 3;
        add(registerBtn, gbc);
        
        JButton backBtn = new JButton("Back");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        add(backBtn, gbc);
        
        loginBtn.addActionListener(e -> authenticateUser());
        registerBtn.addActionListener(e -> openRegistration());
        backBtn.addActionListener(e -> {
            new Main().setVisible(true);
            dispose();
        });
    }
    
    private void authenticateUser() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }
        
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM users WHERE email = ? AND password = ? AND status = 'Approved'";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, email);
            pst.setString(2, password);
            
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                int userId = rs.getInt("user_id");
                String name = rs.getString("name");
                JOptionPane.showMessageDialog(this, "Welcome " + name + "!");
                new UserDashboard(userId, name).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials or account not approved!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }
    
    private void openRegistration() {
        new UserRegistration().setVisible(true);
        dispose();
    }
}