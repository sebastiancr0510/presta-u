package com.prestau.controller;

import com.prestau.service.GestionPrestamosService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/prestamos/gestion")
public class GestionPrestamosController {
    private final GestionPrestamosService gestion;
    public GestionPrestamosController(GestionPrestamosService gestion) { this.gestion = gestion; }

    @GetMapping
    public String listado(@RequestParam(defaultValue = "") String estado,
            @RequestParam(defaultValue = "") String texto, Model model) {
        model.addAttribute("estado", estado);
        model.addAttribute("texto", texto);
        try { model.addAttribute("prestamos", gestion.buscarPrestamos(estado, texto)); }
        catch (IllegalArgumentException e) { model.addAttribute("error", e.getMessage()); }
        return "gestion/prestamos";
    }

    @PostMapping("/{id}/devolver")
    public String devolver(@PathVariable Integer id, @RequestParam(defaultValue = "") String observacion,
            RedirectAttributes flash) {
        try {
            gestion.devolver(id, observacion);
            flash.addFlashAttribute("mensaje", "Devolución guardada; el equipo queda libre de este préstamo.");
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/prestamos/gestion";
    }
}
