/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.adaptivetest.dao;
import java.sql.*;

/**
 *
 * @author elena
 */


public class ResponseDAO {
    public void logResponse(int userId, int questionId, int quizId, int isCorrect, double thetaSnapshot) {
        String sql = "INSERT INTO user_responses (user_id, question_id, quiz_id, is_correct, theta_estimate) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, questionId);
            pstmt.setInt(3, quizId);
            pstmt.setBoolean(4, isCorrect == 1);
            pstmt.setDouble(5, thetaSnapshot);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
