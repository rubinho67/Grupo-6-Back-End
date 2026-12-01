package br.com.ifmt.liberacao.controller;

import br.com.ifmt.liberacao.DTO.HorarioDTO;
import br.com.ifmt.liberacao.DTO.ListaView;
import br.com.ifmt.liberacao.model.DiaSemana;
import br.com.ifmt.liberacao.model.Horario;
import br.com.ifmt.liberacao.service.HorarioService;
import br.com.ifmt.liberacao.service.ProfessorService;
import br.com.ifmt.liberacao.service.RegraNegocioException;
import br.com.ifmt.liberacao.service.TurmaService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/horarios")
public class HorarioController {

    @Autowired
    private HorarioService service;

    @Autowired
    private TurmaService turmaService;

    @Autowired
    private ProfessorService professorService;


    @GetMapping
    public String listar(@RequestParam(required = false) Long turmaId, Model model) {
        ListaView lista = new ListaView("Horários", "Grade de aulas de cada turma", "/horarios");
        lista.setColunas(List.of("Turma", "Dia", "Início", "Fim", "Disciplina", "Professor"));
        lista.setNovoRotulo("+ Novo horário");
        lista.setNovoUrl("/horarios/novo");
        lista.setComFiltroTurma(true);
        lista.setTurmas(turmaService.listar());
        lista.setTurmaId(turmaId);
        for (Horario x : service.listar(turmaId)) {
            lista.addLinha(x.getId(), x.getTurma().getNome(), x.getDiaSemana().getRotulo(),
                    x.getHoraInicio().toString(), x.getHoraFim().toString(), x.getDisciplina(),
                    ListaView.valor(x.getProfessor() == null ? null : x.getProfessor().getNome()));
        }
        model.addAttribute("lista", lista);
        return "lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("horario", new HorarioDTO());
        carregarOpcoes(model);
        return "horario-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("horario", service.buscarPorId(id));
        carregarOpcoes(model);
        return "horario-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("horario") HorarioDTO dto, Model model, RedirectAttributes redirect) {
        try {
            service.salvar(dto);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoes(model);
            return "horario-form";
        }
        redirect.addFlashAttribute("mensagem", "Horário salvo com sucesso!");
        return "redirect:/horarios";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.excluir(id);
            redirect.addFlashAttribute("mensagem", "Registro excluído com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/horarios";
    }

    // Listas que alimentam os <select> / <datalist> do formulário
    private void carregarOpcoes(Model model) {
        model.addAttribute("turmas", turmaService.listar());
        model.addAttribute("professores", professorService.listar());
        model.addAttribute("dias", DiaSemana.values());
    }

}
