package br.com.reservas.service;

import java.util.List;

import br.com.reservas.dto.SalaEntrada;
import br.com.reservas.dto.SalaSaida;
import br.com.reservas.model.Sala;
import br.com.reservas.repository.SalaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class SalaService {
    private final SalaRepository salas;

    public SalaService(SalaRepository salas) {
        this.salas = salas;
    }

    @Transactional
    public SalaSaida cadastrar(SalaEntrada entrada) {
        Sala sala = new Sala(entrada.nome(), entrada.localizacao(), entrada.capacidade(), entrada.ativa());
        return SalaSaida.de(salas.save(sala));
    }

    public List<SalaSaida> listar() {
        return salas.findAll(Sort.by("id")).stream().map(SalaSaida::de).toList();
    }

    public SalaSaida buscar(Long id) {
        return salas.findById(id).map(SalaSaida::de)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Sala não encontrada."));
    }
}
