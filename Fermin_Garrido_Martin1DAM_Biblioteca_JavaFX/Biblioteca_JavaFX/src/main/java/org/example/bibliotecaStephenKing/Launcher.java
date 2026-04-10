package org.example.bibliotecaStephenKing;

import javafx.application.Application;

/* ========================================================================================
 * GUÍA DE ESTUDIO: EL LAUNCHER
 * Este archivo es un "truco" técnico. JavaFX a veces da problemas si la clase principal
 * hereda de 'Application' directamente. Usamos esta clase limpia solo para llamar al MainApp.
 * ======================================================================================== */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}