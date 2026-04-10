package org.example.bibliotecaStephenKing.model;

import com.google.gson.annotations.SerializedName;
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

    // Acepta "year", "Year" o "YEAR"
    @SerializedName(value = "year", alternate = {"Year", "YEAR"})
    private int Year;

    @SerializedName(value = "title", alternate = {"Title", "TITLE"})
    private String Title;

    private String handle;

    @SerializedName(value = "publisher", alternate = {"Publisher", "PUBLISHER"})
    private String Publisher;

    private String ISBN;

    @SerializedName(value = "pages", alternate = {"Pages", "PAGES"})
    private int Pages;

    // El escudo final para las notas
    @SerializedName(value = "notes", alternate = {"Notes", "NOTES"})
    private List<String> notes;

    private String created_at;

    private List<Villano> villains;

    @Override
    public String toString() {
        return Title + " (" + Year + ")";
    }
}