package br.com.ifmt.liberacao.controller;

import br.com.ifmt.liberacao.DTO.DepartamentoDTO;
import br.com.ifmt.liberacao.DTO.ListaView;
import br.com.ifmt.liberacao.model.Departamento;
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
@RequestMapping("/departamentos")
public class DepartamentoController {

    @Autowired
    private DepartamentoService service;


    @GetMapping
    public String listar(Model model) {
        ListaView lista = new ListaView("Departamentos", "Departamentos responsáveis pelos cursos", "/departamentos");
        lista.setColunas(List.of("Nome", "Sigla"));
        lista.setNovoRotulo("+ Novo departamento");
        lista.setNovoUrl("/departamentos/novo");
        for (Departamento x : service.listar()) {
            lista.addLinha(x.getId(), x.getNome(), ListaView.valor(x.getSigla()));
        }
        model.addAttribute("lista", lista);
        return "lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("departamento", new DepartamentoDTO());
        carregarOpcoes(model);
        return "departamento-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("departamento", service.buscarPorId(id));
        carregarOpcoes(model);
        return "departamento-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("departamento") DepartamentoDTO dto, Model model, RedirectAttributes redirect) {
        try {
            service.salvar(dto);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoes(model);
            return "departamento-form";
        }
        redirect.addFlashAttribute("mensagem", "Departamento salvo com sucesso!");
        return "redirect:/departamentos";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.excluir(id);
            redirect.addFlashAttribute("mensagem", "Registro excluído com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/departamentos";
    }

    // Listas que alimentam os <select> / <datalist> do formulário
    private void carregarOpcoes(Model model) {
    }

}
