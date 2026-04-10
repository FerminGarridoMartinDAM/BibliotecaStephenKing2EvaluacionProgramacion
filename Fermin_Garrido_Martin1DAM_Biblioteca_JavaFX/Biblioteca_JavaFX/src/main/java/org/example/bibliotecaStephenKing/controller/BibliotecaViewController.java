package org.example.bibliotecaStephenKing.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import org.example.bibliotecaStephenKing.model.Libro;

import java.net.URL;
import java.util.ResourceBundle;

/* ========================================================================================
 * GUÍA DE ESTUDIO: EL CONTROLADOR DE LA VISTA (FRONTEND) - NIVEL 2
 * ========================================================================================
 * Esta clase es el "Frontend" de la aplicación JavaFX.
 * Delega toda la lógica de negocio (guardar, borrar, descargar) al BibliotecaController (el Backend)
 * y se centra exclusivamente en que la aplicación responda a los clics del usuario y se vea increíble.
 * ======================================================================================== */
public class BibliotecaViewController implements Initializable {

    // =========================================================
    // 1. INYECCIÓN DE DEPENDENCIAS (@FXML)
    // =========================================================
    // La anotación @FXML enlaza estas variables directamente con los elementos
    // que creaste en SceneBuilder (usando su fx:id).

    @FXML private ListView<Libro> listaLibrosVisor; // La lista central tipo pergamino
    @FXML private Label lblMensajes;                // La etiqueta de estado abajo del todo

    @FXML private Button btnVerCatalogo;
    @FXML private Button btnVerFavoritos;
    @FXML private Button btnAgregarFavorito;
    @FXML private Button btnBorrarFavorito;
    @FXML private Button btnResetFavoritos;
    @FXML private Button btnSincronizar;
    @FXML private Button btnResetCatalogo;
    @FXML private Button btnCerrar;

    // =========================================================
    // 2. VARIABLES DE LÓGICA Y ESTADO
    // =========================================================
    // Instancia del Backend (El que hace el trabajo sucio)
    private BibliotecaController bibliotecaController;

    // Lista "mágica" de JavaFX. Cualquier cosa que añadamos o quitemos
    // de aquí, se actualizará instantáneamente en el ListView de la pantalla.
    private ObservableList<Libro> listaObservableLibros;

