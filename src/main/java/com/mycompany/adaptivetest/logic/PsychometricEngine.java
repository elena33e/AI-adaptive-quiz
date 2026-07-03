package com.mycompany.adaptivetest.logic;

import java.util.List;

public class PsychometricEngine {

    
     //Calculează probabilitatea ca un utilizator cu abilitatea theta 
     //să răspundă corect la o întrebare cu dificultatea beta.
    public double calculateProbability(double theta, double beta) {
        return 1.0 / (1.0 + Math.exp(-(theta - beta)));
    }

    
     //Estimează noul nivel de abilitate folosind metoda Newton-Raphson
    public double updateTheta(double currentTheta, List<Double> difficulties, List<Integer> responses) {
        //  Verificări de siguranță
        if (difficulties == null || difficulties.isEmpty() || responses == null || responses.isEmpty()) {
            return currentTheta;
        }

        // MLE necesită varianță  Verificăm dacă avem doar răspunsuri corecte sau doar greșite
        boolean allCorrect = true;
        boolean allIncorrect = true;
        
        for (int r : responses) {
            if (r == 1) allIncorrect = false;
            if (r == 0) allCorrect = false;
        }

        // Dacă nu avem varianță, aplicăm o ajustare liniară constantă
        if (allCorrect) {
            return Math.min(4.0, currentTheta + 0.5);
        }
        if (allIncorrect) {
            return Math.max(-4.0, currentTheta - 0.5);
        }

        // Aplicam Newton-Raphson
        double theta = currentTheta;
        
        for (int i = 0; i < 20; i++) {
            double firstDerivative = 0; // Funcția Score
            double secondDerivative = 0; // Informația Fisher

            for (int j = 0; j < difficulties.size(); j++) {
                double p = calculateProbability(theta, difficulties.get(j));
                double q = 1.0 - p;
                
                int u = responses.get(j); 

                firstDerivative += (u - p);
                secondDerivative += (p * q); 
            }

            // Prevenirea impartirea la zero 
            if (Math.abs(secondDerivative) < 0.01) break;

            // Calculul ajustării
            double delta = firstDerivative / secondDerivative;
            
            // Limităm saltul la maximum 1 logit per iterație 
            delta = Math.max(-1.0, Math.min(1.0, delta));
            
            theta += delta;

            // Convergență atinsă
            if (Math.abs(delta) < 0.001) break;
        }

        return Math.max(-4.0, Math.min(4.0, theta));
    }
}