package br.com.reservas.dto;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import javax.validation.constraints.*;

public record ReservaEntrada(
        @NotBlank @Size(max = 255) String responsavel,
        @NotBlank @Email @Size(max = 255) String emailResponsavel,
        @NotNull @Positive Integer quantidadeParticipantes,
        @NotNull LocalDateTime dataHoraInicio,
        @NotNull LocalDateTime dataHoraFim,
        @NotBlank @Size(max = 255) String finalidade,
        @NotNull @Positive Long salaId) {

    public ReservaEntrada {
        // O PostgreSQL armazena timestamps com precisão de microssegundos.
        if (dataHoraInicio != null) {
            dataHoraInicio = dataHoraInicio.truncatedTo(ChronoUnit.MICROS);
        }
        if (dataHoraFim != null) {
            dataHoraFim = dataHoraFim.truncatedTo(ChronoUnit.MICROS);
        }
    }
}
