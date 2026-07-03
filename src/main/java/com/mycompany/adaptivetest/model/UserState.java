/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.adaptivetest.model;

/**
 *
 * @author elena
 */

import java.util.ArrayList;
import java.util.List;

public class UserState {
    private Quiz quiz; // Testul curent
    private double currentTheta = 0.0; 
    private List<Double> administeredDifficulties = new ArrayList<>();
    private List<Integer> responses = new ArrayList<>(); 
    private List<Integer> answeredQuestionIds = new ArrayList<>();

    public UserState(Quiz quiz) {
        this.quiz = quiz;
    }

    public void addResponse(double difficulty, int response, int questionId) {
        administeredDifficulties.add(difficulty);
        responses.add(response);
        answeredQuestionIds.add(questionId);
    }

    // Getters
    public Quiz getQuiz() { return quiz; }
    public double getCurrentTheta() { return currentTheta; }
    public void setCurrentTheta(double currentTheta) { this.currentTheta = currentTheta; }
    public List<Double> getAdministeredDifficulties() { return administeredDifficulties; }
    public List<Integer> getResponses() { return responses; }
    public List<Integer> getAnsweredQuestionIds() { return answeredQuestionIds; }
}
