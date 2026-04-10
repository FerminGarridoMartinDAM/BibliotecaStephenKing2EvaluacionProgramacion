package org.example.bibliotecaStephenKing.controller;

import org.example.bibliotecaStephenKing.model.Biblioteca;
import org.example.bibliotecaStephenKing.model.Libro;

import java.util.List;

/* ========================================================================================
 * GUÍA DE ESTUDIO: BIBLIOTECA CONTROLLER (EL CEREBRO / BACKEND)
 * ========================================================================================
 * Esta clase es el núcleo lógico de la aplicación.
 * Sigue el patrón MVC estricto: NO conoce la existencia de JavaFX, botones ni etiquetas.
 * Su único trabajo es gestionar los datos en la memoria RAM (la clase Biblioteca),
 * comunicarse con la API, hablar con el disco duro (FileController) y devolver
 * respuestas simples (true/false, listas) a la interfaz gráfica.
 * ======================================================================================== */
public class BibliotecaController {

    // 1. DEPENDENCIAS DEL CONTROLADOR
    // Instanciamos a nuestros "ayudantes" para delegar tareas específicas.
    private APIController apiController;
    private FileController fileController;

    // 2. EL MODELO DE DATOS EN RAM
    // Esta es la "caja" donde viven los libros mientras la aplicación está abierta.
    private Biblioteca biblioteca;

    public BibliotecaController() {
        this.apiController = new APIController();
        this.fileController = new FileController();
        this.biblioteca = new Biblioteca();
    }

    // =========================================================================
    // METODO DE ARRANQUE (El motor de inicialización)
    // =========================================================================
    /* Este método decide de dónde sacar los libros cuando el programa se abre.
     * La prioridad siempre es la API para tener los datos más frescos, pero
     * si falla el internet, se apoya en el disco local como plan B.
     */
    public void inicializarSistema() {
        // 1. Rescatamos los favoritos guardados en sesiones anteriores
        this.biblioteca.setListaFavoritos(fileController.importarFavoritos());
        // 2. Intentamos descargar el catálogo actualizado desde internet
        cargarCatalogoDesdeAPI();
        // 3. Plan de contención: Si la API falló (internet caído, error 500, etc.)
        if (this.biblioteca.getCatalogoGlobal() == null || this.biblioteca.getCatalogoGlobal().isEmpty()) {
            cargarCatalogoDesdeFichero(); // Cargamos la copia de seguridad local
        } else {
            // Si la API funcionó, comparamos la descarga con nuestro disco duro
            // y solo sobrescribimos si ha habido novedades.
            compararYActualizarCatalogos(this.biblioteca.getCatalogoGlobal());
        }
    }

    // =========================================================================
    // MÉTODOS DE CARGA Y COMPARACIÓN (Lógica Interna)
    // =========================================================================
    private void cargarCatalogoDesdeFichero() {
        List<Libro> catalogoLocal = fileController.importarCatalogo();

        // Solo volcamos a la RAM si realmente pudimos leer algo del disco
        if (catalogoLocal != null && !catalogoLocal.isEmpty()) {
            this.biblioteca.setCatalogoGlobal(catalogoLocal);
        }
    }

    private void cargarCatalogoDesdeAPI() {
        List<Libro> catalogoAPI = apiController.obtenerLibrosDesdeAPI();

        if (catalogoAPI != null && !catalogoAPI.isEmpty()) {
            this.biblioteca.setCatalogoGlobal(catalogoAPI);
        } else {
            System.out.println("DEBUG: La API devolvió una lista nula o vacía.");
        }
    }

