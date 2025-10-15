import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class UserRegistration extends JFrame {
    private JTextField nameField, emailField;
    private JPasswordField passwordField;
    private JTextField depositField;
    
    public UserRegistration() {
        setTitle("User Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel titleLabel = new JLabel("User Registration");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);
        
        JLabel nameLabel = new JLabel("Full Name:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(nameLabel, gbc);
        
        nameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(nameField, gbc);
        
        JLabel emailLabel = new JLabel("Email:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(emailLabel, gbc);
        
        emailField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(emailField, gbc);
        
        JLabel passwordLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(passwordLabel, gbc);
        
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        gbc.gridy = 3;
        add(passwordField, gbc);
        
        JLabel depositLabel = new JLabel("Initial Deposit:");
        gbc.gridx = 0;
        gbc.gridy = 4;
        add(depositLabel, gbc);
        
        depositField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 4;
        add(depositField, gbc);
        
        JButton registerBtn = new JButton("Register");
        gbc.gridx = 0;
        gbc.gridy = 5;
        add(registerBtn, gbc);
        
        JButton backBtn = new JButton("Back");
        gbc.gridx = 1;
        gbc.gridy = 5;
        add(backBtn, gbc);
        
        registerBtn.addActionListener(e -> registerUser());
        backBtn.addActionListener(e -> {
            new UserLogin().setVisible(true);
            dispose();
        });
    }
    
    private void registerUser() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        String depositStr = depositField.getText();
        
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || depositStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }
        
        try {
            double deposit = Double.parseDouble(depositStr);
            if (deposit < 0) {
                JOptionPane.showMessageDialog(this, "Initial deposit must be positive!");
                return;
            }
            
            try (Connection con = DBConnection.getConnection()) {
                String query = "INSERT INTO users (name, email, password, balance, status) VALUES (?, ?, ?, ?, 'Pending')";
                PreparedStatement pst = con.prepareStatement(query);
                pst.setString(1, name);
                pst.setString(2, email);
                pst.setString(3, password);
                pst.setDouble(4, deposit);
                
                int result = pst.executeUpdate();
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "Registration successful! Please wait for admin approval.");
                    new UserLogin().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Registration failed!");
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid deposit amount!");
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this, "Email already exists!");
            } else {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            }
        }
    }
}