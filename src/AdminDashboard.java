import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {
    private JTabbedPane tabbedPane;
    
    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        
        // Create tabs
        tabbedPane.addTab("Pending Accounts", createPendingAccountsPanel());
        tabbedPane.addTab("All Users", createAllUsersPanel());
        tabbedPane.addTab("Loan Requests", createLoanRequestsPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Add logout button at bottom
        JPanel bottomPanel = new JPanel();
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new Main().setVisible(true);
            dispose();
        });
        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createPendingAccountsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"User ID", "Name", "Email", "Balance", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");
        JButton refreshBtn = new JButton("Refresh");
        
        buttonPanel.add(approveBtn);
        buttonPanel.add(rejectBtn);
        buttonPanel.add(refreshBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Load pending accounts
        loadPendingAccounts(model);
        
        approveBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (Integer) model.getValueAt(selectedRow, 0);
                if (updateUserStatus(userId, "Approved")) {
                    JOptionPane.showMessageDialog(this, "User approved successfully!");
                    loadPendingAccounts(model);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a user!");
            }
        });
        
        rejectBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (Integer) model.getValueAt(selectedRow, 0);
                if (updateUserStatus(userId, "Rejected")) {
                    JOptionPane.showMessageDialog(this, "User rejected!");
                    loadPendingAccounts(model);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a user!");
            }
        });
        
        refreshBtn.addActionListener(e -> loadPendingAccounts(model));
        
        return panel;
    }
    
    private JPanel createAllUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"User ID", "Name", "Email", "Balance", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        buttonPanel.add(refreshBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Load all users
        loadAllUsers(model);
        
        refreshBtn.addActionListener(e -> loadAllUsers(model));
        
        return panel;
    }
    
    private JPanel createLoanRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Loan ID", "User ID", "User Name", "Amount", "Status", "Request Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton approveBtn = new JButton("Approve Loan");
        JButton rejectBtn = new JButton("Reject Loan");
        JButton refreshBtn = new JButton("Refresh");
        
        buttonPanel.add(approveBtn);
        buttonPanel.add(rejectBtn);
        buttonPanel.add(refreshBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Load loan requests
        loadLoanRequests(model);
        
        approveBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int loanId = (Integer) model.getValueAt(selectedRow, 0);
                String status = (String) model.getValueAt(selectedRow, 4);
                
                if (!"Pending".equals(status)) {
                    JOptionPane.showMessageDialog(this, "Only pending loans can be approved!");
                    return;
                }
                
                if (Loan.approveLoan(loanId)) {
                    JOptionPane.showMessageDialog(this, "Loan approved successfully!");
                    loadLoanRequests(model);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to approve loan!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a loan!");
            }
        });
        
        rejectBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int loanId = (Integer) model.getValueAt(selectedRow, 0);
                String status = (String) model.getValueAt(selectedRow, 4);
                
                if (!"Pending".equals(status)) {
                    JOptionPane.showMessageDialog(this, "Only pending loans can be rejected!");
                    return;
                }
                
                if (Loan.rejectLoan(loanId)) {
                    JOptionPane.showMessageDialog(this, "Loan rejected!");
                    loadLoanRequests(model);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to reject loan!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a loan!");
            }
        });
        
        refreshBtn.addActionListener(e -> loadLoanRequests(model));
        
        return panel;
    } 
   
    private void loadPendingAccounts(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM users WHERE status = 'Pending'";
            PreparedStatement pst = con.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    String.format("$%.2f", rs.getDouble("balance")),
                    rs.getString("status")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading pending accounts: " + e.getMessage());
        }
    }
    
    private void loadAllUsers(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM users ORDER BY user_id";
            PreparedStatement pst = con.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    String.format("$%.2f", rs.getDouble("balance")),
                    rs.getString("status")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading users: " + e.getMessage());
        }
    }
    
    private void loadLoanRequests(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT l.loan_id, l.user_id, u.name, l.amount, l.status, l.request_date " +
                          "FROM loans l JOIN users u ON l.user_id = u.user_id ORDER BY l.request_date DESC";
            PreparedStatement pst = con.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("loan_id"),
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    String.format("$%.2f", rs.getDouble("amount")),
                    rs.getString("status"),
                    rs.getTimestamp("request_date")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading loan requests: " + e.getMessage());
        }
    }
    
    private boolean updateUserStatus(int userId, String status) {
        try (Connection con = DBConnection.getConnection()) {
            String query = "UPDATE users SET status = ? WHERE user_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, status);
            pst.setInt(2, userId);
            
            int result = pst.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating user status: " + e.getMessage());
            return false;
        }
    }
}