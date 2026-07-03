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

public class UserDAO {
    public void updateFinalAbility(int userId, double finalTheta) {
        String sql = "UPDATE users SET current_theta = ? WHERE id = ?";
        // Folosim DBUtil.getConnection() în loc de DriverManager direct
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, finalTheta);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}