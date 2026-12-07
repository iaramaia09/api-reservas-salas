package br.com.reservas.controller;

import java.util.List;
import javax.validation.Valid;

import br.com.reservas.dto.CancelamentoSaida;
import br.com.reservas.dto.ReservaEntrada;
import br.com.reservas.dto.ReservaSaida;
import br.com.reservas.model.StatusReserva;
import br.com.reservas.service.ReservaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/reservas")
public class ReservaController {
    private final ReservaService reservas;

    public ReservaController(ReservaService reservas) {
        this.reservas = reservas;
    }

    @PostMapping
    public ResponseEntity<ReservaSaida> cadastrar(@Valid @RequestBody ReservaEntrada entrada) {
        ReservaSaida reserva = reservas.cadastrar(entrada);
        var localizacao = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(reserva.id()).toUri();
        return ResponseEntity.created(localizacao).body(reserva);
    }

    @GetMapping
    public List<ReservaSaida> listar(@RequestParam(required = false) Long salaId,
                                    @RequestParam(required = false) StatusReserva status) {
        return reservas.listar(salaId, status);
    }

    @GetMapping("/{id}")
    public ReservaSaida buscar(@PathVariable Long id) {
        return reservas.buscar(id);
    }

    @PutMapping("/{id}")
    public ReservaSaida atualizar(@PathVariable Long id, @Valid @RequestBody ReservaEntrada entrada) {
        return reservas.atualizar(id, entrada);
    }

    @PatchMapping("/{id}/cancelamento")
    public CancelamentoSaida cancelar(@PathVariable Long id) {
        return reservas.cancelar(id);
    }
}
