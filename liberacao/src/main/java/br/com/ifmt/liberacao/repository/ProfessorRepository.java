package br.com.ifmt.liberacao.repository;

import br.com.ifmt.liberacao.model.Professor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfessorRepository extends JpaRepository<Professor, Long> {

    Optional<Professor> findByCodigoIgnoreCase(String codigo);
}
