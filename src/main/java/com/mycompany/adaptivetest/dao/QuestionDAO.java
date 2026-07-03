package com.mycompany.adaptivetest.dao;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author elena
 */

import com.mycompany.adaptivetest.model.Question;
import com.mycompany.adaptivetest.model.Option;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    public Question getNextAdaptiveQuestion(int quizId, double theta, List<Integer> excludedIds) {
        // Cea mai apropiată întrebare ca dificultate
        String excludeClause = "";
        if (excludedIds != null && !excludedIds.isEmpty()) {
            String ids = excludedIds.toString().replace("[", "").replace("]", "");
            excludeClause = " AND id NOT IN (" + ids + ")";
        }

        String sql = "SELECT * FROM questions WHERE quiz_id = ?" + excludeClause +
                " ORDER BY ABS(difficulty - ?) ASC LIMIT 1";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, quizId);
            pstmt.setDouble(2, theta);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Question q = new Question(
                            rs.getInt("id"),
                            rs.getString("content"),
                            rs.getDouble("difficulty"),
                            rs.getString("question_type"));

                    // Încărcăm opțiunile imediat ce am găsit întrebarea
                    q.setOptions(getOptionsForQuestion(q.getId(), conn));
                    return q;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private List<Option> getOptionsForQuestion(int questionId, Connection conn) throws SQLException {
        List<Option> options = new ArrayList<>();
        String sql = "SELECT * FROM question_options WHERE question_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, questionId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    options.add(new Option(
                            rs.getInt("id"),
                            rs.getString("option_text"),
                            rs.getBoolean("is_correct")));
                }
            }
        }
        return options;
    }
}