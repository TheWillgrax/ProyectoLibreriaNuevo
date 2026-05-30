package com.tulibreria.libreria.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GestionesWebController {

    @GetMapping("/gestiones")
    public String mostrarPanelGestiones(Model model) {
        model.addAttribute("title", "Panel de Gestiones");
        model.addAttribute("content", "gestiones");
        return "layout";
    }
}