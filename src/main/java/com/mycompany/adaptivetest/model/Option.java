/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.adaptivetest.model;


public class Option {
    private int id;
    private String text;
    private boolean correct;

    // Constructor pentru obiecte noi (fără ID, util la inserare)
    public Option(String text, boolean correct) {
        this.text = text;
        this.correct = correct;
    }

    // Constructor complet (folosit de DAO când citește din DB)
    public Option(int id, String text, boolean correct) {
        this.id = id;
        this.text = text;
        this.correct = correct;
    }

    // Getters
    public int getId() { return id; }
    public String getText() { return text; }
    public boolean isCorrect() { return correct; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setText(String text) { this.text = text; }
    public void setCorrect(boolean correct) { this.correct = correct; }
}
