package br.com.ifmt.liberacao.service;

import br.com.ifmt.liberacao.DTO.DepartamentoDTO;
import br.com.ifmt.liberacao.model.Departamento;
import br.com.ifmt.liberacao.model.Turma;
import br.com.ifmt.liberacao.repository.DepartamentoRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class DepartamentoService {

    @Autowired
    private DepartamentoRepository repository;

    public List<Departamento> listar() {
        return repository.findAll(Sort.by("nome"));
    }

    public Departamento buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Departamento não encontrado(a)."));
    }

    public void excluir(Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException("Não é possível excluir: existem registros vinculados a este item (cursos, professores ou secretarias).");
        }
    }

    public DepartamentoDTO buscarPorId(Long id) {
        Departamento d = buscarEntidade(id);
        DepartamentoDTO dto = new DepartamentoDTO();
        dto.setId(d.getId());
        dto.setNome(d.getNome());
        dto.setSigla(d.getSigla());
        return dto;
    }

    public Departamento salvar(DepartamentoDTO dto) {
        String nome = Validacao.texto(dto.getNome(), "Nome");
        repository.findByNomeIgnoreCase(nome).ifPresent(outro -> {
            if (!outro.getId().equals(dto.getId())) {
                throw new RegraNegocioException("Já existe um departamento com esse nome.");
            }
        });
        Departamento d = dto.getId() == null ? new Departamento() : buscarEntidade(dto.getId());
        d.setNome(nome);
        d.setSigla(Validacao.opcional(dto.getSigla()));
        return repository.save(d);
    }
}
