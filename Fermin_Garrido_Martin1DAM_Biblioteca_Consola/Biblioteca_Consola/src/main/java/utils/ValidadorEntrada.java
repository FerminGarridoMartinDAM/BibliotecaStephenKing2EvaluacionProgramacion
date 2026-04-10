package utils;

import java.util.Scanner;

/* ========================================================================================
 * GUÍA DE ESTUDIO: VALIDADOR DE ENTRADA (UTILIDAD DE SEGURIDAD)
 * ========================================================================================
 * Clase de herramientas estaticas. Actua como un filtro defensivo "portero" para
 * evitar que el programa explote (crashee) si el usuario introduce letras u
 * otros caracteres invalidos cuando se le pide un numero.
 * ======================================================================================== */
public class ValidadorEntrada {
    // 1-> Metodo estatico: accesible desde cualquier clase sin necesidad de instanciar (new ValidadorEntrada())
    public static int leerEntero(Scanner scanner, String mensaje, int min, int max) {
        int numero = -1;
        boolean valido = false;

        while (!valido) {
            try {
                System.out.print(mensaje);
                // 2-> Parseo directo para limpiar el buffer del Scanner y evitar saltos fantasma
                numero = Integer.parseInt(scanner.nextLine().trim());

                if (numero >= min && numero <= max) {
                    valido = true;
                } else {
                    System.out.println("Error: Introduce un numero entre " + min + " y " + max);
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Eso no es un numero valido. Intentalo de nuevo.");
            }
        }
        return numero;
    }
}