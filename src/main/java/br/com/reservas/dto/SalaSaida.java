package br.com.reservas.dto;

import br.com.reservas.model.Sala;

public record SalaSaida(Long id, String nome, String localizacao, int capacidade, boolean ativa) {
    public static SalaSaida de(Sala sala) {
        return new SalaSaida(sala.getId(), sala.getNome(), sala.getLocalizacao(), sala.getCapacidade(), sala.isAtiva());
    }
}
