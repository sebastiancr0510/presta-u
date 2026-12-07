package com.prestau.controller;

import com.prestau.service.ReporteService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/reportes")
public class ReporteController {
    private final ReporteService reportes;
    public ReporteController(ReporteService reportes) { this.reportes = reportes; }

    @GetMapping
    public String periodo(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta, Model model) {
        if (desde == null) desde = LocalDate.now().withDayOfMonth(1);
        if (hasta == null) hasta = LocalDate.now();
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        try { model.addAttribute("reporte", reportes.porPeriodo(desde, hasta)); }
        catch (IllegalArgumentException e) { model.addAttribute("error", e.getMessage()); }
        return "reportes/periodo";
    }

    @GetMapping("/bitacora")
    public String bitacora(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "") String accion, @RequestParam(defaultValue = "") String texto, Model model) {
        if (desde == null) desde = LocalDate.now().withDayOfMonth(1);
        if (hasta == null) hasta = LocalDate.now();
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("accion", accion);
        model.addAttribute("texto", texto);
        try { model.addAttribute("registros", reportes.consultarBitacora(desde, hasta, accion, texto)); }
        catch (IllegalArgumentException e) { model.addAttribute("error", e.getMessage()); }
        return "reportes/bitacora";
    }
}
