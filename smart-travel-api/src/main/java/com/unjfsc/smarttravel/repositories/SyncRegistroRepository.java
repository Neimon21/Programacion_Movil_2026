
package com.unjfsc.smarttravel.repositories;

import com.unjfsc.smarttravel.entities.SyncRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SyncRegistroRepository extends JpaRepository<SyncRegistro, Long> {

    Optional<SyncRegistro>
    findByUsuarioAndDispositivoIdAndTipoEntidadAndIdLocal(String usuario,
            String dispositivoId, String tipoEntidad, Integer idLocal);

    List<SyncRegistro> findByUsuarioAndDispositivoId(String usuario, String dispositivoId);
}
