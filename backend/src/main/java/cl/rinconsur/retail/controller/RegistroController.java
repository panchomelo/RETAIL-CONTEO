package cl.rinconsur.retail.controller;

import cl.rinconsur.retail.model.Registro;
import cl.rinconsur.retail.service.RegistroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/registros")
public class RegistroController {

    private final RegistroService service;

    public RegistroController(RegistroService service) {
        this.service = service;
    }

    @GetMapping
    public List<Registro> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Registro getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<Registro> create(@Valid @RequestBody Registro registro) {
        Registro created = service.create(registro);
        return ResponseEntity.created(URI.create("/api/registros/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Registro update(@PathVariable Integer id, @Valid @RequestBody Registro registro) {
        return service.update(id, registro);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
