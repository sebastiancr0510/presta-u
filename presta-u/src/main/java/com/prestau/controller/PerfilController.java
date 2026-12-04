package com.prestau.controller;

import com.prestau.domain.Usuario;
import com.prestau.service.UsuarioService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequiredArgsConstructor
@RequestMapping("/perfil")
public class PerfilController {

    private final UsuarioService usuarioService;
    private final LocaleResolver localeResolver;

    @GetMapping
    public String perfil(Model model) {
        model.addAttribute("usuario", usuarioService.getUsuarioActual());
        model.addAttribute("rolNombre", usuarioService.getRolActual());
        return "perfil";
    }

    @PostMapping("/datos")
    public String actualizarDatos(@RequestParam String nombre,
            @RequestParam(required = false) String telefono,
            RedirectAttributes flash) {
        try {
            usuarioService.actualizarPerfil(nombre, telefono);
            flash.addFlashAttribute("mensaje", "Datos actualizados.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/perfil";
    }

    @PostMapping("/idioma")
    public String cambiarIdioma(@RequestParam String idioma,
            HttpServletRequest request, HttpServletResponse response,
            RedirectAttributes flash) {
        try {
            usuarioService.cambiarIdioma(idioma);
            localeResolver.setLocale(request, response, Locale.forLanguageTag(idioma));
            flash.addFlashAttribute("mensaje", "Idioma actualizado.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/perfil";
    }

    @PostMapping("/password")
    public String cambiarPassword(@RequestParam String actual,
            @RequestParam String nueva,
            @RequestParam String confirmar,
            RedirectAttributes flash) {
        try {
            usuarioService.cambiarPassword(actual, nueva, confirmar);
            flash.addFlashAttribute("mensaje", "Contraseña actualizada.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/perfil";
    }
}
