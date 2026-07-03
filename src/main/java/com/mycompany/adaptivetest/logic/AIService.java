package com.mycompany.adaptivetest.logic;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class AIService {

    private final Gson gson = new Gson();
    private String aiEndpoint;
    private String modelName;
    private int timeout;

    public AIService() {
        loadConfiguration();
    }

    private void loadConfiguration() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            if (input != null) {
                prop.load(input);

                this.aiEndpoint = prop.getProperty("ai.local.endpoint").replace("localhost", "127.0.0.1");
                this.modelName = prop.getProperty("ai.local.model.name");
                this.timeout = Integer.parseInt(prop.getProperty("ai.local.timeout.seconds", "30")) * 1000;
            }
        } catch (Exception e) {

            this.aiEndpoint = "http://127.0.0.1:11434/api/generate";
            this.modelName = "llama3.1";
            this.timeout = 30000;
        }
    }

    // Metodă pentru streaming asincron
    public InputStream getExplanationStream(String subject, String question, String userAnswer, String correctAnswer)
            throws Exception {
        String prompt = String.format(
                "CONTEXT: Ești un examinator universitar drastic în domeniul '%s'. " +
                        "Întrebare: '%s'. " +
                        "Răspuns student: '%s'. " +
                        "Răspuns corect: '%s'. " +
                        "\n\nSARCINĂ:\n" +
                        "1. Explică scurt (max 2 propoziții) de ce studentul a greșit. Adreseaza-te la perosna a 2a singular (ex.: Ai raspuns incorect ...).\n" +
                        "2. La final, adaugă o secțiune marcată fix așa: '---LINKS---'.\n" +
                        "3. Sub acest marcaj, pune 2 resurse reale în formatul: Titlu Resursă | URL\n" +
                        "Exemplu:\n" +
                        "Interfețe Java | https://oracle.com/java",
                subject, subject, question, userAnswer, correctAnswer);

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", modelName);
        requestBody.addProperty("prompt", prompt);
        requestBody.addProperty("stream", true);
        requestBody.addProperty("keep_alive", "10m");
        

        JsonObject options = new JsonObject();
        options.addProperty("num_predict", 250);
        options.addProperty("temperature", 0.3);
        requestBody.add("options", options);

        URL url = new URL(aiEndpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(timeout);
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(gson.toJson(requestBody).getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();
        if (responseCode == 200) {
            // Returnăm streamul
            return conn.getInputStream();
        } else {
            throw new IOException("Eroare server AI: " + responseCode);
        }
    }
}