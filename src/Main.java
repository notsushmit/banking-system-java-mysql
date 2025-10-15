import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Main extends JFrame {
    
    public Main() {
        setTitle("Banking System - Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel titleLabel = new JLabel("Banking System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);
        
        JButton adminLoginBtn = new JButton("Admin Login");
        adminLoginBtn.setPreferredSize(new Dimension(150, 40));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(adminLoginBtn, gbc);
        
        JButton userLoginBtn = new JButton("User Login");
        userLoginBtn.setPreferredSize(new Dimension(150, 40));
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(userLoginBtn, gbc);
        
        JButton exitBtn = new JButton("Exit");
        exitBtn.setPreferredSize(new Dimension(100, 30));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        add(exitBtn, gbc);
        
        // Action listeners
        adminLoginBtn.addActionListener(e -> {
            new AdminLogin().setVisible(true);
            dispose();
        });
        
        userLoginBtn.addActionListener(e -> {
            new UserLogin().setVisible(true);
            dispose();
        });
        
        exitBtn.addActionListener(e -> System.exit(0));
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}