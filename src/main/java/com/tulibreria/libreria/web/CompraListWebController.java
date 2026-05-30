package com.tulibreria.libreria.web;

import com.tulibreria.libreria.service.CompraService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CompraListWebController {

    private final CompraService compraService;

    public CompraListWebController(CompraService compraService) {
        this.compraService = compraService;
    }

    // Mostrar lista de compras usando layout
    @GetMapping("/compras/lista")
    public String mostrarListaCompras(Model model) {
        model.addAttribute("compras", compraService.findAll());
        model.addAttribute("title", "Gestión de Compras");
        model.addAttribute("content", "compras_list"); // carga compras_list.html en el layout
        return "layout";
    }
}
