package br.com.ifmt.liberacao.service;

import br.com.ifmt.liberacao.DTO.AlunoDTO;
import br.com.ifmt.liberacao.model.Aluno;
import br.com.ifmt.liberacao.model.Turma;
import br.com.ifmt.liberacao.repository.AlunoRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class AlunoService {

    @Autowired
    private AlunoRepository repository;

    @Autowired
    private TurmaService turmaService;

    public List<Aluno> listar() {
        return repository.findAll(Sort.by("nome"));
    }

    public Aluno buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Aluno não encontrado(a)."));
    }

    public void excluir(Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException("Não é possível excluir: existem registros vinculados a este item (liberações).");
        }
    }

    public AlunoDTO buscarPorId(Long id) {
        Aluno a = buscarEntidade(id);
        AlunoDTO dto = new AlunoDTO();
        dto.setId(a.getId());
        dto.setMatricula(a.getMatricula());
        dto.setNome(a.getNome());
        dto.setDataNascimento(a.getDataNascimento());
        dto.setTurma(a.getTurma().getNome());
        dto.setResponsavel(a.getResponsavel());
        dto.setTelefone(a.getTelefone());
        return dto;
    }

    public Aluno salvar(AlunoDTO dto) {
        String matricula = Validacao.texto(dto.getMatricula(), "Matrícula");
        String nome = Validacao.texto(dto.getNome(), "Nome completo");
        Validacao.obrigatorio(dto.getDataNascimento(), "Data de nascimento");
        String nomeTurma = Validacao.texto(dto.getTurma(), "Turma");
        String responsavel = Validacao.texto(dto.getResponsavel(), "Nome do responsável");
        repository.findByMatricula(matricula).ifPresent(outro -> {
            if (!outro.getId().equals(dto.getId())) {
                throw new RegraNegocioException("Já existe um aluno com essa matrícula.");
            }
        });
        Turma turma = turmaService.buscarPorNome(nomeTurma)
                .orElseThrow(() -> new RegraNegocioException("Turma \"" + nomeTurma + "\" não encontrada. Cadastre a turma antes (menu Turmas)."));
        Aluno a = dto.getId() == null ? new Aluno() : buscarEntidade(dto.getId());
        a.setMatricula(matricula);
        a.setNome(nome);
        a.setDataNascimento(dto.getDataNascimento());
        a.setTurma(turma);
        a.setResponsavel(responsavel);
        a.setTelefone(Validacao.opcional(dto.getTelefone()));
        return repository.save(a);
    }
}
