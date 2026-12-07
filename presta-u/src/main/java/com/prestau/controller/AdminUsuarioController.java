package com.prestau.controller;

import com.prestau.domain.Usuario;
import com.prestau.service.UsuarioService;
import java.util.List;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class AdminUsuarioController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    public AdminUsuarioController(UsuarioService usuarioService, MessageSource messageSource) {
        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String listado(Model model) {
        List<Usuario> usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        return "usuarios/listado";
    }

    @PostMapping("/activar")
    public String activar(@RequestParam Integer idUsuario,
            @RequestParam boolean activo,
            RedirectAttributes flash) {
        try {
            usuarioService.cambiarActivo(idUsuario, activo);
            flash.addFlashAttribute("mensaje", activo ? "Usuario activado." : "Usuario desactivado.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", traducir(e));
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/encargado")
    public String encargado(@RequestParam Integer idUsuario,
            @RequestParam boolean asignar,
            RedirectAttributes flash) {
        try {
            usuarioService.cambiarEncargado(idUsuario, asignar);
            flash.addFlashAttribute("mensaje", asignar ? "Rol Encargado asignado." : "Rol Encargado quitado.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            flash.addFlashAttribute("error", traducir(e));
        }
        return "redirect:/usuarios";
    }

    private String traducir(RuntimeException e) {
        return messageSource.getMessage(e.getMessage(), null, e.getMessage(), LocaleContextHolder.getLocale());
    }
}