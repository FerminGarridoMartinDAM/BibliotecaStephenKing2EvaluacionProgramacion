package org.example.bibliotecaStephenKing.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.example.bibliotecaStephenKing.model.Libro;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* ========================================================================================
 * GUÍA DE ESTUDIO: FILE CONTROLLER (EL ARCHIVERO / PERSISTENCIA)
 * ========================================================================================
 * Su unica responsabilidad es interactuar con el disco duro. Coge la lista de la RAM
 * y la guarda en un .json. Para leer, usa el patron "Return": lee el JSON,
 * construye una List<Libro> y la devuelve a quien se la haya pedido.
 * ======================================================================================== */
public class FileController {

    // Constantes con las rutas de los archivos (nombres de los archivos en el disco)
    private final String RUTA_FAVORITOS = "favoritos.json";
    private final String RUTA_CATALOGO = "catalogo.json";

    //Estos dos mensajes los he creado al crear el metodo exportar generico
    private static final String MSJ_EXITO_FAVORITOS = "Guardado exitoso. Tus libros están seguros en favoritos.json";
    private static final String MSJ_EXITO_CATALOGO = "Guardado exitoso. El catálogo completo está seguro en catalogo.json";

    // =========================================================================
    // EXPORTAR A DISCO (ESCRITURA)
    // Habia creado 2 metodos, que eran exportarFavoritos y exportarCatalogo.
    // Pero viendo que los dos metodos tenian el mismo codigo, lo he reciclado
    // en uno y he pedido por parametro la ruta. Al final de la clase lo dejo comentado.
    // =========================================================================

    private void exportarGenerico(List<Libro> listaFavoritosOCatalogo, String rutaDestino, String mensajeGuardadoExito) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        File file = new File(rutaDestino);
        PrintWriter printWriter = null;

