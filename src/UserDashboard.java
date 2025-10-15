import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class UserDashboard extends JFrame {
    private int userId;
    private String userName;
    private JLabel balanceLabel;
    
    public UserDashboard(int userId, String userName) {
        this.userId = userId;
        this.userName = userName;
        
        setTitle("User Dashboard - " + userName);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel welcomeLabel = new JLabel("Welcome, " + userName);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(welcomeLabel, gbc);
        
        balanceLabel = new JLabel("Balance: $0.00");
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        add(balanceLabel, gbc);
        
        JButton depositBtn = new JButton("Deposit");
        depositBtn.setPreferredSize(new Dimension(120, 40));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        add(depositBtn, gbc);
        
        JButton withdrawBtn = new JButton("Withdraw");
        withdrawBtn.setPreferredSize(new Dimension(120, 40));
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(withdrawBtn, gbc);
        
        JButton balanceBtn = new JButton("Check Balance");
        balanceBtn.setPreferredSize(new Dimension(120, 40));
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(balanceBtn, gbc);
        
        JButton loanBtn = new JButton("Apply for Loan");
        loanBtn.setPreferredSize(new Dimension(120, 40));
        gbc.gridx = 1;
        gbc.gridy = 3;
        add(loanBtn, gbc);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(100, 30));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        add(logoutBtn, gbc);
        
        // Action listeners
        depositBtn.addActionListener(e -> performDeposit());
        withdrawBtn.addActionListener(e -> performWithdraw());
        balanceBtn.addActionListener(e -> checkBalance());
        loanBtn.addActionListener(e -> applyForLoan());
        logoutBtn.addActionListener(e -> {
            new Main().setVisible(true);
            dispose();
        });
        
        // Load initial balance
        checkBalance();
    }
    
    private void performDeposit() {
        String amountStr = JOptionPane.showInputDialog(this, "Enter deposit amount:");
        if (amountStr != null && !amountStr.isEmpty()) {
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive!");
                    return;
                }
                
                Transaction.performTransaction(userId, "Deposit", amount);
                JOptionPane.showMessageDialog(this, "Deposit successful!");
                checkBalance();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount!");
            }
        }
    }
    
    private void performWithdraw() {
        String amountStr = JOptionPane.showInputDialog(this, "Enter withdrawal amount:");
        if (amountStr != null && !amountStr.isEmpty()) {
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive!");
                    return;
                }
                
                // Check if sufficient balance
                double currentBalance = getCurrentBalance();
                if (amount > currentBalance) {
                    JOptionPane.showMessageDialog(this, "Insufficient balance!");
                    return;
                }
                
                Transaction.performTransaction(userId, "Withdraw", amount);
                JOptionPane.showMessageDialog(this, "Withdrawal successful!");
                checkBalance();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount!");
            }
        }
    }
    
    private void checkBalance() {
        double balance = getCurrentBalance();
        balanceLabel.setText(String.format("Balance: $%.2f", balance));
    }
    
    private double getCurrentBalance() {
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT balance FROM users WHERE user_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, userId);
            
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getDouble("balance");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching balance: " + e.getMessage());
        }
        return 0.0;
    }
    
    private void applyForLoan() {
        String amountStr = JOptionPane.showInputDialog(this, "Enter loan amount:");
        if (amountStr != null && !amountStr.isEmpty()) {
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Loan amount must be positive!");
                    return;
                }
                
                Loan.applyForLoan(userId, amount);
                JOptionPane.showMessageDialog(this, "Loan application submitted! Please wait for admin approval.");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount!");
            }
        }
    }
}