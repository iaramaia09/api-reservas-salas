package br.com.reservas.repository;

import java.util.Optional;
import javax.persistence.LockModeType;

import br.com.reservas.model.Sala;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface SalaRepository extends JpaRepository<Sala, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Sala> findSalaById(Long id);
}