        try {
            String jsonCrudo = gson.toJson(listaFavoritosOCatalogo);
            printWriter = new PrintWriter(new FileWriter(file, false));
            printWriter.print(jsonCrudo);
            System.out.println(mensajeGuardadoExito);
        } catch (Exception e) {
            System.out.println("Error critico al intentar guardar el archivo JSON en el disco.");
        } finally {
            try {
                if (printWriter != null) printWriter.close();
            } catch (Exception e) {
                System.out.println("Error en el cerrado del fichero.");
            }
        }
    }

    public void exportarFavoritos(List<Libro> listaFavoritos) {
        // Le pasamos la lista, la ruta de favoritos y la constante del mensaje de favoritos
        exportarGenerico(listaFavoritos, RUTA_FAVORITOS, MSJ_EXITO_FAVORITOS);
    }

    public void exportarCatalogo(List<Libro> catalogoGlobal) {
        // Le pasamos la lista, la ruta del catálogo y la constante del mensaje del catálogo
        exportarGenerico(catalogoGlobal, RUTA_CATALOGO, MSJ_EXITO_CATALOGO);
    }

    // =========================================================================
    // IMPORTAR DESDE DISCO (LECTURA Y PATRÓN RETURN)
    // En este caso pasa lo mismo, los dos metodos eran practicamente identicos
    // asi que he creado uno generico.
    // =========================================================================

    private List<Libro> importarGenerico(String rutaArchivo, String nombreLista) {
        // Usamos la ruta que nos pasan por parámetro en lugar de una constante fija
        File file = new File(rutaArchivo);
        BufferedReader lector = null;
        List<Libro> listaRecuperada = new ArrayList<>();

        if (!file.exists()) {
            // Concatenamos el nombre de la lista para saber qué archivo faltaba
            System.out.println("Aviso: No se ha encontrado un archivo de " + nombreLista + " previo.");
            return listaRecuperada;
        }

        try {
            lector = new BufferedReader(new FileReader(file));
            StringBuilder stringBuilder = new StringBuilder();
            String linea;

            while ((linea = lector.readLine()) != null) {
                stringBuilder.append(linea);
            }

            Gson gson = new Gson();
            Libro[] arrayLibros = gson.fromJson(stringBuilder.toString(), Libro[].class);

            if (arrayLibros != null) {
                listaRecuperada = new ArrayList<>(Arrays.asList(arrayLibros));
                // Personalizamos el mensaje de éxito
                System.out.println("Carga exitosa. Se han recuperado " + listaRecuperada.size() + " libros de " + nombreLista + ".");
            }
        } catch (Exception e) {
            System.out.println("Error al leer el archivo de " + nombreLista + ". Es posible que el JSON este corrupto.");
        } finally {
            try {
                if (lector != null) lector.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar el lector del archivo.");
            }
        }

        return listaRecuperada;
    }

    public List<Libro> importarFavoritos() {
        return importarGenerico(RUTA_FAVORITOS, "favoritos");
    }

    public List<Libro> importarCatalogo() {
        return importarGenerico(RUTA_CATALOGO, "catalogo");
    }

    // =========================================================================
    // METODOS AUXILIARES: LÓGICA DE COMPARACIÓN
    // =========================================================================

    /* =========================================================================
     * GUÍA DE ESTUDIO: EL INSPECTOR (NIVEL 1)
     * Este método compara dos listas para evitar sobreescribir el disco duro
     * si no ha habido novedades en la API.
     * ========================================================================= */
    public boolean comprobadorDeCambiosCatalogo(List<Libro> listaAPI, List<Libro> listaLocal) {

        // Filtro rápido: Si no tienen la misma cantidad de libros,
        // seguro que ha habido altas o bajas. No hace falta mirar más.
        if (listaAPI.size() != listaLocal.size()) {
            return true;
        }
        // Filtro profundo: Tienen el mismo tamaño, pero ¿son los mismos libros?
        // Comprobamos los IDs uno a uno, en la misma posición.
        for (int i = 0; i < listaAPI.size(); i++) {
            int idApi = listaAPI.get(i).getId();
            int idLocal = listaLocal.get(i).getId();

            if (idApi != idLocal) {
                // ¡Alerta! Encontramos una discrepancia. Rompemos el bucle y avisamos.
                return true;
            }
        }
        // Si el bucle termina y nunca entró en el 'if' anterior,
        // significa que las dos listas son un clon exacto.
        return false;
    }
}

    // =========================================================================
    // EXPORTAR E IMPORTAR A DISCO ANTIGUO
    // Lo dejo comentado para ver la diferencia que habia y como con el
    // metodo generico me ahorro escribirlo 2 veces
    // =========================================================================

    /* public void exportarFavoritos(List<Libro> listaFavoritos) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        File file = new File(RUTA_FAVORITOS);
        PrintWriter printWriter = null;

        try {
            String jsonCrudo = gson.toJson(listaFavoritos);
            printWriter = new PrintWriter(new FileWriter(file, false));
            printWriter.print(jsonCrudo);
            System.out.println("Guardado exitoso. Tus libros estan seguros en favoritos.json");
        } catch (Exception e) {
            System.out.println("Error critico al intentar guardar el archivo JSON en el disco.");
        } finally {
            try {
                if (printWriter != null) printWriter.close();
            } catch (Exception e) {
                System.out.println("Error en el cerrado del fichero.");
            }
        }
    }

    public List<Libro> importarFavoritos() {
        File file = new File(RUTA_FAVORITOS);
        BufferedReader lector = null;
        List<Libro> listaRecuperada = new ArrayList<>();

        if (!file.exists()) {
            System.out.println("Aviso: No se ha encontrado un archivo de favoritos previo.");
            return listaRecuperada;
        }

        try {
            lector = new BufferedReader(new FileReader(file));
            StringBuilder stringBuilder = new StringBuilder();
            String linea;

            while ((linea = lector.readLine()) != null) {
                stringBuilder.append(linea);
            }

            Gson gson = new Gson();
            Libro[] arrayLibros = gson.fromJson(stringBuilder.toString(), Libro[].class);

            if (arrayLibros != null) {
                listaRecuperada = new ArrayList<>(Arrays.asList(arrayLibros));
                System.out.println("Carga exitosa. Se han recuperado " + listaRecuperada.size() + " libros de tus favoritos.");
            }
        } catch (Exception e) {
            System.out.println("Error al leer el archivo. Es posible que el JSON este corrupto.");
        } finally {
            try {
                if (lector != null) lector.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar el lector del archivo.");
            }
        }

        return listaRecuperada;
    }
    */

    /* ====================================================================================
     * [ALTERNATIVA AVANZADA] - LA LIBRERÍA NIO.2 (A PARTIR DE JAVA 11)
     * ====================================================================================
     * ¿POR QUÉ SE USA?
     * En el mundo profesional moderno se busca escribir menos código ("boilerplate") y evitar
     * errores humanos, como olvidar cerrar un archivo, lo cual bloquea la memoria (fugas).
     * Las herramientas clásicas (FileReader, bucles while) son verbosas. La alternativa
     * avanzada delega toda esa gestión manual al propio motor de Java.
     * * ¿CÓMO FUNCIONA?
     * Usamos dos clases modernas: 'Path' (para definir la ruta del archivo) y 'Files'
     * (una clase con superpoderes). Le decimos a 'Files' que lea o escriba todo el texto
     * de un solo golpe. Ella se encarga de abrir el archivo, procesarlo a la máxima
     * velocidad posible y cerrarlo de forma segura e invisible.
     * * ¿CÓMO QUEDARÍA EL CÓDIGO?
     *
     * * // 1. ASÍ SERÍA LA ESCRITURA AVANZADA:
     * public void exportarFavoritosAvanzado(List<Libro> lista) {
     * try {
     * Gson gson = new GsonBuilder().setPrettyPrinting().create();
     * String jsonCrudo = gson.toJson(lista);
     * * // Esta única línea sustituye a PrintWriter, FileWriter y al finally
     * Files.writeString(Path.of(RUTA_FAVORITOS), jsonCrudo);
     * * System.out.println("Guardado exitoso.");
     * } catch (Exception e) {
     * System.out.println("Error al guardar.");
     * }
     * }
     * * // 2. ASÍ SERÍA LA LECTURA AVANZADA:
     * public List<Libro> importarFavoritosAvanzado() {
     * List<Libro> lista = new ArrayList<>();
     * Path ruta = Path.of(RUTA_FAVORITOS);
     * * if (!Files.exists(ruta)) return lista;
     * * try {
     * // Esta única línea sustituye a FileReader, BufferedReader, StringBuilder y al bucle while
     * String jsonCrudo = Files.readString(ruta);
     * * Gson gson = new Gson();
     * Libro[] array = gson.fromJson(jsonCrudo, Libro[].class);
     * if (array != null) lista = new ArrayList<>(Arrays.asList(array));
     * } catch (Exception e) {
     * System.out.println("Error al leer.");
     * }
     * return lista;
     * }
     * ==================================================================================== */

