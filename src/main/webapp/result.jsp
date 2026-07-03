<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ro">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rezultat Final - ${userState.quiz.title}</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

    <div class="container result-container">
        <div class="quiz-card" style="text-align: center;">
            <h2 style="font-size: 2.2em; margin-bottom: 10px;">Evaluare Finalizată</h2>
            <p class="subtitle">Ai terminat testul <strong>${userState.quiz.title}</strong>.</p>

            <div class="grade-circle">
                <span class="grade-value">
                    <fmt:formatNumber value="${finalGrade}" maxFractionDigits="1" minFractionDigits="0"/>
                </span>
                <span class="grade-label">Notă Finală</span>
            </div>

            <div class="feedback-box ${feedbackCssClass}">
                <strong style="display: block; font-size: 1.2em; margin-bottom: 5px;">${feedbackTitle}</strong>
                ${feedbackMessage}
            </div>

            <div class="stats-grid-result">
                <div class="stat-box">
                    <span class="stat-num">${userState.responses.size()}</span>
                    <span class="stat-text">Întrebări</span>
                </div>
                <div class="stat-box">
                    <span class="stat-num" style="color: var(--rose-red);">${correctAnswers}</span>
                    <span class="stat-text">Corecte</span>
                </div>
                <div class="stat-box">
                    <span class="stat-num">${accuracy}%</span>
                    <span class="stat-text">Acuratețe</span>
                </div>
            </div>

            <div class="irt-explanation-container">
                <details>
                    <summary>Cum a fost calculată nota ta? (Detalii Tehnice IRT)</summary>
                    <div style="margin-top: 20px; font-size: 0.95em;">
                        <p>Acest test este <strong>Adaptiv</strong>. Scorul tău se bazează pe dificultatea întrebărilor la care ai răspuns corect, nu doar pe numărul lor.</p>
                        
                        <p>Nivelul tău de abilitate estimat (Scorul &theta;): 
                           <strong style="color: var(--peach-tan);"><fmt:formatNumber value="${userState.currentTheta}" maxFractionDigits="3"/></strong>
                        </p>

                        <div class="formula-box">
                            Nota = MAX(1, MIN(10, 6.0 + (&theta; * 1.33)))
                        </div>
                        
                        <p style="font-size: 0.85em; opacity: 0.8;">
                            Nota pleacă de la un punct de referință (6.0) și urcă sau coboară în funcție de performanța ta față de dificultatea medie.
                        </p>
                    </div>
                </details>
            </div>

            <a href="home" class="btn-start" style="text-decoration: none;">Întoarce-te la Meniu</a>
        </div>
    </div>

</body>
</html>