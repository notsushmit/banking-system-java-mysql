import java.sql.*;
import javax.swing.JOptionPane;

public class Loan {
    
    public static boolean applyForLoan(int userId, double amount) {
        try (Connection con = DBConnection.getConnection()) {
            String query = "INSERT INTO loans (user_id, amount, status) VALUES (?, ?, 'Pending')";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, userId);
            pst.setDouble(2, amount);
            
            int result = pst.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static boolean approveLoan(int loanId) {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            
            // Get loan details
            String getLoan = "SELECT user_id, amount FROM loans WHERE loan_id = ? AND status = 'Pending'";
            PreparedStatement pstGet = con.prepareStatement(getLoan);
            pstGet.setInt(1, loanId);
            ResultSet rs = pstGet.executeQuery();
            
            if (rs.next()) {
                int userId = rs.getInt("user_id");
                double amount = rs.getDouble("amount");
                
                // Update loan status
                String updateLoan = "UPDATE loans SET status = 'Approved' WHERE loan_id = ?";
                PreparedStatement pstUpdate = con.prepareStatement(updateLoan);
                pstUpdate.setInt(1, loanId);
                pstUpdate.executeUpdate();
                
                // Add loan amount to user balance
                String updateBalance = "UPDATE users SET balance = balance + ? WHERE user_id = ?";
                PreparedStatement pstBalance = con.prepareStatement(updateBalance);
                pstBalance.setDouble(1, amount);
                pstBalance.setInt(2, userId);
                pstBalance.executeUpdate();
                
                // Record as deposit transaction
                String insertTxn = "INSERT INTO transactions (user_id, type, amount) VALUES (?, 'Deposit', ?)";
                PreparedStatement pstTxn = con.prepareStatement(insertTxn);
                pstTxn.setInt(1, userId);
                pstTxn.setDouble(2, amount);
                pstTxn.executeUpdate();
                
                con.commit();
                return true;
            }
            
            con.rollback();
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static boolean rejectLoan(int loanId) {
        try (Connection con = DBConnection.getConnection()) {
            String query = "UPDATE loans SET status = 'Rejected' WHERE loan_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, loanId);
            
            int result = pst.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}