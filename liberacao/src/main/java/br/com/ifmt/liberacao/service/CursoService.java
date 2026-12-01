package br.com.ifmt.liberacao.service;

import br.com.ifmt.liberacao.DTO.CursoDTO;
import br.com.ifmt.liberacao.model.Curso;
import br.com.ifmt.liberacao.model.Turma;
import br.com.ifmt.liberacao.repository.CursoRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class CursoService {

    @Autowired
    private CursoRepository repository;

    @Autowired
    private DepartamentoService departamentoService;

    public List<Curso> listar() {
        return repository.findAll(Sort.by("nome"));
    }

    public Curso buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Curso não encontrado(a)."));
    }

    public void excluir(Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException("Não é possível excluir: existem registros vinculados a este item (turmas).");
        }
    }

    public CursoDTO buscarPorId(Long id) {
        Curso c = buscarEntidade(id);
        CursoDTO dto = new CursoDTO();
        dto.setId(c.getId());
        dto.setNome(c.getNome());
        dto.setDepartamentoId(c.getDepartamento().getId());
        return dto;
    }

    public Curso salvar(CursoDTO dto) {
        String nome = Validacao.texto(dto.getNome(), "Nome do curso");
        Validacao.obrigatorio(dto.getDepartamentoId(), "Departamento");
        Curso c = dto.getId() == null ? new Curso() : buscarEntidade(dto.getId());
        c.setNome(nome);
        c.setDepartamento(departamentoService.buscarEntidade(dto.getDepartamentoId()));
        return repository.save(c);
    }
}
