package br.com.ifmt.liberacao.service;

import br.com.ifmt.liberacao.DTO.PorteiroDTO;
import br.com.ifmt.liberacao.model.Porteiro;
import br.com.ifmt.liberacao.model.Turma;
import br.com.ifmt.liberacao.repository.PorteiroRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class PorteiroService {

    @Autowired
    private PorteiroRepository repository;

    public List<Porteiro> listar() {
        return repository.findAll(Sort.by("nome"));
    }

    public Porteiro buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Porteiro não encontrado(a)."));
    }

    public void excluir(Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException("Não é possível excluir: existem registros vinculados a este item (liberações confirmadas).");
        }
    }

    public PorteiroDTO buscarPorId(Long id) {
        Porteiro p = buscarEntidade(id);
        PorteiroDTO dto = new PorteiroDTO();
        dto.setId(p.getId());
        dto.setCodigo(p.getCodigo());
        dto.setNome(p.getNome());
        dto.setTelefone(p.getTelefone());
        return dto;
    }

    public Porteiro salvar(PorteiroDTO dto) {
        String codigo = Validacao.texto(dto.getCodigo(), "ID do porteiro");
        String nome = Validacao.texto(dto.getNome(), "Nome completo");
        repository.findByCodigoIgnoreCase(codigo).ifPresent(outro -> {
            if (!outro.getId().equals(dto.getId())) {
                throw new RegraNegocioException("Já existe um porteiro com esse ID.");
            }
        });
        Porteiro p = dto.getId() == null ? new Porteiro() : buscarEntidade(dto.getId());
        p.setCodigo(codigo);
        p.setNome(nome);
        p.setCargo("Porteiro");
        p.setTelefone(Validacao.opcional(dto.getTelefone()));
        return repository.save(p);
    }
}
