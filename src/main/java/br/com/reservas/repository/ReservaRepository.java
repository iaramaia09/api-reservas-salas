package br.com.reservas.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import javax.persistence.LockModeType;

import br.com.reservas.model.Reserva;
import br.com.reservas.model.StatusReserva;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Reserva> findReservaById(Long id);

    @Query("""
            select case when count(r) > 0 then true else false end
            from Reserva r
            where r.sala.id = :salaId and r.status = :status
              and r.dataHoraInicio < :fim and r.dataHoraFim > :inicio
              and (:excluirId is null or r.id <> :excluirId)
            """)
    boolean existeConflito(@Param("salaId") Long salaId, @Param("status") StatusReserva status,
                           @Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim,
                           @Param("excluirId") Long excluirId);

    @EntityGraph(attributePaths = "sala")
    @Query("""
            select r from Reserva r
            where (:salaId is null or r.sala.id = :salaId)
              and (:status is null or r.status = :status)
            order by r.id
            """)
    List<Reserva> listar(@Param("salaId") Long salaId, @Param("status") StatusReserva status);
}