    // =========================================================
    // 3. INICIALIZACIÓN DEL CONTROLADOR
    // =========================================================
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        instances();
        initGUI();
        acciones();
    }

    private void instances() {
        // Inicializamos el Backend y le decimos que arranque el sistema (cargue archivos/API)
        bibliotecaController = new BibliotecaController();
        bibliotecaController.inicializarSistema();

        // Inicializamos la lista visual vacía
        listaObservableLibros = FXCollections.observableArrayList();
    }

    private void initGUI() {
        // Enlazamos la lista visual de JavaFX con nuestro ListView en pantalla
        listaLibrosVisor.setItems(listaObservableLibros);
        lblMensajes.setText("Sistema iniciado. Catálogo cargado en memoria.");

        // ACTIVAMOS NUESTRO PINTOR DE CELDAS PARA LAS ESTRELLAS
        configurarAspectoDeLasCeldas();
    }

       /* Aquí le decimos a cada botón qué debe hacer cuando el usuario hace clic (setOnAction).
     * código "limpio": solo conecta el botón con su método . Me parecia mas limpio de ver.
     */
    private void acciones() {
        btnVerCatalogo.setOnAction(event -> accionVerCatalogo());
        btnVerFavoritos.setOnAction(event -> accionVerFavoritos());
        btnAgregarFavorito.setOnAction(event -> accionAgregarFavorito());
        btnBorrarFavorito.setOnAction(event -> accionBorrarFavorito());
        btnResetFavoritos.setOnAction(event -> accionLimpiarFavoritos());
        btnResetCatalogo.setOnAction(event -> accionReiniciarCatalogo());
        btnSincronizar.setOnAction(event -> accionSincronizar());
        btnCerrar.setOnAction(event -> accionCerrar());
    }

    // =========================================================
    // Logica de los botones
    // =========================================================

    private void accionVerCatalogo() {
        // Carga Diferida: Si está vacío, auto-descarga (Como en tu versión de consola)
        if (bibliotecaController.getCatalogoGlobal().isEmpty()) {
            lblMensajes.setText("Catálogo vacío en memoria. Recuperando...");
            bibliotecaController.sincronizarCatalogoManual();
        }

        listaObservableLibros.clear(); // Limpiamos la pantalla
        listaObservableLibros.addAll(bibliotecaController.getCatalogoGlobal()); // Pedimos catálogo al backend
        lblMensajes.setText("Mostrando el catálogo completo.");
    }

    private void accionVerFavoritos() {
        listaObservableLibros.clear();
        listaObservableLibros.addAll(bibliotecaController.getListaFavoritos());
        lblMensajes.setText("Mostrando tus libros favoritos.");
    }

    private void accionAgregarFavorito() {
        // Pillamos el libro que está iluminado en la pantalla
        Libro libroSeleccionado = listaLibrosVisor.getSelectionModel().getSelectedItem();

        // Defensa: Evitamos que la app rompa si pulsa el botón sin seleccionar nada
        if (libroSeleccionado == null) {
            lblMensajes.setText("Error: Primero selecciona un libro de la lista central.");
            return;
        }
        // Pedimos al backend que lo guarde. Nos devolverá true (éxito) o false (repetido)
        boolean exito = bibliotecaController.anadirAFavoritosGrafico(libroSeleccionado);

        if(exito) {
            lblMensajes.setText("¡'" + libroSeleccionado.getTitle() + "' añadido a favoritos!");
            listaLibrosVisor.refresh(); // Forzamos el repintado para que salga la estrella roja
        } else {
            lblMensajes.setText("Ese libro ya estaba en tu lista de favoritos.");
        }
    }

    private void accionBorrarFavorito() {
        Libro libroSeleccionado = listaLibrosVisor.getSelectionModel().getSelectedItem();
        if (libroSeleccionado == null) {
            lblMensajes.setText("Error: Selecciona un libro de la lista antes de borrar.");
            return;
        }

        boolean exito = bibliotecaController.borrarFavoritoGrafico(libroSeleccionado);

        if(exito) {
            lblMensajes.setText("¡'" + libroSeleccionado.getTitle() + "' eliminado de favoritos!");
            listaObservableLibros.remove(libroSeleccionado); // Lo quitamos de la pantalla si estamos viéndolo
            listaLibrosVisor.refresh(); // Lo repintamos sin estrella si estamos en el catálogo general
        } else {
            lblMensajes.setText("No se pudo borrar. (¿Seguro que estabas en la lista de favoritos?)");
        }
    }

    private void accionLimpiarFavoritos() {
        bibliotecaController.reiniciarFavoritos();
        listaObservableLibros.clear();
        lblMensajes.setText("Toda tu lista de favoritos ha sido eliminada.");
    }

    private void accionReiniciarCatalogo() {
        bibliotecaController.reiniciarColeccion();
        listaObservableLibros.clear();
        lblMensajes.setText("Catálogo local borrado. Dale a Sincronizar para volver a descargarlo.");
    }

    private void accionSincronizar() {
        lblMensajes.setText("Descargando novedades desde internet...");
        // Usamos el método manual para no perder favoritos sin guardar
        bibliotecaController.sincronizarCatalogoManual();

        // Actualizamos la pantalla con lo nuevo
        listaObservableLibros.clear();
        listaObservableLibros.addAll(bibliotecaController.getCatalogoGlobal());
        lblMensajes.setText("¡Catálogo sincronizado y actualizado con éxito!");
    }

    private void accionCerrar() {
        // 1. Avisamos al backend para que exporte a los .json
        bibliotecaController.guardarCambiosYSalir();

        // 2. Localizamos la ventana actual de Windows/Mac y la destruimos
        ((Stage) btnCerrar.getScene().getWindow()).close();
    }

    // =========================================================
    // MÉTODOS DE DISEÑO (PINTOR DE CELDAS)
    // =========================================================

    private void configurarAspectoDeLasCeldas() {
        listaLibrosVisor.setCellFactory(param -> {
            ListCell<Libro> cell = new ListCell<Libro>() {
                @Override
                protected void updateItem(Libro libro, boolean empty) {
                    super.updateItem(libro, empty);
                    if (empty || libro == null) {
                        setText(null);
                        setStyle("-fx-background-color: transparent;");
                    } else {
                        pintarCeldaIndividual(this, libro);
                    }
                }
            };

            cell.selectedProperty().addListener((observable, wasSelected, isNowSelected) -> {
                actualizarColorCelda(cell);
            });
            return cell;
        });
    }

    private void pintarCeldaIndividual(ListCell<Libro> celda, Libro libro) {
        // 1. Buscamos en el Backend si este libro exacto está en favoritos
        boolean esFavorito = false;
        for (Libro fav : bibliotecaController.getListaFavoritos()) {
            if (fav.getId() == libro.getId()) {
                esFavorito = true;
                break;
            }
        }
        // 2. Preparamos el texto
        String textoBase = libro.getTitle() + " (" + libro.getYear() + ")";
        celda.setText(esFavorito ? "★ " + textoBase : "   " + textoBase);

        // 3. Variable secreta para el color
        celda.getProperties().put("esFavorito", esFavorito);

        // 4. Colores base
        actualizarColorCelda(celda);
    }
    private void actualizarColorCelda(ListCell<Libro> celda) {
        if (celda.isEmpty() || celda.getItem() == null) return;

        boolean esFavorito = (boolean) celda.getProperties().getOrDefault("esFavorito", false);

        if (celda.isSelected()) {
            celda.setStyle("-fx-background-color: #8B4513; -fx-text-fill: #EEDC82; -fx-font-weight: bold; -fx-background-radius: 5;");
        } else {
            if (esFavorito) {
                celda.setStyle("-fx-background-color: transparent; -fx-text-fill: #8B0000; -fx-font-weight: bold;");
            } else {
                celda.setStyle("-fx-background-color: transparent; -fx-text-fill: #4A372F; -fx-font-weight: normal;");
            }
        }
    }
}