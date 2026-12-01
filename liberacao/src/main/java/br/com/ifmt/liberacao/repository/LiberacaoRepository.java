package br.com.ifmt.liberacao.repository;

import br.com.ifmt.liberacao.model.Liberacao;
import br.com.ifmt.liberacao.model.StatusLiberacao;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LiberacaoRepository extends JpaRepository<Liberacao, Long> {

    List<Liberacao> findAllByOrderByIdDesc();

    List<Liberacao> findByStatusInOrderByIdDesc(Collection<StatusLiberacao> status);
}
