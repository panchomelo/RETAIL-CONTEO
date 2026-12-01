package cl.rinconsur.retail.repository;

import cl.rinconsur.retail.model.Acceso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccesoRepository extends JpaRepository<Acceso, Integer> {
    List<Acceso> findAllByOrderByIdAsc();
}
