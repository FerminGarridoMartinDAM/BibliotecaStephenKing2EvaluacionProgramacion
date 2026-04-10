package model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Libro implements Serializable {

    private int id;
    private int Year;
    private String Title;
    private String handle;
    private String Publisher;
    private String ISBN;
    private int Pages;
    private List<String> Notes;
    private String created_at;
    private List<Villano> villains;

    @Override
    public String toString() {
        return "ID: " + id + " | Título: " + Title + " (" + Year + ") - " + Pages + " págs.";
    }





    /* ========================================================================================
     * GUÍA DE ESTUDIO: ALTERNATIVA NIVEL 2 PARA COMPARAR OBJETOS
     * ========================================================================================
     * Por defecto, si usamos la instruccion "if (libro1.equals(libro2))", Java compara sus
     * direcciones en la memoria RAM, por lo que siempre dirá que son distintos.
     * * En el mundo profesional, le enseñamos a la clase Libro cómo debe compararse a sí misma
     * sobrescribiendo (Override) los métodos ocultos de Java.
     * ======================================================================================== */

/*
    @Override
    public boolean equals(Object objeto) {
        // 1. Si es literalmente la misma variable en memoria, son iguales (Ahorramos tiempo)
        if (this == objeto) return true;

        // 2. Si el objeto con el que me comparas es nulo o ni siquiera es un Libro, somos distintos
        if (objeto == null || getClass() != objeto.getClass()) return false;

        // 3. Como ya sabemos que es un Libro, lo "transformamos" (Casteo) para poder leer sus datos
        Libro otroLibro = (Libro) objeto;

        // 4. LA REGLA DE ORO: En nuestra logica de negocio, dos libros son exactamente
        // el mismo libro ÚNICAMENTE si tienen el mismo ID numérico.
        return this.id == otroLibro.id;
    }

    // ====================================================================================
    // EL CONTRATO HASHCODE
    // ====================================================================================
    // Regla de Java: Si dos objetos son iguales en el equals(), deben tener el mismo hashCode.
    // El hashCode es un número identificativo que usan las colecciones avanzadas (como HashMap)
    // para ordenar los objetos en "cajones" de memoria hiper-rápidos.
    // Al usar "Integer.hashCode(this.id)", le decimos a Java que use nuestro ID como número
    // de cajón. Si dos libros tienen el ID 19, ambos irán al cajón 19, cumpliendo el contrato.
    // ====================================================================================
    @Override
    public int hashCode() {
        return Integer.hashCode(this.id);
    }
*/
}