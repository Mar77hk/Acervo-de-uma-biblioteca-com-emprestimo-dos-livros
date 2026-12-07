package br.edu.ufscar.biblioteca.controller;

import br.edu.ufscar.biblioteca.domain.Editora;
import br.edu.ufscar.biblioteca.service.spec.IEditoraService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/editoras")
public class EditoraController {

    @Autowired
    private IEditoraService service;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("editoras", service.listar());
        return "editoras/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("editora", new Editora());
        return "editoras/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("editora", service.buscarPorId(id));
        return "editoras/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("editora") Editora editora, BindingResult result, Model model,
                         RedirectAttributes redirect, Authentication auth) {
        if (result.hasErrors()) return "editoras/form";
        try {
            service.salvar(editora, auth.getName());
        } catch (RuntimeException e) {
            model.addAttribute("erro", e.getMessage());
            return "editoras/form";
        }
        redirect.addFlashAttribute("sucesso", "Editora salva com sucesso.");
        return "redirect:/editoras";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect, Authentication auth) {
        try {
            service.excluir(id, auth.getName());
            redirect.addFlashAttribute("sucesso", "Editora excluída.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/editoras";
    }
}
