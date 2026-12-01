package br.com.ifmt.liberacao.service;

import br.com.ifmt.liberacao.DTO.TurmaDTO;
import br.com.ifmt.liberacao.model.Turma;
import br.com.ifmt.liberacao.repository.TurmaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class TurmaService {

    @Autowired
    private TurmaRepository repository;

    @Autowired
    private CursoService cursoService;

    public List<Turma> listar() {
        return repository.findAll(Sort.by("nome"));
    }

    public Turma buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Turma não encontrado(a)."));
    }

    public void excluir(Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException("Não é possível excluir: existem registros vinculados a este item (alunos, horários ou liberações).");
        }
    }

    public Optional<Turma> buscarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            return Optional.empty();
        }
        return repository.findByNomeIgnoreCase(nome.trim());
    }

    public TurmaDTO buscarPorId(Long id) {
        Turma t = buscarEntidade(id);
        TurmaDTO dto = new TurmaDTO();
        dto.setId(t.getId());
        dto.setNome(t.getNome());
        dto.setCursoId(t.getCurso().getId());
        dto.setTurno(t.getTurno());
        return dto;
    }

    public Turma salvar(TurmaDTO dto) {
        String nome = Validacao.texto(dto.getNome(), "Nome da turma");
        Validacao.obrigatorio(dto.getCursoId(), "Curso");
        repository.findByNomeIgnoreCase(nome).ifPresent(outra -> {
            if (!outra.getId().equals(dto.getId())) {
                throw new RegraNegocioException("Já existe uma turma com esse nome.");
            }
        });
        Turma t = dto.getId() == null ? new Turma() : buscarEntidade(dto.getId());
        t.setNome(nome);
        t.setCurso(cursoService.buscarEntidade(dto.getCursoId()));
        t.setTurno(dto.getTurno());
        return repository.save(t);
    }
}
