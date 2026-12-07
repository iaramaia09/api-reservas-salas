package br.com.reservas.dto;

import java.time.LocalDateTime;

import br.com.reservas.model.Reserva;
import br.com.reservas.model.Sala;
import br.com.reservas.model.StatusReserva;
import com.fasterxml.jackson.annotation.JsonInclude;

public record ReservaSaida(Long id, String responsavel, String emailResponsavel,
                           int quantidadeParticipantes, LocalDateTime dataHoraInicio,
                           LocalDateTime dataHoraFim, String finalidade, StatusReserva status,
                           SalaAssociada sala) {
    public static ReservaSaida de(Reserva reserva, boolean incluirLocalizacao) {
        Sala sala = reserva.getSala();
        return new ReservaSaida(reserva.getId(), reserva.getResponsavel(), reserva.getEmailResponsavel(),
                reserva.getQuantidadeParticipantes(), reserva.getDataHoraInicio(), reserva.getDataHoraFim(),
                reserva.getFinalidade(), reserva.getStatus(),
                new SalaAssociada(sala.getId(), sala.getNome(), incluirLocalizacao ? sala.getLocalizacao() : null));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SalaAssociada(Long id, String nome, String localizacao) {}
}
