package cl.rinconsur.retail.service;

import cl.rinconsur.retail.exception.BadRequestException;
import cl.rinconsur.retail.exception.ConflictException;
import cl.rinconsur.retail.exception.ResourceNotFoundException;
import cl.rinconsur.retail.exception.UnauthorizedException;
import cl.rinconsur.retail.model.LoginResponse;
import cl.rinconsur.retail.model.Rol;
import cl.rinconsur.retail.model.User;
import cl.rinconsur.retail.repository.RegistroRepository;
import cl.rinconsur.retail.repository.RolRepository;
import cl.rinconsur.retail.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;
    private final RolRepository rolRepository;
    private final RegistroRepository registroRepository;

    public UserService(UserRepository repository,
                       RolRepository rolRepository,
                       RegistroRepository registroRepository) {
        this.repository = repository;
        this.rolRepository = rolRepository;
        this.registroRepository = registroRepository;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return repository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public User findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(String email, String password) {
        User user = repository.findByEmailAndPasswordAndActivoTrue(email, password)
                .orElseThrow(() -> new UnauthorizedException("Email o contrasena incorrectos"));
        String rolNombre = rolRepository.findById(user.getRolId())
                .map(Rol::getRol)
                .orElse("Operador");
        return new LoginResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getProfileImageUri(),
                user.getRolId(),
                user.getActivo(),
                rolNombre
        );
    }

    @Transactional
    public User create(User data) {
        if (repository.existsByEmailIgnoreCase(data.getEmail())) {
            throw new ConflictException("El email ya esta registrado: " + data.getEmail());
        }
        validarRol(data.getRolId());
        validarPassword(data.getPassword(), true);
        data.setId(null);
        if (data.getActivo() == null) data.setActivo(true);
        return repository.save(data);
    }

    @Transactional
    public User update(Integer id, User data) {
        User user = findById(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(data.getEmail(), id)) {
            throw new ConflictException("El email ya esta registrado: " + data.getEmail());
        }
        validarRol(data.getRolId());
        user.setName(data.getName());
        user.setEmail(data.getEmail());
        user.setProfileImageUri(data.getProfileImageUri());
        user.setRolId(data.getRolId());
        if (data.getActivo() != null) user.setActivo(data.getActivo());
        if (data.getPassword() != null && !data.getPassword().isBlank()) {
            validarPassword(data.getPassword(), false);
            user.setPassword(data.getPassword());
        }
        return repository.save(user);
    }

    @Transactional
    public User setActivo(Integer id, Boolean activo) {
        User user = findById(id);
        user.setActivo(activo);
        return repository.save(user);
    }

    @Transactional
    public void delete(Integer id) {
        User user = findById(id);
        registroRepository.clearUsuario(id);
        repository.delete(user);
    }

    private void validarRol(Integer rolId) {
        if (rolId == null || !rolRepository.existsById(rolId)) {
            throw new ResourceNotFoundException("Rol no encontrado: " + rolId);
        }
    }

    private void validarPassword(String password, boolean obligatoria) {
        if (password == null || password.isBlank()) {
            if (obligatoria) {
                throw new BadRequestException("La contrasena es obligatoria");
            }
            return;
        }
        if (password.length() < 8
                || !password.matches(".*[A-Z].*")
                || !password.matches(".*\\d.*")) {
            throw new BadRequestException(
                    "La contrasena debe tener minimo 8 caracteres, con mayuscula y numero"
            );
        }
    }
}
