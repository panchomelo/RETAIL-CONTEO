package cl.rinconsur.retail.repository;

import cl.rinconsur.retail.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    List<User> findAllByOrderByNameAsc();

    Optional<User> findByEmailAndPasswordAndActivoTrue(String email, String password);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Integer id);
}
