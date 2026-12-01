package cl.rinconsur.retail.controller;

import cl.rinconsur.retail.model.Acceso;
import cl.rinconsur.retail.service.AccesoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accesos")
public class AccesoController {

    private final AccesoService service;

    public AccesoController(AccesoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Acceso> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Acceso getById(@PathVariable Integer id) {
        return service.findById(id);
    }
}
