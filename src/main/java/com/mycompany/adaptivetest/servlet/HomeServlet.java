/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.adaptivetest.servlet;
import com.mycompany.adaptivetest.dao.QuizDAO;
import com.mycompany.adaptivetest.model.Quiz;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import jakarta.servlet.http.HttpSession;
/**
 *
 * @author elena
 */
@WebServlet(name = "HomeServlet", urlPatterns = {"/home", ""})
public class HomeServlet extends HttpServlet {
    private final QuizDAO quizDAO = new QuizDAO();

    @Override
protected void doGet(HttpServletRequest request, HttpServletResponse response) 
        throws ServletException, IOException {
    
    HttpSession session = request.getSession();
    session.removeAttribute("userState");
    session.removeAttribute("currentQuestion");
    session.removeAttribute("aiFeedback");
    
    List<Quiz> quizzes = quizDAO.getAllQuizzes();
    request.setAttribute("quizzes", quizzes);
    request.getRequestDispatcher("index.jsp").forward(request, response);
}
}
