package com.mycompany.adaptivetest.dao;

import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {
    public static void main(String[] args) {
        String[] queries = {
                "CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT, current_theta REAL DEFAULT 0.0)",

                "CREATE TABLE IF NOT EXISTS quizzes (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, subject TEXT, min_questions INTEGER)",

                "CREATE TABLE IF NOT EXISTS questions (id INTEGER PRIMARY KEY AUTOINCREMENT, quiz_id INTEGER, content TEXT, difficulty REAL, question_type TEXT, FOREIGN KEY(quiz_id) REFERENCES quizzes(id))",

                "CREATE TABLE IF NOT EXISTS question_options (id INTEGER PRIMARY KEY AUTOINCREMENT, question_id INTEGER, option_text TEXT, is_correct INTEGER, FOREIGN KEY(question_id) REFERENCES questions(id))",

                "CREATE TABLE IF NOT EXISTS user_responses (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, question_id INTEGER, quiz_id INTEGER, is_correct INTEGER, theta_estimate REAL)"
        };

        try (Connection conn = DBUtil.getConnection(); Statement stmt = conn.createStatement()) {
            for (String sql : queries) {
                stmt.execute(sql);
            }
            System.out.println("Baza de date SQLite a fost creată cu succes!");

            // Inserăm un test de probă
            stmt.execute(
                    "INSERT INTO quizzes (title, subject, min_questions) VALUES ('Test Adaptiv Informatica', 'Java', 5)");
            System.out.println("Date de test inserate!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}