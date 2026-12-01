package br.com.ifmt.liberacao.repository;

import br.com.ifmt.liberacao.model.Turma;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TurmaRepository extends JpaRepository<Turma, Long> {

    Optional<Turma> findByNomeIgnoreCase(String nome);
}
