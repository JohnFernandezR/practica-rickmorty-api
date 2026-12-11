package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LostCharacterDTO {

    private int id;
    private String nombre;
    private String genero;

    @JsonProperty("ubicacion_actual")
    private String ubicacionActual;

    private int episodios;

    public LostCharacterDTO() {
    }

    public LostCharacterDTO(int id, String nombre, String genero, String ubicacionActual, int episodios) {
        this.id = id;
        this.nombre = nombre;
        this.genero = genero;
        this.ubicacionActual = ubicacionActual;
        this.episodios = episodios;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getUbicacionActual() {
        return ubicacionActual;
    }

    public void setUbicacionActual(String ubicacionActual) {
        this.ubicacionActual = ubicacionActual;
    }

    public int getEpisodios() {
        return episodios;
    }

    public void setEpisodios(int episodios) {
        this.episodios = episodios;
    }
}