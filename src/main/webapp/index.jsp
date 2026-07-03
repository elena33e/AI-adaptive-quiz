<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ro">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Platformă Testare Adaptivă - Acasă</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
    
</head>
<body>

    <div class="container">
        <div class="welcome-section">
            <h1>Sistem de evaluare adaptiva</h1>
            <p>Alege o materie din lista de mai jos pentru a începe testul.</p>
        </div>

        <div class="quiz-grid">
            <c:choose>
                <c:when test="${not empty quizzes}">
                    <c:forEach var="q" items="${quizzes}">
                        <div class="quiz-card">
                            <span class="subject-tag">${q.subject}</span>
                            <h3>${q.title}</h3>
                            <p>Sistemul va ajusta întrebările în timp real bazat pe nivelul tău de pregătire.</p>
                            
                            <form action="quiz" method="GET">
                                <input type="hidden" name="quizId" value="${q.id}">
                                <button type="submit" class="btn-start">Începe Testul ➔</button>
                            </form>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <div class="no-quizzes">
                        <p>Momentan nu există teste disponibile în baza de date.</p>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

</body>
</html>