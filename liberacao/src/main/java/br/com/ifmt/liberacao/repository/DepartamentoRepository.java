package br.com.ifmt.liberacao.repository;

import br.com.ifmt.liberacao.model.Departamento;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartamentoRepository extends JpaRepository<Departamento, Long> {

    Optional<Departamento> findByNomeIgnoreCase(String nome);
}
