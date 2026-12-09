
package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class SyncViajesRequestDTO {

    @JsonProperty("dispositivo_id")
    private String dispositivoId;

    @JsonProperty("Turistas")
    private List<TuristaDTO> turistas;

    @JsonProperty("Estancias")
    private List<EstanciaDTO> estancias;

    @JsonProperty("ViajesContratados")
    private List<ViajeContratadoDTO> viajesContratados;

    @JsonProperty("VuelosTurista")
    private List<VueloTuristaDTO> vuelosTurista;

    public String getDispositivoId() {
        return dispositivoId;
    }

    public void setDispositivoId(String dispositivoId) {
        this.dispositivoId = dispositivoId;
    }

    public List<TuristaDTO> getTuristas() {
        return turistas;
    }

    public void setTuristas(List<TuristaDTO> turistas) {
        this.turistas = turistas;
    }

    public List<EstanciaDTO> getEstancias() {
        return estancias;
    }

    public void setEstancias(List<EstanciaDTO> estancias) {
        this.estancias = estancias;
    }

    public List<ViajeContratadoDTO> getViajesContratados() {
        return viajesContratados;
    }

    public void setViajesContratados(List<ViajeContratadoDTO> viajesContratados) {

        this.viajesContratados = viajesContratados;
    }

    public List<VueloTuristaDTO> getVuelosTurista() {
        return vuelosTurista;
    }

    public void setVuelosTurista(List<VueloTuristaDTO> vuelosTurista) {

        this.vuelosTurista = vuelosTurista;
    }
}
