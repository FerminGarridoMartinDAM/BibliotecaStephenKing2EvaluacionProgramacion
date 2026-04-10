package controller;

import utils.ValidadorEntrada;
import java.util.Scanner;

/* ========================================================================================
     MENU CONTROLLER (LA VISTA / CAPA DE PRESENTACIÓN)
 * ----------------------------------------------------------------------------------------
 * Esta clase actúa estrictamente como "La Vista" en el patrón MVC. Su única labor es
 * leer la entrada del usuario y delegar las acciones al Controlador.
 *
 * ARQUITECTURA Y DECISIONES CLAVE:
 * 1. El arranque (inicializarSistema): Siempre prioriza descargar de la API, compara con
 * el disco local y sobrescribe si hay novedades. Así aseguramos que la "caché" local
 * siempre empieza el día actualizada.
 * 2. Carga Diferida (Opción 1): Si la RAM está vacía, intenta cargar del disco duro ANTES
 * que de la API por motivos de rendimiento (es más rápido).
 * 3. El truco del Borrado (Opción 6 -> Opción 1): La Opción 6 vacía la RAM y guarda un
 * archivo .json vacío. Gracias a esto, si pulsamos la Opción 1 justo después, al no
 * encontrar nada útil ni en RAM ni en disco, saltará automáticamente a la API para
 * descargar el catálogo fresco, creando un flujo de sincronización perfecto sin
 * reiniciar el programa.

 * ======================================================================================== */
public class MenuController {

    private BibliotecaController bibliotecaController;
    private Scanner scanner;

    public MenuController() {
        this.bibliotecaController = new BibliotecaController();
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {

        bibliotecaController.inicializarSistema();

        int opcion = -1;
        System.out.println("=================================================");
        System.out.println("   SISTEMA DE GESTION: BIBLIOTECA STEPHEN KING   ");
        System.out.println("=================================================");

        do {
            System.out.println("\n--- MENU PRINCIPAL ---");
            System.out.println("1. Ver catalogo completo");
            System.out.println("2. Seleccionar libro para favoritos (por ID)");
            System.out.println("3. Ver mi lista de favoritos");
            System.out.println("4. Borrar un favorito especifico");
            System.out.println("5. Reiniciar mis favoritos");
            System.out.println("6. Reiniciar catalogo local");
            System.out.println("7. BORRADO TOTAL (Reset de fabrica)");
            System.out.println("0. Salir y guardar cambios");

            try {
                // Rango de opciones: 0 a 7
                opcion = ValidadorEntrada.leerEntero(scanner, "Selecciona una opcion: ", 0, 7);

                switch (opcion) {
                    case 1:
                        System.out.println("\n--- CATALOGO COMPLETO ---");

                        // Si la RAM está vacía (ej: después de un borrado total)...
                        if (bibliotecaController.getCatalogoGlobal() == null || bibliotecaController.getCatalogoGlobal().isEmpty()) {
                            System.out.println("El catalogo esta vacio en memoria. Intentando recuperar desde disco...");

                            bibliotecaController.cargarCatalogoDesdeFichero();

                            // Si tras intentar el disco sigue vacía...
                            if (bibliotecaController.getCatalogoGlobal() == null || bibliotecaController.getCatalogoGlobal().isEmpty()) {
                                System.out.println("No hay datos en el disco duro. Conectando a la API...");
                                bibliotecaController.cargarCatalogoDesdeAPI();
                            }
                        }


                        bibliotecaController.imprimirListaLibros(bibliotecaController.getCatalogoGlobal());
                        break;

                    case 2:
                        bibliotecaController.anadirAFavoritosPorId(scanner);
                        break;

                    case 3:
                        System.out.println("\n--- MIS FAVORITOS ---");


                        bibliotecaController.imprimirListaLibros(bibliotecaController.getListaFavoritos());
                        break;

                    case 4:
                        bibliotecaController.borrarFavoritoPorId(scanner);
                        break;

                    case 5:
                        System.out.println("\n--- REINICIO DE FAVORITOS ---");
                        bibliotecaController.reiniciarFavoritos();
                        break;

                    case 6:
                        System.out.println("\n--- REINICIO DE CATALOGO ---");
                        bibliotecaController.reiniciarColeccion();
                        break;

                    case 7:
                        System.out.println("\n!!! PELIGRO: VAS A BORRAR TODOS LOS DATOS !!!");
                        System.out.print("¿Estas seguro de continuar? (S/N): ");

                        String confirmar = scanner.nextLine().trim().toUpperCase();

                        if (confirmar.equals("S")) {
                            System.out.println("Iniciando borrado...");
                            bibliotecaController.reiniciarFavoritos();
                            bibliotecaController.reiniciarColeccion();
                            System.out.println("El sistema ha sido restablecido por completo.");
                        } else {
                            System.out.println("Operacion cancelada. Tus datos estan a salvo.");
                        }
                        break;

                    case 0:
                        System.out.println("\nCerrando aplicacion...");
                        bibliotecaController.guardarCambiosYSalir();
                        break;
                }

            } catch (Exception e) {
                System.out.println("Error inesperado en el menu principal.");
                // Limpiamos el buffer del scanner en caso de error grave
                if (scanner.hasNext()) {
                    scanner.next();
                }
            }

        } while (opcion != 0);

        scanner.close();
    }
}