package cl.rinconsur.retail.service;

import cl.rinconsur.retail.exception.ResourceNotFoundException;
import cl.rinconsur.retail.model.Registro;
import cl.rinconsur.retail.repository.AccesoRepository;
import cl.rinconsur.retail.repository.RegistroRepository;
import cl.rinconsur.retail.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegistroService {

    private final RegistroRepository repository;
    private final AccesoRepository accesoRepository;
    private final UserRepository userRepository;

    public RegistroService(RegistroRepository repository,
                           AccesoRepository accesoRepository,
                           UserRepository userRepository) {
        this.repository = repository;
        this.accesoRepository = accesoRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Registro> findAll() {
        return repository.findAllByOrderByFechaHoraDescIdAsc();
    }

    @Transactional(readOnly = true)
    public Registro findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro no encontrado: " + id));
    }

    @Transactional
    public Registro create(Registro data) {
        validarAcceso(data.getAccesoId());
        validarUsuario(data.getUsuarioId());
        data.setId(null);
        if (data.getEsPrincipal() == null) data.setEsPrincipal(false);
        return repository.save(data);
    }

    @Transactional
    public Registro update(Integer id, Registro data) {
        Registro registro = findById(id);
        validarAcceso(data.getAccesoId());
        if (data.getUsuarioId() != null) validarUsuario(data.getUsuarioId());

        registro.setAccesoId(data.getAccesoId());
        registro.setFechaHora(data.getFechaHora());
        registro.setTipo(data.getTipo());
        registro.setSexo(data.getSexo());
        registro.setRangoEtario(data.getRangoEtario());
        if (data.getUsuarioId() != null) registro.setUsuarioId(data.getUsuarioId());
        return repository.save(registro);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    private void validarAcceso(Integer accesoId) {
        if (accesoId == null || !accesoRepository.existsById(accesoId)) {
            throw new ResourceNotFoundException("Acceso no encontrado: " + accesoId);
        }
    }

    private void validarUsuario(Integer usuarioId) {
        if (usuarioId != null && !userRepository.existsById(usuarioId)) {
            throw new ResourceNotFoundException("Usuario no encontrado: " + usuarioId);
        }
    }
}
