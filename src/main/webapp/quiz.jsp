<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ro">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Test Adaptiv - ${userState.quiz.title}</title>
        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>

        <div class="container quiz-container">
            <div class="quiz-card">

                <div class="header-info">
                    <span>Test: ${userState.quiz.title}</span>
                    <span>Întrebarea ${isReview ? userState.responses.size() : userState.responses.size() + 1}</span>
                    <span class="difficulty-badge">Dificultate: ${question.difficulty}</span>
                </div>

                <div class="progress-container">
                    <c:set var="progress" value="${(userState.responses.size() / userState.quiz.minQuestions) * 100}" />
                    <div class="progress-bar">
                        <div class="progress-fill" style="width: ${progress > 100 ? 100 : progress}%"></div>
                    </div>
                </div>

                <form action="quiz" method="${isReview ? 'GET' : 'POST'}">
                    <input type="hidden" name="questionId" value="${question.id}">

                    <h2 class="question-text">${question.content}</h2>

                    <div class="options-container ${isReview ? 'review-mode' : ''}">
                        <c:forEach var="opt" items="${question.options}">

                            <c:set var="isSelected" value="false" />
                            <c:if test="${not empty selectedIds}">
                                <c:forEach var="selIdStr" items="${selectedIds}">
                                    <c:if test="${selIdStr == opt.id}"><c:set var="isSelected" value="true" /></c:if>
                                </c:forEach>
                            </c:if>

                            <c:set var="cssClass" value="option-item" />
                            <c:if test="${isReview}">
                                <c:choose>
                                    <c:when test="${opt.correct}"><c:set var="cssClass" value="option-item option-correct" /></c:when>
                                    <c:when test="${isSelected && !opt.correct}"><c:set var="cssClass" value="option-item option-wrong" /></c:when>
                                </c:choose>
                            </c:if>

                            <div class="${cssClass}">
                                <label>
                                    <c:choose>
                                        <c:when test="${question.type == 'MC'}">
                                            <input type="checkbox" name="options" value="${opt.id}" ${isSelected ? 'checked' : ''}>
                                        </c:when>
                                        <c:otherwise>
                                            <input type="radio" name="options" value="${opt.id}" ${isSelected ? 'checked' : ''} ${isReview ? '' : 'required'}>
                                        </c:otherwise>
                                    </c:choose>
                                    ${opt.text}
                                </label>
                            </div>
                        </c:forEach>
                    </div>

                    <c:if test="${isReview && score == 0}">
                        <div class="ai-feedback">
                            <span class="ai-title">Sfat AI:</span>
                            <p id="ai-response-text" class="ai-text cursor-blink">Se generează explicația...</p>

                            <!-- Aici vor fi injectate cardurile de resurse de către script -->
                            <div id="ai-resources-container"></div>
                        </div>

                        <script>
                            document.addEventListener('DOMContentLoaded', function () {
                                const aiTextElement = document.getElementById('ai-response-text');
                                const nextBtn = document.getElementById('btn-next');
                                const resourcesContainer = document.getElementById('ai-resources-container');

                                nextBtn.classList.add('btn-disabled');
                                nextBtn.disabled = true;

                                const eventSource = new EventSource("${pageContext.request.contextPath}/ai-stream");

                                let isFirstWord = true;
                                let isParsingLinks = false;
                                let accumulatedBuffer = ""; // Buffer pentru tot ce vine

                                eventSource.onmessage = function (event) {
                                    if (event.data === "GATA!!") {
                                        eventSource.close();
                                        aiTextElement.classList.remove('cursor-blink');
                                        nextBtn.classList.remove('btn-disabled');
                                        nextBtn.disabled = false;
                                        return;
                                    }

                                    if (isFirstWord) {
                                        aiTextElement.innerHTML = "";
                                        isFirstWord = false;
                                    }

                                    // Curățăm chunk-ul de orice formatare JSON 
                                    let chunk = event.data
                                            .replace(/\\n/g, '\n') // Transformă literalul \n în newline real
                                            .replace(/\\"/g, '"')
                                            .replace(/\\u003c/g, '<')
                                            .replace(/\\u003e/g, '>');

                                    // Adăugăm chunk-ul în buffer-ul general
                                    accumulatedBuffer += chunk;

                                    // Verificare zona linkuri
                                    if (!isParsingLinks && accumulatedBuffer.includes("---LINKS---")) {
                                        isParsingLinks = true;


                                        let parts = accumulatedBuffer.split("---LINKS---");
                                        aiTextElement.innerHTML = parts[0].trim().replace(/\n/g, '<br>');

                                        // Păstrăm restul pentru procesarea link-urilor
                                        accumulatedBuffer = parts[1] || "";
                                    }

                                    if (!isParsingLinks) {
                                        // Randare progresivă pentru explicație
                                        aiTextElement.innerHTML = accumulatedBuffer.replace(/\n/g, '<br>');
                                    } else {
                                        // Randare pentru link-uri: procesăm linii complete din buffer
                                        if (accumulatedBuffer.includes('\n')) {
                                            let lines = accumulatedBuffer.split('\n');
                                            // Randăm liniile complete
                                            for (let i = 0; i < lines.length - 1; i++) {
                                                processLinkLine(lines[i]);
                                            }
                                            // Păstrăm ultima linie (poate fi incompletă) în buffer
                                            accumulatedBuffer = lines[lines.length - 1];
                                        }
                                    }
                                };

                                function processLinkLine(line) {
                                    let cleanLine = line.trim();
                                    if (cleanLine.includes('|')) {
                                        let [title, url] = cleanLine.split('|').map(s => s.trim());

                                        // Verificăm dacă acest card există deja
                                        let existingLinks = Array.from(resourcesContainer.querySelectorAll('a')).map(a => a.href);
                                        if (url.startsWith('http') && !existingLinks.includes(url)) {
                                            const card = document.createElement('div');
                                            card.className = 'resource-card';

                                            // ADAUGĂM onclick="event.stopPropagation();" pentru a opri trimiterea formularului
                                            card.innerHTML = '<a href="' + url + '" target="_blank" onclick="event.stopPropagation();">📖 ' + title + '</a>';

                                            resourcesContainer.appendChild(card);
                                        }
                                    }
                                }

                                eventSource.onerror = function (err) {
                                    eventSource.close();
                                    aiTextElement.classList.remove('cursor-blink');
                                    nextBtn.disabled = false;
                                };
                            });
                        </script>
                    </c:if>

                    <div style="margin-top: 30px;">
                        <c:choose>
                            <c:when test="${isReview}">
                                <button type="submit" id="btn-next" class="btn-start btn-next">Pasul următor ➔</button>
                            </c:when>
                            <c:otherwise>
                                <button type="submit" class="btn-start">Confirmă Răspunsul</button>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </form>
            </div>
        </div>

    </body>
</html>