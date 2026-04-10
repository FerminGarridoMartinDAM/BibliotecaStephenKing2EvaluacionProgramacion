package org.example.bibliotecaStephenKing.controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.bibliotecaStephenKing.model.Libro;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

/* ========================================================================================
 * GUÍA DE ESTUDIO: API CONTROLLER (EL CARTERO BLINDADO)
 * ========================================================================================
 * Su única misión es viajar a la URL de la API, traerse el texto (JSON) y traducirlo
 * a objetos Java. Esta versión (Nivel 3) incluye "Programación Defensiva": asume que
 * el JSON puede venir mal formado y se protege contra ello para no bloquear la app.
 * ======================================================================================== */
public class APIController {

    // Constantes con las rutas de internet
    private static final String API_URL_TODOS = "https://stephen-king-api.onrender.com/api/books";
    private static final String API_URL_LIBRO = "https://stephen-king-api.onrender.com/api/book/";

    /* =========================================================================
     * MÉTODO AUXILIAR: El motor de conexión a internet
     * ========================================================================= */
    private String realizarPeticion(String url) {
        HttpClient cliente = null;
        String resultado = null;

        try {
            // 1. Preparamos el cliente y la petición HTTP (GET)
            cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            // 2. Enviamos al cartero y esperamos la respuesta
            HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());

            // 3. El código 200 significa "Todo OK" en el protocolo HTTP
            if (respuesta.statusCode() == 200) {
                resultado = respuesta.body();
            } else {
                System.out.println("Error HTTP: " + respuesta.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        } finally {
            // IMPORTANTE: Siempre cerramos el cliente para no dejar conexiones
            // "fantasma" consumiendo memoria RAM en el ordenador del usuario.
            if (cliente != null) {
                try { cliente.close(); } catch (Exception e) {}
            }
        }
        return resultado;
    }

    /* =========================================================================
     * METODO 1: OBTENER TODOS LOS LIBROS (Versión Nivel 3)
     * ========================================================================= */
    public List<Libro> obtenerLibrosDesdeAPI() {
        List<Libro> catalogoDescargado = new ArrayList<>();

        // Traemos el texto bruto de internet
        String jsonCrudo = realizarPeticion(API_URL_TODOS);

        // Filtro de seguridad: Si no hay internet, devolvemos la lista vacía
        if (jsonCrudo == null || jsonCrudo.isEmpty()) return catalogoDescargado;

        try {
            Gson gson = new Gson();

            // 1. Transformamos el texto en un "Árbol JSON" explorable
            JsonElement root = JsonParser.parseString(jsonCrudo);
            JsonArray arrayLibros = null;

            /* 2. EL DETECTOR AUTOMÁTICO (La clave de este método)
             * En lugar de asumir ciegamente que hay una etiqueta "data", le preguntamos
             * al árbol qué forma tiene. Así, si el programador de la API cambia
             * la estructura mañana, nuestra aplicación no se romperá.
             */
            if (root.isJsonArray()) {
                // Caso A: La API nos manda directamente una lista [ {libro1}, {libro2} ]
                arrayLibros = root.getAsJsonArray();
            } else if (root.isJsonObject()) {
                // Caso B: La API lo envuelve en un objeto { "data": [ {libro1}... ] }
                JsonObject obj = root.getAsJsonObject();
                if (obj.has("data")) {
                    arrayLibros = obj.getAsJsonArray("data");
                }
            }

            // 3. Procesamiento seguro de los libros
            if (arrayLibros != null) {
                for (JsonElement elemento : arrayLibros) {

                    /* EL CINTURÓN DE SEGURIDAD (Try-Catch interno)
                     * Si un libro tiene, por ejemplo, una letra en el año de publicación
                     * ("year": "mil"), Gson fallará. Al poner el try-catch DENTRO del
                     * bucle, el programa atrapa el error, descarta ESE libro corrupto,
                     * y continúa pacíficamente con el siguiente.
                     */
                    try {
                        Libro libro = gson.fromJson(elemento, Libro.class);

                        // Último filtro: Solo lo guardamos si tiene datos reales
                        if (libro != null && libro.getTitle() != null) {
                            catalogoDescargado.add(libro);
                        }
                    } catch (Exception ex) {
                        System.out.println("DEBUG: Falló un libro. Motivo: " + ex.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error crítico procesando el JSON: " + e.getMessage());
        }

        return catalogoDescargado;
    }

    /* =========================================================================
     * METODO 2: OBTENER UN SOLO LIBRO (Versión Nivel 3)
     * ========================================================================= */
    public Libro obtenerLibroPorId(int id) {
        String jsonCrudo = realizarPeticion(API_URL_LIBRO + id);
        if (jsonCrudo == null || jsonCrudo.isEmpty()) return null;

        try {
            Gson gson = new Gson();
            JsonElement root = JsonParser.parseString(jsonCrudo);
            JsonObject jsonLibro = null;

            /* EL DETECTOR AUTOMÁTICO (Para un solo objeto)
             * Mismo principio: detectamos si viene envuelto en "data" o suelto.
             * OJO: Aquí buscamos un Objeto ({ }), no un Array ([ ]).
             */
            if (root.isJsonObject()) {
                JsonObject obj = root.getAsJsonObject();
                if (obj.has("data")) {
                    jsonLibro = obj.getAsJsonObject("data"); // Si viene envuelto
                } else {
                    jsonLibro = obj; // Si viene suelto
                }
            }

            // Si hemos logrado extraer el JSON del libro, lo traducimos a Java
            if (jsonLibro != null) {
                return gson.fromJson(jsonLibro, Libro.class);
            }
        } catch (Exception e) {
            return null; // Si algo falla, devolvemos null y la vista ya mostrará un aviso
        }
        return null;
    }
}