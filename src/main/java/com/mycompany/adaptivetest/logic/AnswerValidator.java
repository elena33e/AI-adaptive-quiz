/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.adaptivetest.logic;

import com.mycompany.adaptivetest.model.Option;
import com.mycompany.adaptivetest.model.Question;

public class AnswerValidator {

    
    //Logica validare intrebari SC
    public int validateSingleChoice(Question q, String selectedId) {
        if (selectedId == null || selectedId.trim().isEmpty()) {
            return 0;
        }
        int id = Integer.parseInt(selectedId);
        return q.getOptions().stream()
                .anyMatch(o -> o.getId() == id && o.isCorrect()) ? 1 : 0;
    }

    //Logica validare intrebare MC
    public int validateMultipleChoice(Question q, String[] selectedIds) {
        if (selectedIds == null || selectedIds.length == 0) {
            return 0; 
        }

        long actualCorrectCount = q.getOptions().stream()
                .filter(Option::isCorrect)
                .count();

        // Dacă numărul de bifări nu corespunde cu numărul real de variante corecte
        if (selectedIds.length != actualCorrectCount) {
            return 0;
        }

        // Verificăm ca fiecare ID selectat să fie într-adevăr unul corect
        for (String idStr : selectedIds) {
            int selectedId = Integer.parseInt(idStr);
            boolean isCorrect = q.getOptions().stream()
                    .anyMatch(o -> o.getId() == selectedId && o.isCorrect());
            
            if (!isCorrect) {
                return 0; 
            }
        }

        return 1;
    }

    
    //Verifică dacă structura întrebării permite mai multe răspunsuri corecte.
    
    public boolean hasMultipleCorrectOptions(Question q) {
        return q.getOptions().stream()
                .filter(Option::isCorrect)
                .count() > 1;
    }
}
