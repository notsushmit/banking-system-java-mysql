import java.sql.*;
import javax.swing.JOptionPane;

public class Transaction {
    
    public static boolean performTransaction(int userId, String type, double amount) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false); // Start transaction
            
            // Insert transaction record
            String insertTxn = "INSERT INTO transactions (user_id, type, amount) VALUES (?, ?, ?)";
            PreparedStatement pstTxn = con.prepareStatement(insertTxn);
            pstTxn.setInt(1, userId);
            pstTxn.setString(2, type);
            pstTxn.setDouble(3, amount);
            pstTxn.executeUpdate();
            
            // Update user balance
            String updateBalance;
            if (type.equals("Deposit")) {
                updateBalance = "UPDATE users SET balance = balance + ? WHERE user_id = ?";
            } else {
                updateBalance = "UPDATE users SET balance = balance - ? WHERE user_id = ?";
            }
            
            PreparedStatement pstBalance = con.prepareStatement(updateBalance);
            pstBalance.setDouble(1, amount);
            pstBalance.setInt(2, userId);
            pstBalance.executeUpdate();
            
            con.commit(); // Commit transaction
            return true;
            
        } catch (SQLException e) {
            try {
                if (con != null) {
                    con.rollback(); // Rollback on error
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (con != null) {
                    con.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}