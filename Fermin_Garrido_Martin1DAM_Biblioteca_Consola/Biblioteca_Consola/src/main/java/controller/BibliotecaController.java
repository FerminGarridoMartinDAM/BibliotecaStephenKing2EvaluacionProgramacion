package controller;

import model.Biblioteca;
import model.Libro;
import utils.ValidadorEntrada;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


//He añadido algunos metodos que no pedia el programa por probar funcionalidades.

/* ========================================================================================
 * BIBLIOTECA CONTROLLER va a ser el controlador principal.
 * ======================================================================================== */
public class BibliotecaController {

    // Las clases auxiliares
    private APIController apiController;
    private FileController fileController;

    // Memoria RAM
    private Biblioteca biblioteca;

    public BibliotecaController() {
        this.apiController = new APIController();
        this.fileController = new FileController();
        this.biblioteca = new Biblioteca();
    }

    // =========================================================================
    // METODO DE ARRANQUE
    // =========================================================================

    public void inicializarSistema() {
        System.out.println("\nIniciando el sistema de la Biblioteca...");
        //Importamos al programa la lista de favoritos
        this.biblioteca.setListaFavoritos(fileController.importarFavoritos());
        // 1. Damos la orden estricta de intentar traer los datos de internet
        cargarCatalogoDesdeAPI();
        // 2. Hacemos carga desde local en caso de que no cargue catalogo desde la api
        if (this.biblioteca.getCatalogoGlobal() == null || this.biblioteca.getCatalogoGlobal().isEmpty()) {
            System.out.println("Aviso: No se pudo conectar a la API. Usando el catalogo local.");
            cargarCatalogoDesdeFichero();
        }
        // 3. Si llega aquí y la RAM NO está vacía, es que la API funcionó.
        // ¡Llamamos al especialista pasándole la lista que acabamos de descargar!
        else {
            compararYActualizarCatalogos(this.biblioteca.getCatalogoGlobal());
        }
    }

// =========================================================================
    //  MÉTODOS DE CARGA
    //
    // =========================================================================

    public void cargarCatalogoDesdeFichero() {
        List<Libro> catalogoLocal = fileController.importarCatalogo();
        if (catalogoLocal != null && !catalogoLocal.isEmpty()) {
            this.biblioteca.setCatalogoGlobal(catalogoLocal);
        }
    }

    public void cargarCatalogoDesdeAPI() {
        List<Libro> catalogoAPI = apiController.obtenerLibrosDesdeAPI();
        if (catalogoAPI != null && !catalogoAPI.isEmpty()) {
            this.biblioteca.setCatalogoGlobal(catalogoAPI);
        }
    }
    // =========================================================================
    // COMPARADOR DE LIBROS EN FICHERO CON API
    // =========================================================================
    public void compararYActualizarCatalogos(List<Libro> catalogoAPI) {

        // Para poder comparar, traemos también el local
        List<Libro> catalogoLocal = fileController.importarCatalogo();
        // Y vemos si el catalogo en local esta actualizado con el de la API.

        boolean hayCambios = fileController.comprobadorDeCambiosCatalogo(catalogoAPI, catalogoLocal);  // Comprobador del fileController
        if (!hayCambios) {
            System.out.println("El catalogo local esta perfectamente actualizado. Omitiendo guardado.");
            // Asignación directa y única
            this.biblioteca.setCatalogoGlobal(catalogoLocal);
        }
        else {
            System.out.println("¡Novedades detectadas en la API! Actualizando sistema...");
            // Asignación directa y única
            this.biblioteca.setCatalogoGlobal(catalogoAPI);
            // Y mandamos actualizar el disco
            fileController.exportarCatalogo(catalogoAPI);
        }
    }


    // =========================================================================
    // LÓGICA DE FAVORITOS
    // =========================================================================
    /* ========================================================================
     * Muestra el escaparate,
     * pide la entrada al usuario, busca en la lista de la RAM, y hace las comprobaciones
     * para añadir el libro si no existe previamente.
     * ========================================================================= */

