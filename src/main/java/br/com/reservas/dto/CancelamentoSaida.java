package br.com.reservas.dto;

import br.com.reservas.model.StatusReserva;

public record CancelamentoSaida(Long id, String responsavel, StatusReserva status) {}
