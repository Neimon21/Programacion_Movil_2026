package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.unjfsc.smarttravel.entities.Vuelo;

import java.time.format.DateTimeFormatter;

public class VueloDTO {

    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    @JsonProperty("NumeroVuelo")
    private Integer numeroVuelo;

    @JsonProperty("FechaVuelo")
    private String fechaVuelo;

    @JsonProperty("HoraVuelo")
    private String horaVuelo;

    @JsonProperty("OrigenVuelo")
    private String origenVuelo;

    @JsonProperty("DestinoVuelo")
    private String destinoVuelo;

    @JsonProperty("PlazasTotales")
    private Integer plazasTotales;

    @JsonProperty("PlazasTurista")
    private Integer plazasTurista;

    public static VueloDTO fromEntity(Vuelo v) {
        VueloDTO dto = new VueloDTO();
        dto.numeroVuelo = v.getNumeroVuelo();
        dto.fechaVuelo = v.getFechaVuelo() != null ? v.getFechaVuelo().toString() : "";
        dto.horaVuelo = v.getHoraVuelo() != null ? v.getHoraVuelo().format(HORA_FMT) : "";
        dto.origenVuelo = v.getOrigenVuelo();
        dto.destinoVuelo = v.getDestinoVuelo();
        dto.plazasTotales = v.getPlazasTotales();
        dto.plazasTurista = v.getPlazasTurista();
        return dto;
    }

    public Integer getNumeroVuelo() { return numeroVuelo; }
    public void setNumeroVuelo(Integer numeroVuelo) { this.numeroVuelo = numeroVuelo; }

    public String getFechaVuelo() { return fechaVuelo; }
    public void setFechaVuelo(String fechaVuelo) { this.fechaVuelo = fechaVuelo; }

    public String getHoraVuelo() { return horaVuelo; }
    public void setHoraVuelo(String horaVuelo) { this.horaVuelo = horaVuelo; }

    public String getOrigenVuelo() { return origenVuelo; }
    public void setOrigenVuelo(String origenVuelo) { this.origenVuelo = origenVuelo; }

    public String getDestinoVuelo() { return destinoVuelo; }
    public void setDestinoVuelo(String destinoVuelo) { this.destinoVuelo = destinoVuelo; }

    public Integer getPlazasTotales() { return plazasTotales; }
    public void setPlazasTotales(Integer plazasTotales) { this.plazasTotales = plazasTotales; }

    public Integer getPlazasTurista() { return plazasTurista; }
    public void setPlazasTurista(Integer plazasTurista) { this.plazasTurista = plazasTurista; }
}
