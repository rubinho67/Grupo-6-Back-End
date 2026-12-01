package br.com.ifmt.liberacao.repository;

import br.com.ifmt.liberacao.model.DiaSemana;
import br.com.ifmt.liberacao.model.Horario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    List<Horario> findByTurmaId(Long turmaId);

    List<Horario> findByTurmaIdAndDiaSemana(Long turmaId, DiaSemana diaSemana);

    List<Horario> findByProfessorIdAndDiaSemana(Long professorId, DiaSemana diaSemana);
}
