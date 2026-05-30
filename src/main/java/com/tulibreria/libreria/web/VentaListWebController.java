package com.tulibreria.libreria.web;

import com.tulibreria.libreria.service.VentaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class VentaListWebController {

    private final VentaService ventaService;

    public VentaListWebController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    // Mostrar lista de ventas usando layout
    @GetMapping("/ventas/lista")
    public String mostrarListaVentas(Model model) {
        model.addAttribute("ventas", ventaService.findAll());
        model.addAttribute("title", "Gestión de Ventas");
        model.addAttribute("content", "ventas_list"); // carga ventas_list.html en el layout
        return "layout";
    }
}
