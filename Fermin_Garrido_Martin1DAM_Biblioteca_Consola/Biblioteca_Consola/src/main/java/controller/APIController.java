package controller;

import com.google.gson.Gson;
import model.Libro;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

/* ========================================================================================
 * GUÍA DE ESTUDIO: API CONTROLLER
 * ========================================================================================
 * Gestiona las peticiones a la API externa de Stephen King.
 * 1. Traer TODOS los libros (/api/books)
 * 2. Traer UN libro especifico por su ID (/api/book/{id})
 * ======================================================================================== */
public class APIController {

    // 1-> Definimos las dos rutas base que nos pide la practica
    private static final String API_URL_TODOS = "https://stephen-king-api.onrender.com/api/books";
    private static final String API_URL_LIBRO = "https://stephen-king-api.onrender.com/api/book/";

    /* ====================================================================================
     * [ALTERNATIVA NIVEL 2] - VARIABLES GLOBALES Y CONSTRUCTOR
     * En lugar de crear un Gson y un HttpClient nuevos cada vez, los declararíamos aquí:
     * * private Gson gson;
     * private HttpClient cliente;
     * * public APIController() {
     * this.gson = new Gson();
     * this.cliente = HttpClient.newHttpClient(); // Se instancian UNA sola vez al nacer la clase
     * }
     * =========
     * Cuando hacemos esto priorizamos CPU a RAM , porque no tenemos que estar creando y cerrando variables.
     * En este caso estos procesos no ocupan mucha RAM y es mas interesante. Aparte JAVA tiene un Garbage collecttor que va a limpiando RAM.
     * ==================================================================================== */

    // =========================================================================
    // METODO AUXILIAR (EL CARTERO)
    // =========================================================================
    private String realizarPeticion(String url) {
        HttpClient cliente = null;
        String resultado = null;

        try {
            // [NOTA NIVEL 2]: Igual que Gson, HttpClient podría instanciarse en el constructor.
            // Si usáramos el Nivel 2, esta línea desaparecería y usaríamos "this.cliente".
            cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());

            if (respuesta.statusCode() == 200) {
                resultado = respuesta.body();
            } else {
                System.out.println("Error de servidor. Codigo HTTP: " + respuesta.statusCode());
            }

        } catch (IOException e) {
            System.out.println("Error de Red: Verifica tu conexion a internet.");
        } catch (InterruptedException e) {
            System.out.println("Error: La conexion fue interrumpida.");
        } finally {
            try {
                if (cliente != null) {
                    cliente.close(); // OJO: close() solo funciona a partir de Java 21
                }
            } catch (Exception e) {
                System.out.println("Error al cerrar el cliente HTTP.");
            }
        }

        return resultado;
    }

    // =========================================================================
    // METODO 1: OBTENER TODOS LOS LIBROS
    // =========================================================================
    public List<Libro> obtenerLibrosDesdeAPI() {
        List<Libro> catalogoDescargado = new ArrayList<>();

        // Llamamos al cartero con la ruta completa
        String jsonCrudo = realizarPeticion(API_URL_TODOS);

        if (jsonCrudo == null || jsonCrudo.isEmpty()) {
            System.out.println("No se han podido descargar los datos del catalogo.");
            return catalogoDescargado;
        }

        try {
            // Instancia Local: Se crea y destruye cada vez que llamamos al método.
            // [Si usáramos el Nivel 2, esta línea desaparecería]
            Gson gson = new Gson();

            JSONObject jsonRoot = new JSONObject(jsonCrudo);
            JSONArray arrayLibros = jsonRoot.getJSONArray("data");

            for (int i = 0; i < arrayLibros.length(); i++) {
                JSONObject jsonLibro = arrayLibros.getJSONObject(i);

                // [Si usáramos el Nivel 2, aquí diría: this.gson.fromJson(...)]
                Libro libro = gson.fromJson(jsonLibro.toString(), Libro.class);
                catalogoDescargado.add(libro);
            }
        } catch (Exception e) {
            System.out.println("Error al procesar el JSON del catalogo.");
        }

        return catalogoDescargado;
    }

    // =========================================================================
    // METODO 2: OBTENER UN SOLO LIBRO
    // =========================================================================
    public Libro obtenerLibroPorId(int id) {
        // 1-> Unimos la ruta base con el ID que nos pasen (Ej: /api/book/19)
        String urlCompleta = API_URL_LIBRO + id;
        String jsonCrudo = realizarPeticion(urlCompleta);

        if (jsonCrudo == null || jsonCrudo.isEmpty()) {
            System.out.println("No se ha podido encontrar el libro con ID: " + id);
            return null; // Devolvemos null porque la busqueda fallo
        }

        try {
            // Instancia Local
            // [Si usáramos el Nivel 2, esta línea desaparecería]
            Gson gson = new Gson();

            JSONObject jsonRoot = new JSONObject(jsonCrudo);

            // 2-> OJO: Cuando pides un solo libro, la API no te da un Array [ ], te da un Objeto { }
            JSONObject jsonLibro = jsonRoot.getJSONObject("data");

            // 3-> Traducimos y devolvemos el libro directamente
            // [Si usáramos el Nivel 2, aquí diría: return this.gson.fromJson(...)]
            return gson.fromJson(jsonLibro.toString(), Libro.class);

        } catch (Exception e) {
            System.out.println("Error al procesar el JSON del libro individual.");
            return null;
        }
    }
}