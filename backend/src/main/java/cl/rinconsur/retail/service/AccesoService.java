package cl.rinconsur.retail.service;

import cl.rinconsur.retail.exception.ResourceNotFoundException;
import cl.rinconsur.retail.model.Acceso;
import cl.rinconsur.retail.repository.AccesoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccesoService {

    private final AccesoRepository repository;

    public AccesoService(AccesoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Acceso> findAll() {
        return repository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Acceso findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Acceso no encontrado: " + id));
    }
}
