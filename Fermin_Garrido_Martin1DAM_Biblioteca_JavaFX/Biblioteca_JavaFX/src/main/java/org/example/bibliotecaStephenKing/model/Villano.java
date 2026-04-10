package org.example.bibliotecaStephenKing.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;


@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Villano implements Serializable {
    private String name;
    private String url;

    @Override
    public String toString() {
        return name;
    }
}