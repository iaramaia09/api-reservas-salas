package br.com.reservas.controller;

import java.util.List;
import javax.validation.Valid;

import br.com.reservas.dto.SalaEntrada;
import br.com.reservas.dto.SalaSaida;
import br.com.reservas.service.SalaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/salas")
public class SalaController {
    private final SalaService salas;

    public SalaController(SalaService salas) {
        this.salas = salas;
    }

    @PostMapping
    public ResponseEntity<SalaSaida> cadastrar(@Valid @RequestBody SalaEntrada entrada) {
        SalaSaida sala = salas.cadastrar(entrada);
        var localizacao = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(sala.id()).toUri();
        return ResponseEntity.created(localizacao).body(sala);
    }

    @GetMapping
    public List<SalaSaida> listar() {
        return salas.listar();
    }

    @GetMapping("/{id}")
    public SalaSaida buscar(@PathVariable Long id) {
        return salas.buscar(id);
    }
}
