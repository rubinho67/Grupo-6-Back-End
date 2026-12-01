package br.com.ifmt.liberacao.service;

import br.com.ifmt.liberacao.DTO.SecretariaDTO;
import br.com.ifmt.liberacao.model.Secretaria;
import br.com.ifmt.liberacao.model.Turma;
import br.com.ifmt.liberacao.repository.SecretariaRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class SecretariaService {

    @Autowired
    private SecretariaRepository repository;

    @Autowired
    private DepartamentoService departamentoService;

    public List<Secretaria> listar() {
        return repository.findAll(Sort.by("nome"));
    }

    public Secretaria buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Secretaria não encontrado(a)."));
    }

    public void excluir(Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException("Não é possível excluir: existem registros vinculados a este item (liberações emitidas).");
        }
    }

    public SecretariaDTO buscarPorId(Long id) {
        Secretaria s = buscarEntidade(id);
        SecretariaDTO dto = new SecretariaDTO();
        dto.setId(s.getId());
        dto.setCodigo(s.getCodigo());
        dto.setNome(s.getNome());
        dto.setTelefone(s.getTelefone());
        dto.setEmail(s.getEmail());
        dto.setDepartamentoId(s.getDepartamento() == null ? null : s.getDepartamento().getId());
        return dto;
    }

    public Secretaria salvar(SecretariaDTO dto) {
        String codigo = Validacao.texto(dto.getCodigo(), "ID do atendente");
        String nome = Validacao.texto(dto.getNome(), "Nome completo");
        repository.findByCodigoIgnoreCase(codigo).ifPresent(outro -> {
            if (!outro.getId().equals(dto.getId())) {
                throw new RegraNegocioException("Já existe um atendente com esse ID.");
            }
        });
        Secretaria s = dto.getId() == null ? new Secretaria() : buscarEntidade(dto.getId());
        s.setCodigo(codigo);
        s.setNome(nome);
        s.setCargo("Secretaria");
        s.setTelefone(Validacao.opcional(dto.getTelefone()));
        s.setEmail(Validacao.opcional(dto.getEmail()));
        s.setDepartamento(dto.getDepartamentoId() == null ? null : departamentoService.buscarEntidade(dto.getDepartamentoId()));
        return repository.save(s);
    }
}