    private void compararYActualizarCatalogos(List<Libro> catalogoAPI) {
        // Leemos la copia vieja del disco
        List<Libro> catalogoLocal = fileController.importarCatalogo();

        // El FileController nos dice si hay diferencias
        boolean hayCambios = fileController.comprobadorDeCambiosCatalogo(catalogoAPI, catalogoLocal);

        if (!hayCambios) {
            // Si son idénticos, nos ahorramos la escritura en disco
            this.biblioteca.setCatalogoGlobal(catalogoLocal);
        } else {
            // Si hay libros nuevos, actualizamos la RAM y exportamos al disco duro
            this.biblioteca.setCatalogoGlobal(catalogoAPI);
            fileController.exportarCatalogo(catalogoAPI);
        }
    }
    //He hecho este metodo porque antes para actualizar catalogo tiraba de inicializar y me reiniciaba favoritos
    public void sincronizarCatalogoManual() {
        List<Libro> catalogoAPI = apiController.obtenerLibrosDesdeAPI();
        if (catalogoAPI != null && !catalogoAPI.isEmpty()) {
            // Reutilizamos tu método de comparación para que actualice la RAM y el disco
            compararYActualizarCatalogos(catalogoAPI);
        }
    }
    // =========================================================================
    // LÓGICA DE FAVORITOS (Operaciones CRUD Básicas)
    // =========================================================================

    /**
     * Intenta añadir un libro a la lista de favoritos verificando duplicados.
     * @param libroDeseado El libro que el usuario quiere guardar.
     * @return true si se añadió con éxito, false si ya estaba en la lista.
     */
    public boolean anadirAFavoritosGrafico(Libro libroDeseado) {
        // 1. Prevención de duplicados: Buscamos por ID, que es un dato infalible.
        for (Libro libroGuardado : this.biblioteca.getListaFavoritos()) {
            if (libroGuardado.getId() == libroDeseado.getId()) {
                return false; // Fracaso: El libro ya existe en RAM
            }
        }

        // 2. Si el bucle termina, el libro es nuevo. Lo añadimos a la RAM.
        this.biblioteca.getListaFavoritos().add(libroDeseado);
        return true; // Éxito
    }

    /**
     * Intenta borrar un libro de la lista de favoritos.
     * @param libroABorrar El libro que el usuario ha seleccionado.
     * @return true si se borró con éxito, false si no se encontró en la lista.
     */
    public boolean borrarFavoritoGrafico(Libro libroABorrar) {
        // Defensa rápida: Si la lista está vacía, no hay nada que borrar
        if (this.biblioteca.getListaFavoritos().isEmpty()) {
            return false;
        }

        // Recorremos la lista de RAM buscando el ID coincidente para eliminarlo
        for (int i = 0; i < this.biblioteca.getListaFavoritos().size(); i++) {
            if (this.biblioteca.getListaFavoritos().get(i).getId() == libroABorrar.getId()) {
                this.biblioteca.getListaFavoritos().remove(i);
                return true; // Éxito: Libro borrado de la RAM
            }
        }

        return false; // Fracaso: El ID no estaba en la lista
    }

    // =========================================================================
    // LÓGICA DE PERSISTENCIA Y REINICIO (Hablando con el disco duro)
    // =========================================================================

    public void reiniciarFavoritos() {
        this.biblioteca.getListaFavoritos().clear(); // Vaciamos la memoria RAM
        fileController.exportarFavoritos(this.biblioteca.getListaFavoritos()); // Guardamos una lista vacía en el disco
    }

    public void reiniciarColeccion() {
        this.biblioteca.getCatalogoGlobal().clear();
        fileController.exportarCatalogo(this.biblioteca.getCatalogoGlobal());
    }

    /* Método crítico para no perder datos.
     * Se llama justo antes de que se cierre la ventana de JavaFX.
     */
    public void guardarCambiosYSalir() {
        fileController.exportarFavoritos(this.biblioteca.getListaFavoritos());
    }

    // =========================================================================
    // GETTERS PARA EL FRONTEND
    // Estos métodos permiten a la vista solicitar los datos para pintarlos,
    // pero sin permitirle modificar directamente la estructura de la Biblioteca.
    // =========================================================================

    public List<Libro> getCatalogoGlobal() {
        return this.biblioteca.getCatalogoGlobal();
    }

    public List<Libro> getListaFavoritos() {
        return this.biblioteca.getListaFavoritos();
    }
}