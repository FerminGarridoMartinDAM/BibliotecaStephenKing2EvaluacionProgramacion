package org.example.bibliotecaStephenKing;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/* ========================================================================================
 * GUÍA DE ESTUDIO: MAIN APP
 * Aquí es donde cargamos tu diseño de SceneBuilder (.fxml) y lo metemos en la ventana.
 * ======================================================================================== */
public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Buscamos el archivo visual que has diseñado
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("biblioteca-view.fxml"));

        // Creamos la escena dándole un tamaño inicial por defecto
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);

        // Configuramos la ventana y la mostramos
        stage.setTitle("Biblioteca Stephen King");
        stage.setScene(scene);
        stage.show();
    }
}