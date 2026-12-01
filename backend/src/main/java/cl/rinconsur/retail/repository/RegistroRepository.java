package cl.rinconsur.retail.repository;

import cl.rinconsur.retail.model.Registro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RegistroRepository extends JpaRepository<Registro, Integer> {

    List<Registro> findAllByOrderByFechaHoraDescIdAsc();

    /**
     * Al eliminar un usuario, sus registros historicos se conservan con
     * creadoPor pero pierden la FK. Equivale al ON DELETE SET NULL de Room.
     */
    @Modifying
    @Query("update Registro r set r.usuarioId = null where r.usuarioId = :usuarioId")
    int clearUsuario(@Param("usuarioId") Integer usuarioId);
}
