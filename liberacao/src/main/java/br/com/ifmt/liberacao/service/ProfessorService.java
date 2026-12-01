package br.com.ifmt.liberacao.service;

import br.com.ifmt.liberacao.DTO.ProfessorDTO;
import br.com.ifmt.liberacao.model.Professor;
import br.com.ifmt.liberacao.model.Turma;
import br.com.ifmt.liberacao.repository.ProfessorRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ProfessorService {

    @Autowired
    private ProfessorRepository repository;

    @Autowired
    private TurmaService turmaService;

    @Autowired
    private DepartamentoService departamentoService;

    public List<Professor> listar() {
        return repository.findAll(Sort.by("nome"));
    }

    public Professor buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Professor não encontrado(a)."));
    }

    public void excluir(Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException("Não é possível excluir: existem registros vinculados a este item (horários ou liberações).");
        }
    }

    public ProfessorDTO buscarPorId(Long id) {
        Professor p = buscarEntidade(id);
        ProfessorDTO dto = new ProfessorDTO();
        dto.setId(p.getId());
        dto.setCodigo(p.getCodigo());
        dto.setNome(p.getNome());
        dto.setDisciplina(p.getDisciplina());
        dto.setEmail(p.getEmail());
        dto.setTurma(p.getTurmaPrincipal() == null ? null : p.getTurmaPrincipal().getNome());
        dto.setDepartamentoId(p.getDepartamento() == null ? null : p.getDepartamento().getId());
        return dto;
    }

    public Professor salvar(ProfessorDTO dto) {
        String codigo = Validacao.texto(dto.getCodigo(), "ID do professor");
        String nome = Validacao.texto(dto.getNome(), "Nome completo");
        String disciplina = Validacao.texto(dto.getDisciplina(), "Disciplina");
        repository.findByCodigoIgnoreCase(codigo).ifPresent(outro -> {
            if (!outro.getId().equals(dto.getId())) {
                throw new RegraNegocioException("Já existe um professor com esse ID.");
            }
        });
        Turma turma = null;
        if (Validacao.opcional(dto.getTurma()) != null) {
            turma = turmaService.buscarPorNome(dto.getTurma())
                    .orElseThrow(() -> new RegraNegocioException("Turma \"" + dto.getTurma() + "\" não encontrada. Cadastre a turma antes."));
        }
        Professor p = dto.getId() == null ? new Professor() : buscarEntidade(dto.getId());
        p.setCodigo(codigo);
        p.setNome(nome);
        p.setDisciplina(disciplina);
        p.setEmail(Validacao.opcional(dto.getEmail()));
        p.setTurmaPrincipal(turma);
        p.setDepartamento(dto.getDepartamentoId() == null ? null : departamentoService.buscarEntidade(dto.getDepartamentoId()));
        return repository.save(p);
    }
}
