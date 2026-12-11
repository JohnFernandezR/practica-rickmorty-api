package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public class LocationCensusDTO {

    private int id;
    private String nombre;
    private String tipo;
    private String dimension;

    @JsonProperty("total_residentes")
    private int totalResidentes;

    @JsonProperty("estado_residentes")
    private Map<String, Integer> estadoResidentes;

    public LocationCensusDTO() {
    }

    public LocationCensusDTO(int id, String nombre, String tipo, String dimension,
                             int totalResidentes, Map<String, Integer> estadoResidentes) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.dimension = dimension;
        this.totalResidentes = totalResidentes;
        this.estadoResidentes = estadoResidentes;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDimension() {
        return dimension;
    }

    public void setDimension(String dimension) {
        this.dimension = dimension;
    }

    public int getTotalResidentes() {
        return totalResidentes;
    }

    public void setTotalResidentes(int totalResidentes) {
        this.totalResidentes = totalResidentes;
    }

    public Map<String, Integer> getEstadoResidentes() {
        return estadoResidentes;
    }

    public void setEstadoResidentes(Map<String, Integer> estadoResidentes) {
        this.estadoResidentes = estadoResidentes;
    }
}