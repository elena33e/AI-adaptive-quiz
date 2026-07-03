# Adaptive Testing System

An intelligent, adaptive e-learning assessment platform designed to replace "one-size-fits-all" testing with a personalized, competency-based evaluation model[cite: 1]. The system dynamically adjusts question difficulty in real-time based on student performance using Item Response Theory (IRT) and provides pedagogical feedback via a local LLM[cite: 1].

##  Key Features

*   **Dynamic Difficulty Adjustment**: Implements the Rasch (1PL) model to estimate student ability ($\theta$) in real-time[cite: 1].
*   **IRT-Driven Psychometric Engine**: Uses the Newton-Raphson iterative algorithm for precise Maximum Likelihood Estimation (MLE) of latent student ability[cite: 1].
*   **AI-Enhanced Pedagogical Feedback**: Integrates a local **Gemma 3** model (via Ollama) to provide immediate, context-aware explanations when a student answers incorrectly[cite: 1].
*   **Real-time Streaming**: Utilizes Server-Sent Events (SSE) for progressive, low-latency feedback generation[cite: 1].
*   **Scalable Architecture**: Built on Jakarta EE using the MVC pattern and a decoupled Data Access Object (DAO) layer[cite: 1].

##  Tech Stack

*   **Backend**: Java, Jakarta EE, Spring-inspired architecture[cite: 1].
*   **Frontend**: JSP (JavaServer Pages), JSTL, CSS, HTML5[cite: 1].
*   **Database**: SQLite with **HikariCP** connection pooling for optimized performance[cite: 1].
*   **Intelligence**: Local AI inference via Ollama (Gemma 3)[cite: 1].
*   **Mathematics**: Psychometric algorithms implemented from scratch (Newton-Raphson, Fisher Information)[cite: 1].

##  Mathematical Foundation

The system's core reliability is derived from the **Item Response Theory (IRT)**[cite: 1].

*   **Probability Function**: Uses the Item Characteristic Curve (ICC):
    $$P(\theta, \beta) = \frac{1}{1 + e^{-(\theta - \beta)}}$$
*   **Estimation**: Converges on the student's ability ($\theta$) by iteratively calculating the First Derivative (Score Function) and Second Derivative (Fisher Information) using the Newton-Raphson method[cite: 1].

##  Installation & Setup

1.  **Requirements**: JDK 17+, Jakarta EE Server (e.g., GlassFish/Payara), and Ollama (for AI features)[cite: 1].
2.  **Database**: The system uses SQLite; the `DatabaseInitializer` class handles initial schema creation[cite: 1].
3.  **Configuration**: Ensure Ollama is running locally to allow the `AIService` to generate feedback[cite: 1].

---
*Developed as part of the "Medii Virtuale Multimodale Distribuite" Master's program at Ovidius University of Constanța[cite: 1].*
