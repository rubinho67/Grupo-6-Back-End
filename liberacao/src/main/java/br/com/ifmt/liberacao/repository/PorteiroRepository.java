package br.com.ifmt.liberacao.repository;

import br.com.ifmt.liberacao.model.Porteiro;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PorteiroRepository extends JpaRepository<Porteiro, Long> {

    Optional<Porteiro> findByCodigoIgnoreCase(String codigo);
}
