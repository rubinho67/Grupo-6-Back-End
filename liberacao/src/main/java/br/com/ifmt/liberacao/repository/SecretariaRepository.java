package br.com.ifmt.liberacao.repository;

import br.com.ifmt.liberacao.model.Secretaria;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SecretariaRepository extends JpaRepository<Secretaria, Long> {

    Optional<Secretaria> findByCodigoIgnoreCase(String codigo);
}
