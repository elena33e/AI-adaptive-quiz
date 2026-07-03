package com.mycompany.adaptivetest.model;

import java.util.ArrayList;
import java.util.List;

public class Question {
    private int id;
    private String content;
    private double difficulty; // Parametrul Beta pentru IRT
    private String type; // "TF" (True/False), "SC" (Single Choice), "MC" (Multiple Choice)
    private List<Option> options;

    // Constructor standard
    public Question(int id, String content, double difficulty, String type) {
        this.id = id;
        this.content = content;
        this.difficulty = difficulty;
        this.type = type;
        this.options = new ArrayList<>();
    }

    // Metodă utilitară pentru a adăuga o opțiune rapid
    public void addOption(Option option) {
        this.options.add(option);
    }

    // Metodă pentru a obține textul răspunsului corect (pentru compatibilitate cu
    // codul vechi)
    // Atenție: La Multiple Choice (MC), această logică va trebui adaptată!
    public String getCorrectAnswerText() {
        for (Option opt : options) {
            if (opt.isCorrect()) {
                return opt.getText();
            }
        }
        return "";
    }

    // Getters și Setters
    public int getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public double getDifficulty() {
        return difficulty;
    }

    public String getType() {
        return type;
    }

    public List<Option> getOptions() {
        return options;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setDifficulty(double difficulty) {
        this.difficulty = difficulty;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setOptions(List<Option> options) {
        this.options = options;
    }
}