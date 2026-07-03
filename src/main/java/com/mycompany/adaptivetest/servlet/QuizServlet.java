package com.mycompany.adaptivetest.servlet;

import com.mycompany.adaptivetest.dao.QuestionDAO;
import com.mycompany.adaptivetest.dao.QuizDAO;
import com.mycompany.adaptivetest.dao.ResponseDAO;
import com.mycompany.adaptivetest.logic.AnswerValidator;
import com.mycompany.adaptivetest.logic.PsychometricEngine;
import com.mycompany.adaptivetest.model.Question;
import com.mycompany.adaptivetest.model.Quiz;
import com.mycompany.adaptivetest.model.UserState;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Collections;

@WebServlet(name = "QuizServlet", urlPatterns = { "/quiz" })
public class QuizServlet extends HttpServlet {

    // Instantiere dependinte
    private final QuizDAO quizDAO = new QuizDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final ResponseDAO responseDAO = new ResponseDAO();
    private final PsychometricEngine engine = new PsychometricEngine();
    private final AnswerValidator validator = new AnswerValidator();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        String quizIdParam = request.getParameter("quizId");

        // Preluăm user statul actual
        UserState userState = (UserState) session.getAttribute("userState");

        // In caz de restart quiz: dacă avem quizId în URL, forțăm crearea unei stări noi
        if (quizIdParam != null) {
            try {
                int quizId = Integer.parseInt(quizIdParam);
                Quiz currentQuiz = quizDAO.getQuizById(quizId);

                if (currentQuiz != null) {
                    // Generare new state 
                    userState = new UserState(currentQuiz);
                    session.setAttribute("userState", userState);

                    // Curățăm întrebarea curentă veche 
                    session.removeAttribute("currentQuestion");
                }
            } catch (NumberFormatException e) {
                response.sendRedirect("home");
                return;
            }
        }

        if (userState == null) {
            response.sendRedirect("home");
            return;
        }

        if (userState.getResponses().size() >= userState.getQuiz().getMinQuestions()) {
            finishQuiz(request, response, userState);
            return;
        }

        // Algoritmul de preluare adaptiva a urmatoarei intrebari
        Question nextQ = questionDAO.getNextAdaptiveQuestion(
                userState.getQuiz().getId(),
                userState.getCurrentTheta(),
                userState.getAnsweredQuestionIds());

        // AFIȘARE SAU FINALIZARE FORȚATĂ
        if (nextQ != null) {
            // Shuffle optiuni
            Collections.shuffle(nextQ.getOptions());

            // Salvare întrebare in sesiune
            session.setAttribute("currentQuestion", nextQ);

            // Trimitem obiectul către JSP
            request.setAttribute("question", nextQ);
            request.getRequestDispatcher("quiz.jsp").forward(request, response);
        } else {
            
            finishQuiz(request, response, userState);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        UserState userState = (UserState) session.getAttribute("userState");
        Question currentQuestion = (Question) session.getAttribute("currentQuestion");

        if (userState == null || currentQuestion == null) {
            response.sendRedirect("home");
            return;
        }

        // Preluarea datelor din formular
        String[] selectedIds = request.getParameterValues("options");
        int score = 0;
        String userAnswerText = "Niciun răspuns selectat";

        // Validare raspunsuri
        if (selectedIds != null && selectedIds.length > 0) {

            if (selectedIds.length > 1 || validator.hasMultipleCorrectOptions(currentQuestion)) {
                score = validator.validateMultipleChoice(currentQuestion, selectedIds);
            } else {
                score = validator.validateSingleChoice(currentQuestion, selectedIds[0]);
            }

            // Construim textul pt AI
            StringBuilder answersBuilder = new StringBuilder();
            for (String idStr : selectedIds) {
                int id = Integer.parseInt(idStr);
                currentQuestion.getOptions().stream()
                        .filter(o -> o.getId() == id)
                        .findFirst()
                        .ifPresent(o -> answersBuilder.append(o.getText()).append(" | "));
            }
            userAnswerText = answersBuilder.toString();
        }

        // Pregătirea datelor pentru ai
        if (score == 0) {
            session.setAttribute("aiPrompt_subject", userState.getQuiz().getSubject());
            session.setAttribute("aiPrompt_question", currentQuestion.getContent());
            session.setAttribute("aiPrompt_userAnswer", userAnswerText);
            session.setAttribute("aiPrompt_correctAnswer", currentQuestion.getCorrectAnswerText());
        }

        // Salvare istoric + actualizare algoritm IRT
        responseDAO.logResponse(1, currentQuestion.getId(), userState.getQuiz().getId(), score,
                userState.getCurrentTheta());
        userState.addResponse(currentQuestion.getDifficulty(), score, currentQuestion.getId());

        double newTheta = engine.updateTheta(
                userState.getCurrentTheta(),
                userState.getAdministeredDifficulties(),
                userState.getResponses());
        userState.setCurrentTheta(newTheta);

        // Setarea stării de "Review" pentru JSP
        request.setAttribute("isReview", true);
        request.setAttribute("score", score);
        request.setAttribute("selectedIds", selectedIds); 
        request.setAttribute("question", currentQuestion);

        request.getRequestDispatcher("quiz.jsp").forward(request, response);
    }

    // Utilitare

    private void finishQuiz(HttpServletRequest request, HttpServletResponse response, UserState userState)
            throws ServletException, IOException {

        double theta = userState.getCurrentTheta();

        // Conversia de la Theta la nota standard
        double rawGrade = 6.0 + (theta * 1.33);
        double finalGrade = Math.max(1.0, Math.min(10.0, rawGrade));

        // Clasificarea vizuală
        String feedbackTitle;
        String feedbackMessage;
        String feedbackCssClass;

        if (finalGrade >= 8.5) {
            feedbackTitle = "Nivel Avansat";
            feedbackMessage = "Stăpânești bine conceptele și te descurci la întrebările cu grad ridicat de dificultate.";
            feedbackCssClass = "status-advanced";
        } else if (finalGrade >= 5.0) {
            feedbackTitle = "Nivel Intermediar";
            feedbackMessage = "Ai o bază solidă de cunoștințe. Continuă să exersezi pentru a aprofunda conceptele complexe.";
            feedbackCssClass = "status-intermediate";
        } else {
            feedbackTitle = "Nivel Începător";
            feedbackMessage = "Mai ai nevoie de studiu la conceptele de bază. Folosește explicațiile AI pentru a învăța din greșeli.";
            feedbackCssClass = "status-beginner";
        }

        // Statistici
        long correctAnswers = userState.getResponses().stream().filter(r -> r == 1).count();
        int totalQuestions = userState.getResponses().size();
        double accuracy = totalQuestions > 0 ? ((double) correctAnswers / totalQuestions) * 100 : 0;

        // Trimiterea către Result View
        request.setAttribute("finalGrade", finalGrade);
        request.setAttribute("feedbackTitle", feedbackTitle);
        request.setAttribute("feedbackMessage", feedbackMessage);
        request.setAttribute("feedbackCssClass", feedbackCssClass);
        request.setAttribute("correctAnswers", correctAnswers);
        request.setAttribute("accuracy", Math.round(accuracy));

        request.getRequestDispatcher("result.jsp").forward(request, response);
    }
}