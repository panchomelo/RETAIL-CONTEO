package cl.rinconsur.retail.controller;

import cl.rinconsur.retail.model.Rol;
import cl.rinconsur.retail.service.RolService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RolController {

    private final RolService service;

    public RolController(RolService service) {
        this.service = service;
    }

    @GetMapping
    public List<Rol> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Rol getById(@PathVariable Integer id) {
        return service.findById(id);
    }
}
