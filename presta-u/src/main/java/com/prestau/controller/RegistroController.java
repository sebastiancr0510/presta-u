package com.prestau.controller;

import com.prestau.domain.Usuario;
import com.prestau.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {
    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, Usuario usuario) {
        return "registro/nuevo";
    }

    @PostMapping("/crearUsuario")
    public String crearUsuario(@Valid Usuario usuario,
            BindingResult bindingResult,
            @RequestParam String confirmar,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "registro/nuevo";
        }
        try {
            usuarioService.registrar(usuario, confirmar);
            redirectAttributes.addFlashAttribute("mensaje", "mensaje.cuentaCreada");
            return "redirect:/login";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return "registro/nuevo";
        }
    }
}
