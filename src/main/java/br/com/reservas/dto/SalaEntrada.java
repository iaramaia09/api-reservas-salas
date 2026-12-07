package br.com.reservas.dto;

import javax.validation.constraints.*;

public record SalaEntrada(
        @NotBlank @Size(max = 255) String nome,
        @NotBlank @Size(max = 255) String localizacao,
        @NotNull @Positive Integer capacidade,
        @NotNull Boolean ativa) {}
