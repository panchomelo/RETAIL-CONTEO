package cl.rinconsur.retail.repository;

import cl.rinconsur.retail.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolRepository extends JpaRepository<Rol, Integer> {
    List<Rol> findAllByOrderByIdAsc();
}
