package br.edu.ufscar.biblioteca.controller;

import br.edu.ufscar.biblioteca.service.spec.IEmprestimoService;
import br.edu.ufscar.biblioteca.service.spec.IExemplarService;
import br.edu.ufscar.biblioteca.service.spec.IUsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    @Autowired
    private IEmprestimoService service;

    @Autowired
    private IExemplarService exemplarService;

    @Autowired
    private IUsuarioService usuarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("emprestimos", service.listar());
        return "emprestimos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("exemplares", exemplarService.listarDisponiveis());
        model.addAttribute("usuarios", usuarioService.listar());
        return "emprestimos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam Long exemplarId, @RequestParam Long usuarioId,
                         @RequestParam(defaultValue = "14") int dias, Authentication auth, RedirectAttributes redirect) {
        try {
            service.emprestar(exemplarId, usuarioId, dias, auth.getName());
            redirect.addFlashAttribute("sucesso", "Empréstimo registrado.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/emprestimos";
    }

    @PostMapping("/{id}/devolver")
    public String devolver(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean avaria,
                           @RequestParam(defaultValue = "") String observacao, Authentication auth, RedirectAttributes redirect) {
        try {
            service.devolver(id, avaria, observacao, auth.getName());
            redirect.addFlashAttribute("sucesso", "Devolução registrada.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/emprestimos";
    }
}
