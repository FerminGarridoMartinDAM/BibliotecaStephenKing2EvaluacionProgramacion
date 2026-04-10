module org.example.bibliotecaStephenKing {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok; // Del profesor

    // NUESTRAS LIBRERÍAS
    requires java.net.http;
    requires com.google.gson;
    requires org.json;

    // Permisos para la interfaz gráfica
    opens org.example.bibliotecaStephenKing.controller to javafx.fxml;

    // ¡LA LLAVE MAESTRA PARA GSON!
    // Le da permiso para escribir datos en tus clases privadas (Libro y Villano)
    opens org.example.bibliotecaStephenKing.model to com.google.gson;

    // Exportamos los paquetes para que el programa sea visible globalmente
    exports org.example.bibliotecaStephenKing;
    exports org.example.bibliotecaStephenKing.model;
}