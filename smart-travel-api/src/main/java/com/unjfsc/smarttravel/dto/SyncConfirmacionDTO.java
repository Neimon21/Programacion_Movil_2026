package com.unjfsc.smarttravel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SyncConfirmacionDTO(

        @JsonProperty("tipo_entidad")
        String tipoEntidad,

        @JsonProperty("id_local")
        Integer idLocal,

        @JsonProperty("id_remoto")
        Integer idRemoto

) {
}