    public void anadirAFavoritosPorId(Scanner scanner) {

        // 1. PROTECCIÓN BÁSICA: Comprobamos si hay libros en el catálogo
        if (this.biblioteca.getCatalogoGlobal() == null || this.biblioteca.getCatalogoGlobal().isEmpty()) {
            System.out.println("Aviso: El catalogo esta vacio. No puedes anadir favoritos ahora.");
            return; // Cortamos el método aquí
        }
        // 2. MOSTRAR EL ESCAPARATE
        int ultimoId = 0; //
        System.out.println("\n--- SELECCION DE LIBROS ---");
        for (Libro libro : this.biblioteca.getCatalogoGlobal()) {
            System.out.println("[" + libro.getId() + "] - " + libro.getTitle());
            //VOy a aprovechar este for para sacar el ultimo id de los libros para meterselo como parametro al validador  , No uso catalogoGlobal.size por si los id cambian o como en las DB.
            if (libro.getId() > ultimoId) { //Este if no es necesario en este caso porque se supone que el siguiente id siempre va a ser mayor pero lo hacemos defensivo por si acaso.
                ultimoId = libro.getId();
            }
        }

        // 3. PEDIR DATOS AL USUARIO
        int idDeseado = ValidadorEntrada.leerEntero(scanner, "\nIntroduce el ID del libro para favoritos: ", 1, ultimoId);
        // 4. LÓGICA DE BÚSQUEDA Y GUARDADO
        for (Libro libro : this.biblioteca.getCatalogoGlobal()) {
            // Si encontramos el ID...
            if (libro.getId() == idDeseado) {
                // Comprobamos si NO estaba ya en la lista de favoritos
                if (!this.biblioteca.getListaFavoritos().contains(libro)) {
                    this.biblioteca.getListaFavoritos().add(libro); // Lo añadimos a la RAM
                    System.out.println("¡Exito! El libro '" + libro.getTitle() + "' ha sido anadido a tus favoritos.");
                    return; //
                }
                // Si el .contains es true, es que ya lo tenía guardado
                else {
                    System.out.println("Aviso: Ese libro ya estaba en tu lista de favoritos.");
                    return; // Salimos sin añadir duplicados
                }
            }
        }

        // 5. SI TERMINA EL BUCLE Y NO HA SALIDO ANTES, EL ID NO EXISTE
        System.out.println("Error: No se ha encontrado ningun libro con el ID " + idDeseado + ".");
    }


    // =========================================================================
    // LÓGICA DE REINICIO (LIMPIEZA DE DATOS)
    // =========================================================================
    public void borrarFavoritoPorId(Scanner scanner) {

        // 1. COMPROBACIÓN INICIAL: ¿Hay algo que borrar?
        if (this.biblioteca.getListaFavoritos().isEmpty()) {
            System.out.println("Tu lista de favoritos ya esta vacia.");
            return;
        }

        // 2. MOSTRAR LO QUE TENEMOS (Para que el usuario vea el ID)
        System.out.println("\n--- TUS FAVORITOS ACTUALES ---");
        int idMaximoEnFavoritos = 0;
        for (Libro f : this.biblioteca.getListaFavoritos()) {
            System.out.println("[" + f.getId() + "] - " + f.getTitle());
            if (f.getId() > idMaximoEnFavoritos) {
                idMaximoEnFavoritos = f.getId();
            }
        }

        // 3. PEDIR EL ID AL USUARIO
        int idBorrar = ValidadorEntrada.leerEntero(scanner, "Introduce el ID del libro que quieres quitar de favoritos: ", 1, idMaximoEnFavoritos);

        // 4. LÓGICA DE ELIMINACIÓN
        // Buscamos el libro en la lista de favoritos de la RAM
        for (int i = 0; i < this.biblioteca.getListaFavoritos().size(); i++) {
            if (this.biblioteca.getListaFavoritos().get(i).getId() == idBorrar) {
                String tituloBorrado = this.biblioteca.getListaFavoritos().get(i).getTitle();

                this.biblioteca.getListaFavoritos().remove(i); // Borrado de la RAM

                System.out.println("¡Hecho! '" + tituloBorrado + "' ha sido eliminado de tus favoritos.");
                return;
            }
        }

        // 5. SI LLEGA AQUÍ, EL ID NO ESTABA EN FAVORITOS
        System.out.println("No se encontro ningun libro con el ID " + idBorrar + " en tu lista de favoritos.");
    }

    public void reiniciarFavoritos() {
        System.out.println("Limpiando lista de favoritos...");
        this.biblioteca.getListaFavoritos().clear(); // Vaciamos la caja en la RAM

        // Sincronizamos con el disco: guardamos la lista vacía
        fileController.exportarFavoritos(this.biblioteca.getListaFavoritos());
        System.out.println("¡Favoritos reiniciados con exito!");
    }

    public void reiniciarColeccion() {
        System.out.println("Eliminando coleccion local...");
        this.biblioteca.getCatalogoGlobal().clear(); // Vaciamos la RAM

        // Sobrescribimos el archivo del catálogo con una lista vacía
        fileController.exportarCatalogo(this.biblioteca.getCatalogoGlobal());
        System.out.println("Coleccion eliminada. Reinicia el programa para volver a sincronizar con la API.");
    }


    // =========================================================================
    //  METODO DE CERRADO. Lo he creado aqui porque al haber echo los controllerPrivados en el memuController me era mas dificil exportar al cerrar.
    //                      Se podria haber hecho tambien que exportara cada vez que añado favoritos pero he pensado que es mas optimo al salir.
    // =========================================================================
    public void guardarCambiosYSalir() {
        System.out.println("Guardando tus favoritos antes de salir...");
        fileController.exportarFavoritos(this.biblioteca.getListaFavoritos());
    }




    // =========================================================================
    //METODO DE IMPRESION
    // =========================================================================
    public void imprimirListaLibros(List<Libro> lista) {
        if (lista == null || lista.isEmpty()) {
            System.out.println("La lista esta vacia en este momento.");
        } else {
            lista.forEach(libro -> System.out.println(libro));
        }
    }


    // =========================================================================
    // GETTERS MANUALES
    // =========================================================================
    public List<Libro> getCatalogoGlobal() {
        return this.biblioteca.getCatalogoGlobal();
    }

    public List<Libro> getListaFavoritos() {
        return this.biblioteca.getListaFavoritos();
    }

}