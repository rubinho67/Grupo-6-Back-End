package br.com.ifmt.liberacao.controller;

import br.com.ifmt.liberacao.DTO.ListaView;
import br.com.ifmt.liberacao.DTO.TurmaDTO;
import br.com.ifmt.liberacao.model.Turma;
import br.com.ifmt.liberacao.model.Turno;
import br.com.ifmt.liberacao.service.CursoService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/turmas")
public class TurmaController {

    @Autowired
    private TurmaService service;

    @Autowired
    private CursoService cursoService;


    @GetMapping
    public String listar(Model model) {
        ListaView lista = new ListaView("Turmas", "Turmas do campus", "/turmas");
        lista.setColunas(List.of("Turma", "Curso", "Departamento", "Turno"));
        lista.setNovoRotulo("+ Nova turma");
        lista.setNovoUrl("/turmas/novo");
        for (Turma x : service.listar()) {
            lista.addLinha(x.getId(), x.getNome(), x.getCurso().getNome(), x.getCurso().getDepartamento().getNome(), x.getTurno() == null ? "-" : x.getTurno().getRotulo());
        }
        model.addAttribute("lista", lista);
        return "lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("turma", new TurmaDTO());
        carregarOpcoes(model);
        return "turma-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("turma", service.buscarPorId(id));
        carregarOpcoes(model);
        return "turma-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("turma") TurmaDTO dto, Model model, RedirectAttributes redirect) {
        try {
            service.salvar(dto);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoes(model);
            return "turma-form";
        }
        redirect.addFlashAttribute("mensagem", "Turma salva com sucesso!");
        return "redirect:/turmas";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.excluir(id);
            redirect.addFlashAttribute("mensagem", "Registro excluído com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/turmas";
    }

    // Listas que alimentam os <select> / <datalist> do formulário
    private void carregarOpcoes(Model model) {
        model.addAttribute("cursos", cursoService.listar());
        model.addAttribute("turnos", Turno.values());
    }

}
