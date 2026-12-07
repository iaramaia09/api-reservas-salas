package br.com.reservas.service;

import java.util.List;

import br.com.reservas.dto.CancelamentoSaida;
import br.com.reservas.dto.ReservaEntrada;
import br.com.reservas.dto.ReservaSaida;
import br.com.reservas.model.Reserva;
import br.com.reservas.model.Sala;
import br.com.reservas.model.StatusReserva;
import br.com.reservas.repository.ReservaRepository;
import br.com.reservas.repository.SalaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static br.com.reservas.model.StatusReserva.AGENDADA;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class ReservaService {
    private final ReservaRepository reservas;
    private final SalaRepository salas;

    public ReservaService(ReservaRepository reservas, SalaRepository salas) {
        this.reservas = reservas;
        this.salas = salas;
    }

    @Transactional
    public ReservaSaida cadastrar(ReservaEntrada entrada) {
        Sala sala = validar(entrada, AGENDADA, null);
        Reserva reserva = new Reserva(entrada.responsavel(), entrada.emailResponsavel(),
                entrada.quantidadeParticipantes(), entrada.dataHoraInicio(), entrada.dataHoraFim(),
                entrada.finalidade(), sala);
        return ReservaSaida.de(reservas.save(reserva), true);
    }

    public List<ReservaSaida> listar(Long salaId, StatusReserva status) {
        return reservas.listar(salaId, status).stream().map(reserva -> ReservaSaida.de(reserva, false)).toList();
    }

    public ReservaSaida buscar(Long id) {
        Reserva reserva = reservas.findById(id).orElseThrow(this::reservaNaoEncontrada);
        return ReservaSaida.de(reserva, true);
    }

    @Transactional
    public ReservaSaida atualizar(Long id, ReservaEntrada entrada) {
        Reserva reserva = reservas.findReservaById(id).orElseThrow(this::reservaNaoEncontrada);
        Sala sala = validar(entrada, reserva.getStatus(), reserva.getId());
        reserva.atualizar(entrada.responsavel(), entrada.emailResponsavel(), entrada.quantidadeParticipantes(),
                entrada.dataHoraInicio(), entrada.dataHoraFim(), entrada.finalidade(), sala);
        return ReservaSaida.de(reserva, true);
    }

    @Transactional
    public CancelamentoSaida cancelar(Long id) {
        Reserva reserva = reservas.findReservaById(id).orElseThrow(this::reservaNaoEncontrada);
        switch (reserva.getStatus()) {
            case CANCELADA -> throw new ResponseStatusException(CONFLICT, "A reserva já está cancelada.");
            case CONCLUIDA -> throw new ResponseStatusException(CONFLICT, "Uma reserva concluída não pode ser cancelada.");
            case AGENDADA -> reserva.cancelar();
        }
        return new CancelamentoSaida(reserva.getId(), reserva.getResponsavel(), reserva.getStatus());
    }

    private Sala validar(ReservaEntrada entrada, StatusReserva status, Long excluirId) {
        if (!entrada.dataHoraInicio().isBefore(entrada.dataHoraFim())) {
            throw new ResponseStatusException(BAD_REQUEST, "O início deve ser anterior ao término.");
        }

        // Serializa a verificação e a gravação de reservas para a mesma sala.
        Sala sala = salas.findSalaById(entrada.salaId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Sala não encontrada."));
        if (!sala.isAtiva()) {
            throw new ResponseStatusException(CONFLICT, "A sala está inativa.");
        }
        if (entrada.quantidadeParticipantes() > sala.getCapacidade()) {
            throw new ResponseStatusException(BAD_REQUEST, "A quantidade de participantes excede a capacidade da sala.");
        }
        if (status == AGENDADA && reservas.existeConflito(sala.getId(), AGENDADA,
                entrada.dataHoraInicio(), entrada.dataHoraFim(), excluirId)) {
            throw new ResponseStatusException(CONFLICT, "Já existe uma reserva agendada para a sala nesse período.");
        }
        return sala;
    }

    private ResponseStatusException reservaNaoEncontrada() {
        return new ResponseStatusException(NOT_FOUND, "Reserva não encontrada.");
    }
}
