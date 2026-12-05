package com.prestau.controller;

import com.prestau.domain.EstadoSolicitud;
import com.prestau.service.GestionPrestamosService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/solicitudes/recibidas")
public class SolicitudesRecibidasController {
    private final GestionPrestamosService gestion;

    public SolicitudesRecibidasController(GestionPrestamosService gestion) { this.gestion = gestion; }

    @GetMapping
    public String listado(@RequestParam(defaultValue = "") String estado,
            @RequestParam(defaultValue = "") String texto, Model model) {
        model.addAttribute("estado", estado);
        model.addAttribute("texto", texto);
        model.addAttribute("estados", EstadoSolicitud.values());
        try { model.addAttribute("solicitudes", gestion.recibidas(estado, texto)); }
        catch (IllegalArgumentException e) { model.addAttribute("error", e.getMessage()); }
        return "gestion/solicitudes";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model, RedirectAttributes flash) {
        try {
            model.addAttribute("solicitud", gestion.getSolicitud(id));
            model.addAttribute("prestamo", gestion.getPrestamoSolicitud(id));
            return "gestion/detalle";
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/solicitudes/recibidas";
        }
    }

    @PostMapping("/{id}/revisar")
    public String revisar(@PathVariable Integer id, @RequestParam String decision,
            @RequestParam(defaultValue = "") String observacion, RedirectAttributes flash) {
        try {
            gestion.revisar(id, decision, observacion);
            flash.addFlashAttribute("mensaje", "Revisión guardada con su registro en bitácora.");
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/solicitudes/recibidas/" + id;
    }

    @PostMapping("/{id}/entregar")
    public String entregar(@PathVariable Integer id, @RequestParam(defaultValue = "") String observacion,
            RedirectAttributes flash) {
        try {
            gestion.entregar(id, observacion);
            flash.addFlashAttribute("mensaje", "Entrega registrada y préstamo generado con su bitácora.");
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/solicitudes/recibidas/" + id;
    }
}
