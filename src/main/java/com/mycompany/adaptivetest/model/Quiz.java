/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.adaptivetest.model;

/**
 *
 * @author elena
 */

public class Quiz {
    private int id;
    private String title;
    private String subject;
    private int minQuestions;
    private double maxThetaError; // Criteriu de oprire IRT (opțional)

    // Constructorul folosit de QuizDAO
    public Quiz(int id, String title, String subject, int minQuestions) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.minQuestions = minQuestions;
        this.maxThetaError = 0.3; // Valoare default pentru precizie
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public int getMinQuestions() {
        return minQuestions;
    }

    public double getMaxThetaError() {
        return maxThetaError;
    }

    // Setters (utile dacă vrei să modifici obiectul în memorie)
    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setMinQuestions(int minQuestions) {
        this.minQuestions = minQuestions;
    }

    public void setMaxThetaError(double maxThetaError) {
        this.maxThetaError = maxThetaError;
    }
}
