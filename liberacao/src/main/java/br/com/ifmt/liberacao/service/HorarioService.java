package br.com.ifmt.liberacao.service;

import br.com.ifmt.liberacao.DTO.HorarioDTO;
import br.com.ifmt.liberacao.model.DiaSemana;
import br.com.ifmt.liberacao.model.Horario;
import br.com.ifmt.liberacao.model.Turma;
import br.com.ifmt.liberacao.repository.HorarioRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class HorarioService {

    @Autowired
    private HorarioRepository repository;

    @Autowired
    private TurmaService turmaService;

    @Autowired
    private ProfessorService professorService;

    public List<Horario> listar() {
        return listar(null);
    }

    // Grade de aulas (todas ou de uma turma), ordenada por turma, dia e hora.
    public List<Horario> listar(Long turmaId) {
        List<Horario> lista = turmaId == null ? repository.findAll() : repository.findByTurmaId(turmaId);
        return lista.stream()
                .sorted(Comparator.comparing((Horario h) -> h.getTurma().getNome())
                        .thenComparing(h -> h.getDiaSemana().ordinal())
                        .thenComparing(Horario::getHoraInicio))
                .collect(Collectors.toList());
    }

    public Horario buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Horário não encontrado."));
    }

    public void excluir(Long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException("Não foi possível excluir este horário.");
        }
    }

    public HorarioDTO buscarPorId(Long id) {
        Horario h = buscarEntidade(id);
        HorarioDTO dto = new HorarioDTO();
        dto.setId(h.getId());
        dto.setTurmaId(h.getTurma().getId());
        dto.setDiaSemana(h.getDiaSemana());
        dto.setHoraInicio(h.getHoraInicio());
        dto.setHoraFim(h.getHoraFim());
        dto.setDisciplina(h.getDisciplina());
        dto.setProfessorId(h.getProfessor() == null ? null : h.getProfessor().getId());
        return dto;
    }

    public Horario salvar(HorarioDTO dto) {
        Validacao.obrigatorio(dto.getTurmaId(), "Turma");
        Validacao.obrigatorio(dto.getDiaSemana(), "Dia da semana");
        Validacao.obrigatorio(dto.getHoraInicio(), "Hora de início");
        Validacao.obrigatorio(dto.getHoraFim(), "Hora de fim");
        String disciplina = Validacao.texto(dto.getDisciplina(), "Disciplina");
        if (!dto.getHoraFim().isAfter(dto.getHoraInicio())) {
            throw new RegraNegocioException("A hora de fim deve ser depois da hora de início.");
        }

        // Regra 1: a turma não pode ter duas aulas sobrepostas no mesmo dia.
        for (Horario outro : repository.findByTurmaIdAndDiaSemana(dto.getTurmaId(), dto.getDiaSemana())) {
            if (!outro.getId().equals(dto.getId()) && sobrepoe(outro, dto)) {
                throw new RegraNegocioException("Essa turma já tem a aula \"" + outro.getDisciplina() + "\" nesse horário.");
            }
        }
        // Regra 2: o professor não pode estar em duas turmas ao mesmo tempo.
        if (dto.getProfessorId() != null) {
            for (Horario outro : repository.findByProfessorIdAndDiaSemana(dto.getProfessorId(), dto.getDiaSemana())) {
                if (!outro.getId().equals(dto.getId()) && sobrepoe(outro, dto)) {
                    throw new RegraNegocioException("O professor já dá aula para a turma " + outro.getTurma().getNome() + " nesse horário.");
                }
            }
        }

        Horario h = dto.getId() == null ? new Horario() : buscarEntidade(dto.getId());
        h.setTurma(turmaService.buscarEntidade(dto.getTurmaId()));
        h.setDiaSemana(dto.getDiaSemana());
        h.setHoraInicio(dto.getHoraInicio());
        h.setHoraFim(dto.getHoraFim());
        h.setDisciplina(disciplina);
        h.setProfessor(dto.getProfessorId() == null ? null : professorService.buscarEntidade(dto.getProfessorId()));
        return repository.save(h);
    }

    private boolean sobrepoe(Horario existente, HorarioDTO novo) {
        return novo.getHoraInicio().isBefore(existente.getHoraFim())
                && existente.getHoraInicio().isBefore(novo.getHoraFim());
    }

    // ---------- Consultas usadas pelas liberações ----------

    private List<Horario> aulasDoDia(Long turmaId, DiaSemana dia) {
        return repository.findByTurmaIdAndDiaSemana(turmaId, dia).stream()
                .sorted(Comparator.comparing(Horario::getHoraInicio))
                .collect(Collectors.toList());
    }

    // Qual aula a turma está tendo (ou terá em seguida) naquela data e hora?
    public Optional<Horario> aulaEm(Turma turma, LocalDate data, LocalTime hora) {
        DiaSemana dia = data == null ? null : DiaSemana.deData(data);
        if (dia == null || hora == null) {
            return Optional.empty();
        }
        List<Horario> aulas = aulasDoDia(turma.getId(), dia);
        for (Horario h : aulas) {
            if (!hora.isBefore(h.getHoraInicio()) && hora.isBefore(h.getHoraFim())) {
                return Optional.of(h);
            }
        }
        for (Horario h : aulas) {
            if (!h.getHoraInicio().isBefore(hora)) {
                return Optional.of(h);
            }
        }
        return Optional.empty();
    }

    // Aulas do dia que terminam depois do horário de saída (as que o aluno vai perder).
    public List<Horario> aulasAfetadas(Turma turma, LocalDate data, LocalTime saida) {
        DiaSemana dia = data == null ? null : DiaSemana.deData(data);
        if (dia == null || saida == null) {
            return new ArrayList<>();
        }
        return aulasDoDia(turma.getId(), dia).stream()
                .filter(h -> h.getHoraFim().isAfter(saida))
                .collect(Collectors.toList());
    }
}
