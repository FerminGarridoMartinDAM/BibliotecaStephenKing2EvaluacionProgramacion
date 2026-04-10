package org.example.bibliotecaStephenKing.model;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@AllArgsConstructor
public class Biblioteca {


    private List<Libro> catalogoGlobal;
    private List<Libro> listaFavoritos;

    // Mantenemos el constructor vacio de forma manual en lugar de usar @NoArgsConstructor
    // Esto es un truco defensivo para inicializar las listas vacias y evitar el  NullPointerException
    public Biblioteca() {
        this.catalogoGlobal = new ArrayList<>();
        this.listaFavoritos = new ArrayList<>();
    }
}