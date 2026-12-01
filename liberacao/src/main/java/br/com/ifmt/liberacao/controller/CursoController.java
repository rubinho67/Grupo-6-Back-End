package br.com.ifmt.liberacao.controller;

import br.com.ifmt.liberacao.DTO.CursoDTO;
import br.com.ifmt.liberacao.DTO.ListaView;
import br.com.ifmt.liberacao.model.Curso;
import br.com.ifmt.liberacao.service.CursoService;
import br.com.ifmt.liberacao.service.DepartamentoService;
import br.com.ifmt.liberacao.service.RegraNegocioException;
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
@RequestMapping("/cursos")
public class CursoController {

    @Autowired
    private CursoService service;

    @Autowired
    private DepartamentoService departamentoService;


    @GetMapping
    public String listar(Model model) {
        ListaView lista = new ListaView("Cursos", "Cursos integrados ao ensino médio", "/cursos");
        lista.setColunas(List.of("Curso", "Departamento"));
        lista.setNovoRotulo("+ Novo curso");
        lista.setNovoUrl("/cursos/novo");
        for (Curso x : service.listar()) {
            lista.addLinha(x.getId(), x.getNome(), x.getDepartamento().getNome());
        }
        model.addAttribute("lista", lista);
        return "lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("curso", new CursoDTO());
        carregarOpcoes(model);
        return "curso-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("curso", service.buscarPorId(id));
        carregarOpcoes(model);
        return "curso-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("curso") CursoDTO dto, Model model, RedirectAttributes redirect) {
        try {
            service.salvar(dto);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoes(model);
            return "curso-form";
        }
        redirect.addFlashAttribute("mensagem", "Curso salvo com sucesso!");
        return "redirect:/cursos";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.excluir(id);
            redirect.addFlashAttribute("mensagem", "Registro excluído com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/cursos";
    }

    // Listas que alimentam os <select> / <datalist> do formulário
    private void carregarOpcoes(Model model) {
        model.addAttribute("departamentos", departamentoService.listar());
    }

}
