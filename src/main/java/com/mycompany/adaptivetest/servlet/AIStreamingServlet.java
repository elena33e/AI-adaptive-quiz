package com.mycompany.adaptivetest.servlet;

import com.mycompany.adaptivetest.logic.AIService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "AIStreamingServlet", urlPatterns = { "/ai-stream" })
public class AIStreamingServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) {

        response.setContentType("text/event-stream"); //spunem browserului ca servletul va trimite un flux de date
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");
        

        try (PrintWriter out = response.getWriter()) {
            HttpSession session = request.getSession();
            
            String subject = (String) session.getAttribute("aiPrompt_subject");
            String question = (String) session.getAttribute("aiPrompt_question");
            String userAnswer = (String) session.getAttribute("aiPrompt_userAnswer");
            String correctAnswer = (String) session.getAttribute("aiPrompt_correctAnswer");

            if (question == null)
                return;

            // Clean
            session.removeAttribute("aiPrompt_question");
            session.removeAttribute("aiPrompt_userAnswer");
            session.removeAttribute("aiPrompt_correctAnswer");

            AIService aiService = new AIService();

            try (InputStream aiStream = aiService.getExplanationStream(subject, question, userAnswer, correctAnswer);
                    BufferedReader br = new BufferedReader(new InputStreamReader(aiStream, StandardCharsets.UTF_8))) {

                String line;
                // Citim pe măsură ce Ollama generează cuvintele
                while ((line = br.readLine()) != null) {
                    if (line.contains("\"response\":")) {
                        // Extragere simplă pentru a nu re-parsa tot JSON-ul pe fiecare token mic
                        String chunk = line.split("\"response\":\"")[1].split("\"")[0];
                        out.print("data: " + chunk + "\n\n");
                        out.flush();
                    }
                }
            }

            out.print("data: GATA!!\n\n");
            out.flush();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}