package br.com.ifmt.liberacao.controller;

import br.com.ifmt.liberacao.service.RegraNegocioException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Qualquer RegraNegocioException que o controller não tratou volta para o menu com a mensagem.
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RegraNegocioException.class)
    public String tratar(RegraNegocioException e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("erro", e.getMessage());
        return "redirect:/";
    }

}
