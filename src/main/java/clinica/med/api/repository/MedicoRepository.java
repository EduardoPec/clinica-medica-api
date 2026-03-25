package clinica.med.api.repository;

import clinica.med.api.model.Medico;
import clinica.med.api.model.enums.Especialidade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    Page<Medico> findAllByAtivoTrue(Pageable paginacao);

    @Query(value = """
            SELECT m FROM Medico m
            WHERE m.ativo = true
            AND m.especialidade = :especialidade
            AND m NOT IN (
                SELECT c.medico FROM Consulta c
                WHERE c.data = :data
                AND c.motivoCancelamento is null
            )
            ORDER BY function('RANDOM')
            """)
    Page<Medico> escolherMedicoAleatorioLivreNaData(@Param("especialidade") Especialidade especialidade, @Param("data") LocalDateTime data, Pageable pageable);

    @Query("""
            SELECT m.ativo
            FROM Medico m
            WHERE m.id = :id
            """)
    Boolean findByAtivoById(Long id);
}
